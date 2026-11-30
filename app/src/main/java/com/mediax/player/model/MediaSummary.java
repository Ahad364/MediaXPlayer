package com.mediax.player.model;

/**
 * Real device MediaStore count summary for the Phase 1 foundation dashboard.
 */
public final class MediaSummary {
    private final int videoCount;
    private final int audioCount;
    private final boolean hasMediaPermission;

    public MediaSummary(int videoCount, int audioCount, boolean hasMediaPermission) {
        this.videoCount = videoCount;
        this.audioCount = audioCount;
        this.hasMediaPermission = hasMediaPermission;
    }

    public int getVideoCount() {
        return videoCount;
    }

    public int getAudioCount() {
        return audioCount;
    }

    public boolean hasMediaPermission() {
        return hasMediaPermission;
    }
}
