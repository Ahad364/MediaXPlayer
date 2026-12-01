package com.mediax.player.repository;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.mediax.player.data.AppExecutors;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.data.Result;
import com.mediax.player.database.MediaXDatabase;
import com.mediax.player.database.entity.CustomCoverEntity;
import com.mediax.player.database.entity.FavoriteEntity;
import com.mediax.player.database.entity.MediaHistoryEntity;
import com.mediax.player.database.entity.PlaylistEntity;
import com.mediax.player.database.entity.PlaylistItemEntity;
import com.mediax.player.database.entity.VideoBookmarkEntity;
import com.mediax.player.media.MediaLibraryScanner;
import com.mediax.player.media.ThumbnailLoader;
import com.mediax.player.model.AudioItem;
import com.mediax.player.model.FolderItem;
import com.mediax.player.model.MediaSummary;
import com.mediax.player.model.VideoItem;
import com.mediax.player.utils.ErrorHandler;
import com.mediax.player.utils.PermissionManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class MediaFoundationRepository {

    public interface FavoriteCallback { void onResult(boolean isFavorite); }
    public interface PositionCallback { void onPosition(long positionMs); }
    public interface SimpleCallback { void onComplete(boolean success); }
    public interface AudioListCallback { void onLoaded(@NonNull List<AudioItem> items); }

    private final Context appContext;
    private final AppExecutors executors;
    private final MediaXDatabase database;

    public MediaFoundationRepository(@NonNull Context context,
                                     @NonNull AppExecutors executors,
                                     @NonNull MediaXDatabase database) {
        this.appContext = context.getApplicationContext();
        this.executors = executors;
        this.database = database;
    }

    public LiveData<Result<MediaSummary>> loadMediaSummary() {
        MutableLiveData<Result<MediaSummary>> resultLiveData = new MutableLiveData<>();
        resultLiveData.setValue(Result.loading(null));
        executors.mediaScanIO().execute(() -> {
            boolean hasVideo = PermissionManager.hasVideoPermission(appContext);
            boolean hasAudio = PermissionManager.hasAudioPermission(appContext);
            if (!hasVideo && !hasAudio) {
                resultLiveData.postValue(Result.success(new MediaSummary(0, 0, false)));
                return;
            }
            try {
                int videos = hasVideo ? queryMediaCount(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null) : 0;
                int audios = hasAudio ? queryMediaCount(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, MediaStore.Audio.Media.IS_MUSIC + " != 0") : 0;
                resultLiveData.postValue(Result.success(new MediaSummary(videos, audios, true)));
            } catch (Exception e) {
                resultLiveData.postValue(Result.error(ErrorHandler.resolveMessage(appContext, e), null));
            }
        });
        return resultLiveData;
    }

    public LiveData<Result<List<VideoItem>>> loadVideos(@NonNull String query, @NonNull String sortOrder, @NonNull String filterMode) {
        MutableLiveData<Result<List<VideoItem>>> liveData = new MutableLiveData<>();
        liveData.setValue(Result.loading(null));
        executors.mediaScanIO().execute(() -> {
            if (!PermissionManager.hasVideoPermission(appContext)) {
                liveData.postValue(Result.success(Collections.emptyList()));
                return;
            }
            try {
                List<String> hidden = database.hiddenFolderDao().getHiddenBucketIdsSync();
                List<VideoItem> all = MediaLibraryScanner.scanVideos(appContext, hidden, sortOrder);
                Set<String> favUris = PreferenceManager.FILTER_FAVORITES.equals(filterMode)
                        ? new HashSet<>(database.favoriteDao().getAllFavoriteUrisSync())
                        : Collections.emptySet();

                String q = query.trim().toLowerCase(Locale.ROOT);
                List<VideoItem> filtered = new ArrayList<>();
                for (VideoItem item : all) {
                    if (!q.isEmpty()
                            && !item.title.toLowerCase(Locale.ROOT).contains(q)
                            && !item.folderName.toLowerCase(Locale.ROOT).contains(q)) continue;
                    if (!matchesVideoFilter(item, filterMode, favUris)) continue;
                    filtered.add(item);
                }
                liveData.postValue(Result.success(filtered));
            } catch (Exception e) {
                liveData.postValue(Result.error(ErrorHandler.resolveMessage(appContext, e), Collections.emptyList()));
            }
        });
        return liveData;
    }

    private boolean matchesVideoFilter(@NonNull VideoItem item, @NonNull String filterMode, @NonNull Set<String> favUris) {
        switch (filterMode) {
            case PreferenceManager.FILTER_HD_720: return item.getMinDimension() >= 720;
            case PreferenceManager.FILTER_FHD_1080: return item.getMinDimension() >= 1080;
            case PreferenceManager.FILTER_UHD_4K: return Math.max(item.width, item.height) >= 3840 || item.getMinDimension() >= 2160;
            case PreferenceManager.FILTER_SHORT: return item.durationMs > 0 && item.durationMs < 300_000L;
            case PreferenceManager.FILTER_LONG: return item.durationMs >= 1_200_000L;
            case PreferenceManager.FILTER_FAVORITES: return favUris.contains(item.contentUri);
            default: return true;
        }
    }

    public LiveData<Result<List<AudioItem>>> loadAudioTracks(@NonNull String query) {
        MutableLiveData<Result<List<AudioItem>>> liveData = new MutableLiveData<>();
        liveData.setValue(Result.loading(null));
        executors.mediaScanIO().execute(() -> {
            if (!PermissionManager.hasAudioPermission(appContext)) {
                liveData.postValue(Result.success(Collections.emptyList()));
                return;
            }
            try {
                List<String> hidden = database.hiddenFolderDao().getHiddenBucketIdsSync();
                List<AudioItem> all = MediaLibraryScanner.scanAudio(appContext, hidden);
                String q = query.trim().toLowerCase(Locale.ROOT);
                if (q.isEmpty()) {
                    liveData.postValue(Result.success(all));
                } else {
                    List<AudioItem> filtered = new ArrayList<>();
                    for (AudioItem item : all) {
                        if (item.title.toLowerCase(Locale.ROOT).contains(q)
                                || item.artist.toLowerCase(Locale.ROOT).contains(q)
                                || item.album.toLowerCase(Locale.ROOT).contains(q)) {
                            filtered.add(item);
                        }
                    }
                    liveData.postValue(Result.success(filtered));
                }
            } catch (Exception e) {
                liveData.postValue(Result.error(ErrorHandler.resolveMessage(appContext, e), Collections.emptyList()));
            }
        });
        return liveData;
    }

    public void loadAllAudioSyncAsync(@NonNull AudioListCallback callback) {
        executors.mediaScanIO().execute(() -> {
            List<AudioItem> list = PermissionManager.hasAudioPermission(appContext)
                    ? MediaLibraryScanner.scanAudio(appContext, database.hiddenFolderDao().getHiddenBucketIdsSync())
                    : Collections.emptyList();
            executors.mainThread().execute(() -> callback.onLoaded(list));
        });
    }

    public LiveData<Result<List<FolderItem>>> loadFolders(@NonNull String sortOrder) {
        MutableLiveData<Result<List<FolderItem>>> liveData = new MutableLiveData<>();
        liveData.setValue(Result.loading(null));
        executors.mediaScanIO().execute(() -> {
            try {
                List<String> hidden = database.hiddenFolderDao().getHiddenBucketIdsSync();
                List<VideoItem> videos = PermissionManager.hasVideoPermission(appContext)
                        ? MediaLibraryScanner.scanVideos(appContext, hidden, sortOrder) : Collections.emptyList();
                List<AudioItem> audios = PermissionManager.hasAudioPermission(appContext)
                        ? MediaLibraryScanner.scanAudio(appContext, hidden) : Collections.emptyList();
                liveData.postValue(Result.success(MediaLibraryScanner.aggregateFolders(videos, audios)));
            } catch (Exception e) {
                liveData.postValue(Result.error(ErrorHandler.resolveMessage(appContext, e), Collections.emptyList()));
            }
        });
        return liveData;
    }

    public LiveData<List<MediaHistoryEntity>> observeRecentHistory(int limit) { return database.mediaHistoryDao().observeRecent(limit); }
    public LiveData<Integer> observeFavoritesCount() { return database.favoriteDao().observeCount(); }
    public LiveData<List<FavoriteEntity>> observeFavorites() { return database.favoriteDao().observeAll(); }
    public LiveData<List<PlaylistEntity>> observePlaylists() { return database.playlistDao().observeAllPlaylists(); }
    public LiveData<List<PlaylistItemEntity>> observePlaylistItems(long playlistId) { return database.playlistDao().observeItems(playlistId); }
    public LiveData<List<VideoBookmarkEntity>> observeBookmarks(@NonNull String mediaUri) { return database.videoBookmarkDao().observeForVideo(mediaUri); }

    public void addTrackToPlaylist(long playlistId, @NonNull String uri, @NonNull String title) {
        executors.diskIO().execute(() -> {
            int count = database.playlistDao().countItemsSync(playlistId);
            PlaylistItemEntity item = new PlaylistItemEntity();
            item.playlistId = playlistId;
            item.mediaUri = uri;
            item.title = title;
            item.sortOrder = count;
            item.addedAt = System.currentTimeMillis();
            database.playlistDao().insertItem(item);
        });
    }

    public void removePlaylistItem(long itemId) {
        executors.diskIO().execute(() -> database.playlistDao().deleteItemById(itemId));
    }

    public void deletePlaylist(long playlistId) {
        executors.diskIO().execute(() -> database.playlistDao().deletePlaylist(playlistId));
    }

    public void addVideoBookmark(@NonNull String mediaUri, long positionMs, @NonNull String label) {
        executors.diskIO().execute(() -> {
            VideoBookmarkEntity entity = new VideoBookmarkEntity();
            entity.mediaUri = mediaUri;
            entity.positionMs = Math.max(0L, positionMs);
            entity.label = label.trim().isEmpty() ? "Bookmark" : label.trim();
            entity.createdAt = System.currentTimeMillis();
            database.videoBookmarkDao().insert(entity);
        });
    }

    public void deleteVideoBookmark(long bookmarkId) {
        executors.diskIO().execute(() -> database.videoBookmarkDao().deleteById(bookmarkId));
    }

    public void loadSavedResumePosition(@NonNull String uri, @NonNull PositionCallback callback) {
        executors.diskIO().execute(() -> {
            MediaHistoryEntity history = database.mediaHistoryDao().findByUri(uri);
            long pos = (history != null && history.lastPositionMs > 2000L
                    && (history.durationMs <= 0L || history.lastPositionMs < history.durationMs - 3000L))
                    ? history.lastPositionMs : 0L;
            executors.mainThread().execute(() -> callback.onPosition(pos));
        });
    }

    public void saveCustomVideoCover(@NonNull String mediaUri, @NonNull Uri pickedImageUri, @NonNull SimpleCallback callback) {
        executors.diskIO().execute(() -> {
            try (InputStream in = appContext.getContentResolver().openInputStream(pickedImageUri)) {
                if (in == null) { executors.mainThread().execute(() -> callback.onComplete(false)); return; }
                Bitmap bmp = BitmapFactory.decodeStream(in);
                if (bmp == null) { executors.mainThread().execute(() -> callback.onComplete(false)); return; }
                File coversDir = new File(appContext.getFilesDir(), "covers");
                if (!coversDir.exists()) coversDir.mkdirs();
                File outFile = new File(coversDir, UUID.randomUUID().toString() + ".jpg");
                try (FileOutputStream fos = new FileOutputStream(outFile)) { bmp.compress(Bitmap.CompressFormat.JPEG, 85, fos); } finally { bmp.recycle(); }
                CustomCoverEntity old = database.customCoverDao().findByUri(mediaUri);
                if (old != null && !old.coverFilePath.isEmpty()) new File(old.coverFilePath).delete();
                CustomCoverEntity entity = new CustomCoverEntity();
                entity.mediaUri = mediaUri;
                entity.coverFilePath = outFile.getAbsolutePath();
                entity.updatedAt = System.currentTimeMillis();
                database.customCoverDao().upsert(entity);
                ThumbnailLoader.getInstance(executors).evictVideo(mediaUri);
                executors.mainThread().execute(() -> callback.onComplete(true));
            } catch (Exception e) {
                executors.mainThread().execute(() -> callback.onComplete(false));
            }
        });
    }

    public void removeCustomVideoCover(@NonNull String mediaUri, @NonNull SimpleCallback callback) {
        executors.diskIO().execute(() -> {
            CustomCoverEntity old = database.customCoverDao().findByUri(mediaUri);
            if (old != null && !old.coverFilePath.isEmpty()) new File(old.coverFilePath).delete();
            database.customCoverDao().deleteByUri(mediaUri);
            ThumbnailLoader.getInstance(executors).evictVideo(mediaUri);
            executors.mainThread().execute(() -> callback.onComplete(true));
        });
    }

    public void createPlaylist(@NonNull String name, @NonNull String mediaType) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return;
        executors.diskIO().execute(() -> {
            PlaylistEntity entity = new PlaylistEntity();
            entity.name = trimmed;
            entity.mediaType = mediaType;
            long now = System.currentTimeMillis();
            entity.createdAt = now;
            entity.updatedAt = now;
            database.playlistDao().insertPlaylist(entity);
        });
    }

    public void recordPlaybackHistory(@NonNull String uri, @NonNull String mediaType, @NonNull String title, long durationMs, long positionMs) {
        executors.diskIO().execute(() -> {
            MediaHistoryEntity existing = database.mediaHistoryDao().findByUri(uri);
            MediaHistoryEntity entity = existing != null ? existing : new MediaHistoryEntity();
            entity.mediaUri = uri;
            entity.mediaType = mediaType;
            entity.title = title;
            entity.durationMs = Math.max(durationMs, 0L);
            entity.lastPositionMs = Math.max(positionMs, 0L);
            entity.playCount = existing != null ? existing.playCount + 1 : 1;
            entity.lastPlayedAt = System.currentTimeMillis();
            database.mediaHistoryDao().upsert(entity);
        });
    }

    public void checkFavorite(@NonNull String uri, @NonNull FavoriteCallback callback) {
        executors.diskIO().execute(() -> {
            boolean fav = database.favoriteDao().isFavoriteSync(uri);
            executors.mainThread().execute(() -> callback.onResult(fav));
        });
    }

    public void toggleFavorite(@NonNull String uri, @NonNull String mediaType, @NonNull String title, @NonNull FavoriteCallback callback) {
        executors.diskIO().execute(() -> {
            boolean currentlyFav = database.favoriteDao().isFavoriteSync(uri);
            if (currentlyFav) {
                database.favoriteDao().removeFavorite(uri);
            } else {
                FavoriteEntity fav = new FavoriteEntity();
                fav.mediaUri = uri; fav.mediaType = mediaType; fav.title = title; fav.addedAt = System.currentTimeMillis();
                database.favoriteDao().addFavorite(fav);
            }
            boolean nextState = !currentlyFav;
            executors.mainThread().execute(() -> callback.onResult(nextState));
        });
    }

    private int queryMediaCount(@NonNull Uri collectionUri, String selection) {
        ContentResolver resolver = appContext.getContentResolver();
        String[] projection = new String[]{MediaStore.MediaColumns._ID};
        try (Cursor cursor = resolver.query(collectionUri, projection, selection, null, null)) {
            return cursor != null ? cursor.getCount() : 0;
        }
    }
}
