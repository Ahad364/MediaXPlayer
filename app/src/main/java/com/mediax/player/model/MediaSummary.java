package com.mediax.player.model;
public final class MediaSummary {
    private final int videoCount, audioCount; private final boolean hasMediaPermission;
    public MediaSummary(int v, int a, boolean p) { videoCount = v; audioCount = a; hasMediaPermission = p; }
    public int getVideoCount() { return videoCount; } public int getAudioCount() { return audioCount; } public boolean hasMediaPermission() { return hasMediaPermission; }
}
