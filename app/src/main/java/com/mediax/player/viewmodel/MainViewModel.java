package com.mediax.player.viewmodel;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.mediax.player.MediaXApplication;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.data.Result;
import com.mediax.player.database.entity.FavoriteEntity;
import com.mediax.player.database.entity.MediaHistoryEntity;
import com.mediax.player.database.entity.PlaylistEntity;
import com.mediax.player.model.AudioItem;
import com.mediax.player.model.FolderItem;
import com.mediax.player.model.MediaSummary;
import com.mediax.player.model.VideoItem;
import com.mediax.player.repository.MediaFoundationRepository;
import com.mediax.player.repository.PreferencesRepository;

import java.util.List;

public class MainViewModel extends AndroidViewModel {

    private final MediaFoundationRepository mediaRepository;
    private final PreferencesRepository preferencesRepository;
    private final PreferenceManager preferenceManager;

    private final MutableLiveData<Integer> refreshTrigger = new MutableLiveData<>(0);
    private final MutableLiveData<String> videoQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> audioQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> videoSortOrder = new MutableLiveData<>();
    private final MutableLiveData<String> videoFilterMode = new MutableLiveData<>(PreferenceManager.FILTER_ALL);

    private final LiveData<Result<MediaSummary>> mediaSummary;
    private final LiveData<Result<List<VideoItem>>> videos;
    private final LiveData<Result<List<AudioItem>>> audioTracks;
    private final LiveData<Result<List<FolderItem>>> folders;

    public MainViewModel(@NonNull Application application) {
        super(application);
        MediaXApplication app = (MediaXApplication) application;
        this.preferenceManager = app.getPreferenceManager();
        this.mediaRepository = new MediaFoundationRepository(app, app.getAppExecutors(), app.getDatabase());
        this.preferencesRepository = new PreferencesRepository(preferenceManager);
        this.videoSortOrder.setValue(preferenceManager.getVideoSortOrder());

        this.mediaSummary = Transformations.switchMap(refreshTrigger, ignored -> mediaRepository.loadMediaSummary());
        this.videos = Transformations.switchMap(refreshTrigger, ignored ->
                Transformations.switchMap(videoFilterMode, filter ->
                        Transformations.switchMap(videoSortOrder, sort ->
                                Transformations.switchMap(videoQuery, q -> mediaRepository.loadVideos(q, sort, filter))
                        )
                )
        );
        this.audioTracks = Transformations.switchMap(refreshTrigger, ignored ->
                Transformations.switchMap(audioQuery, mediaRepository::loadAudioTracks)
        );
        this.folders = Transformations.switchMap(refreshTrigger, ignored ->
                mediaRepository.loadFolders(preferenceManager.getVideoSortOrder())
        );
    }

    public LiveData<Result<MediaSummary>> getMediaSummary() { return mediaSummary; }
    public LiveData<Result<List<VideoItem>>> getVideos() { return videos; }
    public LiveData<Result<List<AudioItem>>> getAudioTracks() { return audioTracks; }
    public LiveData<Result<List<FolderItem>>> getFolders() { return folders; }
    public LiveData<List<MediaHistoryEntity>> observeRecentHistory() { return mediaRepository.observeRecentHistory(12); }
    public LiveData<Integer> observeFavoritesCount() { return mediaRepository.observeFavoritesCount(); }
    public LiveData<List<FavoriteEntity>> observeFavorites() { return mediaRepository.observeFavorites(); }
    public LiveData<List<PlaylistEntity>> observePlaylists() { return mediaRepository.observePlaylists(); }

    public void createPlaylist(@NonNull String name) { mediaRepository.createPlaylist(name, "AUDIO"); }
    public void addTrackToPlaylist(long playlistId, @NonNull String uri, @NonNull String title) { mediaRepository.addTrackToPlaylist(playlistId, uri, title); }
    public void setVideoSearchQuery(@NonNull String query) { videoQuery.setValue(query); }
    public void setAudioSearchQuery(@NonNull String query) { audioQuery.setValue(query); }
    public void setVideoFilterMode(@NonNull String filterMode) { videoFilterMode.setValue(filterMode); }

    public void setVideoSortOrder(@NonNull String sortOrder) {
        preferenceManager.setVideoSortOrder(sortOrder);
        videoSortOrder.setValue(sortOrder);
    }

    @NonNull public String getVideoSortOrder() { return preferenceManager.getVideoSortOrder(); }
    public boolean isGridViewEnabled() { return preferenceManager.isGridViewEnabled(); }
    public void setGridViewEnabled(boolean grid) { preferenceManager.setGridViewEnabled(grid); }

    public void setCustomVideoCover(@NonNull String mediaUri, @NonNull Uri pickedImage, @NonNull MediaFoundationRepository.SimpleCallback cb) {
        mediaRepository.saveCustomVideoCover(mediaUri, pickedImage, ok -> {
            if (ok) refreshMediaSummary();
            cb.onComplete(ok);
        });
    }

    public void removeCustomVideoCover(@NonNull String mediaUri, @NonNull MediaFoundationRepository.SimpleCallback cb) {
        mediaRepository.removeCustomVideoCover(mediaUri, ok -> {
            if (ok) refreshMediaSummary();
            cb.onComplete(ok);
        });
    }

    public void toggleFavorite(@NonNull String uri, @NonNull String type, @NonNull String title, @NonNull MediaFoundationRepository.FavoriteCallback cb) {
        mediaRepository.toggleFavorite(uri, type, title, ok -> {
            refreshMediaSummary();
            cb.onResult(ok);
        });
    }

    public void refreshMediaSummary() {
        Integer current = refreshTrigger.getValue();
        refreshTrigger.setValue((current == null ? 0 : current) + 1);
    }

    @NonNull public String getSelectedThemeId() { return preferencesRepository.getSelectedThemeId(); }
    public void selectTheme(@NonNull String themeId) { preferencesRepository.setSelectedThemeId(themeId); }

    public void resetCustomization() {
        preferencesRepository.resetCustomization();
        videoSortOrder.setValue(preferenceManager.getVideoSortOrder());
    }
}
