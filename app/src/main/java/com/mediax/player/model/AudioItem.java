package com.mediax.player.model;

import androidx.annotation.NonNull;

public final class AudioItem {
    public final long id;
    @NonNull public final String contentUri;
    @NonNull public final String title;
    @NonNull public final String artist;
    @NonNull public final String album;
    public final long albumId;
    @NonNull public final String folderName;
    @NonNull public final String bucketId;
    public final long durationMs;
    public final long sizeBytes;
    public final long dateAddedSec;

    public AudioItem(long id,
                     @NonNull String contentUri,
                     @NonNull String title,
                     @NonNull String artist,
                     @NonNull String album,
                     long albumId,
                     @NonNull String folderName,
                     @NonNull String bucketId,
                     long durationMs,
                     long sizeBytes,
                     long dateAddedSec) {
        this.id = id;
        this.contentUri = contentUri;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.albumId = albumId;
        this.folderName = folderName;
        this.bucketId = bucketId;
        this.durationMs = durationMs;
        this.sizeBytes = sizeBytes;
        this.dateAddedSec = dateAddedSec;
    }
}
