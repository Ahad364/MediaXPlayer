package com.mediax.player.theme;

import android.app.Activity;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.color.DynamicColors;
import com.mediax.player.data.PreferenceManager;

public final class ThemeManager {

    private ThemeManager() {
    }

    public static void applyTheme(@NonNull Activity activity, @NonNull PreferenceManager prefs) {
        ThemeRegistry.ThemeSpec spec = ThemeRegistry.findById(prefs.getSelectedThemeId());
        activity.setTheme(spec.styleRes);
        if (prefs.isDynamicColorEnabled()) {
            DynamicColors.applyToActivityIfAvailable(activity);
        }
        applyPrivacyFlag(activity, prefs.isPrivacyModeEnabled());
    }

    public static void applyPrivacyFlag(@NonNull Activity activity, boolean privacyEnabled) {
        if (privacyEnabled) {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    public static void applyAppNightMode(@NonNull String themeId) {
        ThemeRegistry.ThemeSpec spec = ThemeRegistry.findById(themeId);
        AppCompatDelegate.setDefaultNightMode(
                spec.isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
