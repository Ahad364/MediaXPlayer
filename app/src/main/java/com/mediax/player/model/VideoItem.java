package com.mediax.player.model;
import androidx.annotation.NonNull;
public final class VideoItem {
    public final long id, durationMs, sizeBytes, dateAddedSec; public final int width, height;
    @NonNull public final String contentUri, title, folderName, bucketId, mimeType;
    public VideoItem(long id, @NonNull String contentUri, @NonNull String title, @NonNull String folderName, @NonNull String bucketId, long durationMs, long sizeBytes, int width, int height, long dateAddedSec, @NonNull String mimeType) {
        this.id = id; this.contentUri = contentUri; this.title = title; this.folderName = folderName; this.bucketId = bucketId; this.durationMs = durationMs; this.sizeBytes = sizeBytes; this.width = width; this.height = height; this.dateAddedSec = dateAddedSec; this.mimeType = mimeType;
    }
    public int getMinDimension() { return Math.min(width, height); }
    @NonNull public String getResolutionTag() {
        int maxDim = Math.max(width, height), minDim = Math.min(width, height);
        if (maxDim >= 3840 || minDim >= 2160) return "4K";
        if (minDim >= 1080) return "1080p";
        if (minDim >= 720) return "720p";
        if (minDim > 0) return minDim + "p";
        return "HD";
    }
}
