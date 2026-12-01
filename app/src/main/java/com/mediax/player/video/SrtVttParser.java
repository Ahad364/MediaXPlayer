package com.mediax.player.video;
import androidx.annotation.*;
import java.util.*;
import java.util.regex.*;
public final class SrtVttParser {
    public static final class TimedCue { public final long startMs, endMs; @NonNull public final String text; public TimedCue(long s, long e, @NonNull String t) { startMs = s; endMs = e; text = t; } }
    private static final Pattern TS = Pattern.compile("(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[.,](\\d{3})\\s*-->\\s*(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[.,](\\d{3})");
    private SrtVttParser() {}
    @NonNull public static List<TimedCue> parse(@NonNull String raw) {
        List<TimedCue> cues = new ArrayList<>();
        String[] blocks = raw.replace("﻿", "").replace("\r\n", "\n").replace("\r", "\n").split("\n\\s*\n");
        for (String b : blocks) {
            String t = b.trim(); if (t.isEmpty() || t.startsWith("WEBVTT") || t.startsWith("NOTE")) continue;
            String[] lines = t.split("\n"); int idx = -1; Matcher m = null;
            for (int i = 0; i < lines.length; i++) { Matcher mm = TS.matcher(lines[i].trim()); if (mm.find()) { idx = i; m = mm; break; } }
            if (idx < 0 || m == null) continue;
            long s = toMs(m.group(1), m.group(2), m.group(3), m.group(4)), e = toMs(m.group(5), m.group(6), m.group(7), m.group(8));
            StringBuilder sb = new StringBuilder(); for (int i = idx + 1; i < lines.length; i++) { if (sb.length() > 0) sb.append("\n"); sb.append(lines[i]); }
            String cleaned = sb.toString().replaceAll("<[^>]+>", "").trim();
            if (!cleaned.isEmpty() && e > s) cues.add(new TimedCue(s, e, cleaned));
        }
        return cues;
    }
    @Nullable public static String findActiveText(@NonNull List<TimedCue> cues, long pos, long delay) {
        long adj = pos - delay; if (adj < 0L) return null; StringBuilder active = null;
        for (TimedCue c : cues) if (adj >= c.startMs && adj <= c.endMs) { if (active == null) active = new StringBuilder(c.text); else active.append("\n").append(c.text); }
        return active == null ? null : active.toString();
    }
    private static long toMs(@Nullable String h, @NonNull String m, @NonNull String s, @NonNull String ms) {
        return ((h == null || h.isEmpty() ? 0L : Long.parseLong(h)) * 3600_000L) + (Long.parseLong(m) * 60_000L) + (Long.parseLong(s) * 1000L) + Long.parseLong(ms);
    }
}
