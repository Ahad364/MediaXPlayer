package com.mediax.player.music;

import android.content.Context;
import android.media.MediaMetadataRetriever;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses synced .LRC files and extracts embedded local audio lyrics without unauthorized scraping.
 */
public final class LyricsManager {

    public static final class LyricLine implements Comparable<LyricLine> {
        public final long timeMs;
        @NonNull public final String text;

        public LyricLine(long timeMs, @NonNull String text) {
            this.timeMs = timeMs;
            this.text = text;
        }

        @Override
        public int compareTo(@NonNull LyricLine other) {
            return Long.compare(this.timeMs, other.timeMs);
        }
    }

    private static final Pattern LRC_TAG_PATTERN = Pattern.compile("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?\\]");

    private LyricsManager() {
    }

    @NonNull
    public static List<LyricLine> parseLrc(@NonNull String rawContent) {
        List<LyricLine> lines = new ArrayList<>();
        String normalized = rawContent.replace("﻿", "").replace("\r\n", "\n").replace("\r", "\n");
        for (String rawLine : normalized.split("\n")) {
            Matcher matcher = LRC_TAG_PATTERN.matcher(rawLine);
            List<Long> timestamps = new ArrayList<>();
            int lastEnd = 0;
            while (matcher.find()) {
                long mins = Long.parseLong(matcher.group(1));
                long secs = Long.parseLong(matcher.group(2));
                String fracStr = matcher.group(3);
                long ms = 0L;
                if (fracStr != null && !fracStr.isEmpty()) {
                    if (fracStr.length() == 1) ms = Long.parseLong(fracStr) * 100L;
                    else if (fracStr.length() == 2) ms = Long.parseLong(fracStr) * 10L;
                    else ms = Long.parseLong(fracStr.substring(0, 3));
                }
                timestamps.add((mins * 60_000L) + (secs * 1000L) + ms);
                lastEnd = matcher.end();
            }
            if (!timestamps.isEmpty()) {
                String text = rawLine.substring(lastEnd).trim();
                if (!text.isEmpty()) {
                    for (Long ts : timestamps) {
                        lines.add(new LyricLine(ts, text));
                    }
                }
            }
        }
        Collections.sort(lines);
        return lines;
    }

    public static int findActiveLineIndex(@NonNull List<LyricLine> lines, long positionMs) {
        int active = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).timeMs <= positionMs) active = i;
            else break;
        }
        return active;
    }

    @Nullable
    public static String extractPlainTitleHint(@NonNull Context context, @NonNull Uri audioUri) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(context, audioUri);
            String title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE);
            String artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
            if (title != null || artist != null) {
                return (title == null ? "" : title) + (artist == null ? "" : " — " + artist);
            }
        } catch (Exception ignored) {
        } finally {
            try { retriever.release(); } catch (Exception ignored) {}
        }
        return null;
    }
}
