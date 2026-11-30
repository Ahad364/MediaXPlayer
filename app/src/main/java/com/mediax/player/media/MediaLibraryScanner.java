package com.mediax.player.media;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.model.*;
import java.util.*;
public final class MediaLibraryScanner {
    private MediaLibraryScanner() {}
    @NonNull public static List<VideoItem> scanVideos(@NonNull Context context, @NonNull List<String> hiddenBuckets, @NonNull String sortOrder) {
        List<VideoItem> results = new ArrayList<>();
        Set<String> hiddenSet = new HashSet<>(hiddenBuckets);
        ContentResolver resolver = context.getContentResolver();
        String[] projection = {MediaStore.Video.Media._ID, MediaStore.Video.Media.DISPLAY_NAME, MediaStore.Video.Media.BUCKET_DISPLAY_NAME, MediaStore.Video.Media.BUCKET_ID, MediaStore.Video.Media.DURATION, MediaStore.Video.Media.SIZE, MediaStore.Video.Media.WIDTH, MediaStore.Video.Media.HEIGHT, MediaStore.Video.Media.DATE_ADDED, MediaStore.Video.Media.MIME_TYPE};
        try (Cursor cursor = resolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, projection, null, null, MediaStore.Video.Media.DATE_ADDED + " DESC")) {
            if (cursor == null) return results;
            int idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
            int nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);
            int bNameCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME);
            int bIdCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_ID);
            int durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION);
            int sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE);
            int wCol = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH);
            int hCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT);
            int dateCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED);
            int mimeCol = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE);
            while (cursor.moveToNext()) {
                long id = cursor.getLong(idCol);
                String bucketId = bIdCol >= 0 && cursor.getString(bIdCol) != null ? cursor.getString(bIdCol) : "default";
                if (hiddenSet.contains(bucketId)) continue;
                Uri uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);
                results.add(new VideoItem(id, uri.toString(), nonNull(cursor.getString(nameCol), "Video"), bNameCol >= 0 ? nonNull(cursor.getString(bNameCol), "Internal") : "Internal", bucketId, durCol >= 0 ? cursor.getLong(durCol) : 0L, sizeCol >= 0 ? cursor.getLong(sizeCol) : 0L, wCol >= 0 ? cursor.getInt(wCol) : 0, hCol >= 0 ? cursor.getInt(hCol) : 0, dateCol >= 0 ? cursor.getLong(dateCol) : 0L, mimeCol >= 0 ? nonNull(cursor.getString(mimeCol), "video/*") : "video/*"));
            }
        }
        sortVideos(results, sortOrder);
        return results;
    }
    @NonNull public static List<AudioItem> scanAudio(@NonNull Context context, @NonNull List<String> hiddenBuckets) {
        List<AudioItem> results = new ArrayList<>();
        Set<String> hiddenSet = new HashSet<>(hiddenBuckets);
        ContentResolver resolver = context.getContentResolver();
        String[] projection = {MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.ALBUM, MediaStore.Audio.Media.ALBUM_ID, MediaStore.Audio.Media.BUCKET_DISPLAY_NAME, MediaStore.Audio.Media.BUCKET_ID, MediaStore.Audio.Media.DURATION, MediaStore.Audio.Media.SIZE, MediaStore.Audio.Media.DATE_ADDED};
        try (Cursor cursor = resolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, projection, MediaStore.Audio.Media.IS_MUSIC + " != 0", null, MediaStore.Audio.Media.TITLE + " ASC")) {
            if (cursor == null) return results;
            int idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
            int tCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
            int arCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);
            int alCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM);
            int alIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID);
            int bNameCol = cursor.getColumnIndex(MediaStore.Audio.Media.BUCKET_DISPLAY_NAME);
            int bIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.BUCKET_ID);
            int durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION);
            int sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE);
            int dateCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED);
            while (cursor.moveToNext()) {
                long id = cursor.getLong(idCol);
                String bucketId = bIdCol >= 0 && cursor.getString(bIdCol) != null ? cursor.getString(bIdCol) : "audio_default";
                if (hiddenSet.contains(bucketId)) continue;
                Uri uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);
                results.add(new AudioItem(id, uri.toString(), tCol >= 0 ? nonNull(cursor.getString(tCol), "Unknown Track") : "Unknown Track", arCol >= 0 ? nonNull(cursor.getString(arCol), "Unknown Artist") : "Unknown Artist", alCol >= 0 ? nonNull(cursor.getString(alCol), "Unknown Album") : "Unknown Album", alIdCol >= 0 ? cursor.getLong(alIdCol) : 0L, bNameCol >= 0 ? nonNull(cursor.getString(bNameCol), "Music") : "Music", bucketId, durCol >= 0 ? cursor.getLong(durCol) : 0L, sizeCol >= 0 ? cursor.getLong(sizeCol) : 0L, dateCol >= 0 ? cursor.getLong(dateCol) : 0L));
            }
        }
        return results;
    }
    @NonNull public static List<FolderItem> aggregateFolders(@NonNull List<VideoItem> videos, @NonNull List<AudioItem> audios) {
        Map<String, FolderAcc> map = new LinkedHashMap<>();
        for (VideoItem v : videos) { FolderAcc a = map.computeIfAbsent(v.bucketId, k -> new FolderAcc(v.bucketId, v.folderName)); a.v++; a.b += v.sizeBytes; }
        for (AudioItem au : audios) { FolderAcc a = map.computeIfAbsent(au.bucketId, k -> new FolderAcc(au.bucketId, au.folderName)); a.a++; a.b += au.sizeBytes; }
        List<FolderItem> out = new ArrayList<>();
        for (FolderAcc f : map.values()) out.add(new FolderItem(f.id, f.name, f.v, f.a, f.b));
        Collections.sort(out, (x, y) -> x.name.toLowerCase(Locale.ROOT).compareTo(y.name.toLowerCase(Locale.ROOT)));
        return out;
    }
    private static void sortVideos(@NonNull List<VideoItem> list, @NonNull String sort) {
        Comparator<VideoItem> c;
        switch (sort) {
            case PreferenceManager.SORT_NAME_ASC: c = (a, b) -> a.title.toLowerCase(Locale.ROOT).compareTo(b.title.toLowerCase(Locale.ROOT)); break;
            case PreferenceManager.SORT_SIZE_DESC: c = (a, b) -> Long.compare(b.sizeBytes, a.sizeBytes); break;
            case PreferenceManager.SORT_DURATION_DESC: c = (a, b) -> Long.compare(b.durationMs, a.durationMs); break;
            default: c = (a, b) -> Long.compare(b.dateAddedSec, a.dateAddedSec); break;
        }
        Collections.sort(list, c);
    }
    @NonNull private static String nonNull(String v, @NonNull String fb) { return (v == null || v.trim().isEmpty() || "<unknown>".equalsIgnoreCase(v)) ? fb : v; }
    private static final class FolderAcc { final String id, name; int v, a; long b; FolderAcc(String id, String name) { this.id = id; this.name = name; } }
}
