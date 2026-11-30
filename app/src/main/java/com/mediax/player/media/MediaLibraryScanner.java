package com.mediax.player.media;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.annotation.NonNull;

import com.mediax.player.data.PreferenceManager;
import com.mediax.player.model.AudioItem;
import com.mediax.player.model.FolderItem;
import com.mediax.player.model.VideoItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Queries real device media collections via Android Scoped Storage MediaStore APIs.
 */
public final class MediaLibraryScanner {

    private MediaLibraryScanner() {
    }

    @NonNull
    public static List<VideoItem> scanVideos(@NonNull Context context,
                                             @NonNull List<String> hiddenBuckets,
                                             @NonNull String sortOrder) {
        List<VideoItem> results = new ArrayList<>();
        Set<String> hiddenSet = new HashSet<>(hiddenBuckets);
        ContentResolver resolver = context.getContentResolver();

        String[] projection = new String[]{
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Video.Media.BUCKET_ID,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT,
                MediaStore.Video.Media.DATE_ADDED,
                MediaStore.Video.Media.MIME_TYPE
        };

        try (Cursor cursor = resolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                MediaStore.Video.Media.DATE_ADDED + " DESC"
        )) {
            if (cursor == null) return results;

            int idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
            int nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);
            int bucketNameCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME);
            int bucketIdCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_ID);
            int durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION);
            int sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE);
            int widthCol = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH);
            int heightCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT);
            int dateCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED);
            int mimeCol = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idCol);
                String bucketId = bucketIdCol >= 0 && cursor.getString(bucketIdCol) != null
                        ? cursor.getString(bucketIdCol) : "default";
                if (hiddenSet.contains(bucketId)) continue;

                Uri uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);
                String title = nonNull(cursor.getString(nameCol), "Video");
                String folder = bucketNameCol >= 0 ? nonNull(cursor.getString(bucketNameCol), "Internal") : "Internal";
                long duration = durCol >= 0 ? cursor.getLong(durCol) : 0L;
                long size = sizeCol >= 0 ? cursor.getLong(sizeCol) : 0L;
                int w = widthCol >= 0 ? cursor.getInt(widthCol) : 0;
                int h = heightCol >= 0 ? cursor.getInt(heightCol) : 0;
                long dateAdded = dateCol >= 0 ? cursor.getLong(dateCol) : 0L;
                String mime = mimeCol >= 0 ? nonNull(cursor.getString(mimeCol), "video/*") : "video/*";

                results.add(new VideoItem(id, uri.toString(), title, folder, bucketId, duration, size, w, h, dateAdded, mime));
            }
        }

        sortVideos(results, sortOrder);
        return results;
    }

    @NonNull
    public static List<AudioItem> scanAudio(@NonNull Context context,
                                            @NonNull List<String> hiddenBuckets) {
        List<AudioItem> results = new ArrayList<>();
        Set<String> hiddenSet = new HashSet<>(hiddenBuckets);
        ContentResolver resolver = context.getContentResolver();

        String[] projection = new String[]{
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.ALBUM_ID,
                MediaStore.Audio.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Audio.Media.BUCKET_ID,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.DATE_ADDED
        };

        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";

        try (Cursor cursor = resolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                MediaStore.Audio.Media.TITLE + " ASC"
        )) {
            if (cursor == null) return results;

            int idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
            int titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
            int artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);
            int albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM);
            int albumIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID);
            int bucketNameCol = cursor.getColumnIndex(MediaStore.Audio.Media.BUCKET_DISPLAY_NAME);
            int bucketIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.BUCKET_ID);
            int durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION);
            int sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE);
            int dateCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idCol);
                String bucketId = bucketIdCol >= 0 && cursor.getString(bucketIdCol) != null
                        ? cursor.getString(bucketIdCol) : "audio_default";
                if (hiddenSet.contains(bucketId)) continue;

                Uri uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);
                String title = titleCol >= 0 ? nonNull(cursor.getString(titleCol), "Unknown Track") : "Unknown Track";
                String artist = artistCol >= 0 ? nonNull(cursor.getString(artistCol), "Unknown Artist") : "Unknown Artist";
                String album = albumCol >= 0 ? nonNull(cursor.getString(albumCol), "Unknown Album") : "Unknown Album";
                long albumId = albumIdCol >= 0 ? cursor.getLong(albumIdCol) : 0L;
                String folder = bucketNameCol >= 0 ? nonNull(cursor.getString(bucketNameCol), "Music") : "Music";
                long duration = durCol >= 0 ? cursor.getLong(durCol) : 0L;
                long size = sizeCol >= 0 ? cursor.getLong(sizeCol) : 0L;
                long dateAdded = dateCol >= 0 ? cursor.getLong(dateCol) : 0L;

                results.add(new AudioItem(id, uri.toString(), title, artist, album, albumId, folder, bucketId, duration, size, dateAdded));
            }
        }
        return results;
    }

    @NonNull
    public static List<FolderItem> aggregateFolders(@NonNull List<VideoItem> videos,
                                                    @NonNull List<AudioItem> audios) {
        Map<String, FolderAccumulator> map = new LinkedHashMap<>();

        for (VideoItem v : videos) {
            FolderAccumulator acc = map.get(v.bucketId);
            if (acc == null) {
                acc = new FolderAccumulator(v.bucketId, v.folderName);
                map.put(v.bucketId, acc);
            }
            acc.videoCount++;
            acc.totalBytes += v.sizeBytes;
        }

        for (AudioItem a : audios) {
            FolderAccumulator acc = map.get(a.bucketId);
            if (acc == null) {
                acc = new FolderAccumulator(a.bucketId, a.folderName);
                map.put(a.bucketId, acc);
            }
            acc.audioCount++;
            acc.totalBytes += a.sizeBytes;
        }

        List<FolderItem> folders = new ArrayList<>();
        for (FolderAccumulator acc : map.values()) {
            folders.add(new FolderItem(acc.bucketId, acc.name, acc.videoCount, acc.audioCount, acc.totalBytes));
        }
        Collections.sort(folders, (a, b) -> a.name.toLowerCase(Locale.ROOT).compareTo(b.name.toLowerCase(Locale.ROOT)));
        return folders;
    }

    private static void sortVideos(@NonNull List<VideoItem> videos, @NonNull String sortOrder) {
        Comparator<VideoItem> comparator;
        switch (sortOrder) {
            case PreferenceManager.SORT_NAME_ASC:
                comparator = (a, b) -> a.title.toLowerCase(Locale.ROOT).compareTo(b.title.toLowerCase(Locale.ROOT));
                break;
            case PreferenceManager.SORT_SIZE_DESC:
                comparator = (a, b) -> Long.compare(b.sizeBytes, a.sizeBytes);
                break;
            case PreferenceManager.SORT_DURATION_DESC:
                comparator = (a, b) -> Long.compare(b.durationMs, a.durationMs);
                break;
            case PreferenceManager.SORT_DATE_DESC:
            default:
                comparator = (a, b) -> Long.compare(b.dateAddedSec, a.dateAddedSec);
                break;
        }
        Collections.sort(videos, comparator);
    }

    @NonNull
    private static String nonNull(String value, @NonNull String fallback) {
        return (value == null || value.trim().isEmpty() || "<unknown>".equalsIgnoreCase(value)) ? fallback : value;
    }

    private static final class FolderAccumulator {
        final String bucketId;
        final String name;
        int videoCount;
        int audioCount;
        long totalBytes;

        FolderAccumulator(String bucketId, String name) {
            this.bucketId = bucketId;
            this.name = name;
        }
    }
}
