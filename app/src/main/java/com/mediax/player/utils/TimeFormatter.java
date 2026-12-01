package com.mediax.player.utils;
import androidx.annotation.NonNull;
import java.util.Locale;
public final class TimeFormatter {
    private TimeFormatter() {}
    @NonNull public static String formatDuration(long durationMs) {
        if (durationMs <= 0L) return "00:00";
        long totalSeconds = durationMs / 1000L, s = totalSeconds % 60L, m = (totalSeconds / 60L) % 60L, h = totalSeconds / 3600L;
        if (h > 0L) return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
        return String.format(Locale.US, "%02d:%02d", m, s);
    }
    @NonNull public static String formatFileSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0; if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0; if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb);
        return String.format(Locale.US, "%.2f GB", mb / 1024.0);
    }
}
