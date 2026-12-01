package com.mediax.player.model;
import androidx.annotation.NonNull;
public final class FolderItem {
    @NonNull public final String bucketId, name; public final int videoCount, audioCount; public final long totalSizeBytes;
    public FolderItem(@NonNull String bucketId, @NonNull String name, int videoCount, int audioCount, long totalSizeBytes) {
        this.bucketId = bucketId; this.name = name; this.videoCount = videoCount; this.audioCount = audioCount; this.totalSizeBytes = totalSizeBytes;
    }
    public int getTotalMediaCount() { return videoCount + audioCount; }
}
