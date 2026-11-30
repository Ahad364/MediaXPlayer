package com.mediax.player.theme;

import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Applies saved Material Design 3 theme overlays and night mode settings.
 */
public final class ThemeManager {

    private ThemeManager() {
    }

    public static void applyTheme(@NonNull Activity activity, @NonNull String themeId) {
        ThemeRegistry.ThemeSpec spec = ThemeRegistry.findById(themeId);
        activity.setTheme(spec.styleRes);
    }

    public static void applyAppNightMode(@NonNull String themeId) {
        ThemeRegistry.ThemeSpec spec = ThemeRegistry.findById(themeId);
        AppCompatDelegate.setDefaultNightMode(
                spec.isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
