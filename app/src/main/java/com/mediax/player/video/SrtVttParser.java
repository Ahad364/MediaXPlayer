package com.mediax.player.video;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java parser for SubRip (.srt) and WebVTT (.vtt) subtitle files with delay-aware lookup.
 */
public final class SrtVttParser {

    public static final class TimedCue {
        public final long startMs;
        public final long endMs;
        @NonNull public final String text;

        public TimedCue(long startMs, long endMs, @NonNull String text) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.text = text;
        }
    }

    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile(
            "(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[.,](\\d{3})\\s*-->\\s*(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[.,](\\d{3})"
    );

    private SrtVttParser() {
    }

    @NonNull
    public static List<TimedCue> parse(@NonNull String rawContent) {
        List<TimedCue> cues = new ArrayList<>();
        String normalized = rawContent.replace("﻿", "").replace("\r\n", "\n").replace("\r", "\n");
        String[] blocks = normalized.split("\n\\s*\n");

        for (String block : blocks) {
            String trimmed = block.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("WEBVTT") || trimmed.startsWith("NOTE")) {
                continue;
            }
            String[] lines = trimmed.split("\n");
            int timeLineIdx = -1;
            Matcher matched = null;
            for (int i = 0; i < lines.length; i++) {
                Matcher m = TIMESTAMP_PATTERN.matcher(lines[i].trim());
                if (m.find()) {
                    timeLineIdx = i;
                    matched = m;
                    break;
                }
            }
            if (timeLineIdx < 0 || matched == null) continue;

            long startMs = toMillis(matched.group(1), matched.group(2), matched.group(3), matched.group(4));
            long endMs = toMillis(matched.group(5), matched.group(6), matched.group(7), matched.group(8));

            StringBuilder textBuilder = new StringBuilder();
            for (int i = timeLineIdx + 1; i < lines.length; i++) {
                if (textBuilder.length() > 0) textBuilder.append("\n");
                textBuilder.append(lines[i]);
            }
            String cleaned = textBuilder.toString().replaceAll("<[^>]+>", "").trim();
            if (!cleaned.isEmpty() && endMs > startMs) {
                cues.add(new TimedCue(startMs, endMs, cleaned));
            }
        }
        return cues;
    }

    @Nullable
    public static String findActiveText(@NonNull List<TimedCue> cues, long playbackPosMs, long subtitleDelayMs) {
        // Positive delay means subtitles appear later -> subtract delay from current playback clock
        long adjustedPos = playbackPosMs - subtitleDelayMs;
        if (adjustedPos < 0L) return null;
        StringBuilder active = null;
        for (TimedCue cue : cues) {
            if (adjustedPos >= cue.startMs && adjustedPos <= cue.endMs) {
                if (active == null) {
                    active = new StringBuilder(cue.text);
                } else {
                    active.append("\n").append(cue.text);
                }
            }
        }
        return active == null ? null : active.toString();
    }

    private static long toMillis(@Nullable String h, @NonNull String m, @NonNull String s, @NonNull String ms) {
        long hours = (h == null || h.isEmpty()) ? 0L : Long.parseLong(h);
        long mins = Long.parseLong(m);
        long secs = Long.parseLong(s);
        long millis = Long.parseLong(ms);
        return (hours * 3600_000L) + (mins * 60_000L) + (secs * 1000L) + millis;
    }
}
