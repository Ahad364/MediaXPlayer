package com.mediax.player.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.mediax.player.theme.ThemeRegistry;

/**
 * Manages non-sensitive user preferences locally via SharedPreferences.
 */
public class PreferenceManager {

    private static final String PREFS_NAME = "mediax_user_prefs";

    private static final String KEY_THEME_ID = "selected_theme_id";
    private static final String KEY_DYNAMIC_COLOR = "dynamic_color_enabled";
    private static final String KEY_ONBOARDING_DONE = "onboarding_completed";
    private static final String KEY_GRID_VIEW = "video_grid_view";
    private static final String KEY_PRIVACY_MODE = "privacy_mode_enabled";

    private final SharedPreferences prefs;

    public PreferenceManager(@NonNull Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @NonNull
    public String getSelectedThemeId() {
        return prefs.getString(KEY_THEME_ID, ThemeRegistry.THEME_MIDNIGHT_PURPLE);
    }

    public void setSelectedThemeId(@NonNull String themeId) {
        prefs.edit().putString(KEY_THEME_ID, themeId).apply();
    }

    public boolean isDynamicColorEnabled() {
        return prefs.getBoolean(KEY_DYNAMIC_COLOR, false);
    }

    public void setDynamicColorEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply();
    }

    public boolean isOnboardingCompleted() {
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false);
    }

    public void setOnboardingCompleted(boolean completed) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, completed).apply();
    }

    public boolean isGridViewEnabled() {
        return prefs.getBoolean(KEY_GRID_VIEW, true);
    }

    public void setGridViewEnabled(boolean grid) {
        prefs.edit().putBoolean(KEY_GRID_VIEW, grid).apply();
    }

    public boolean isPrivacyModeEnabled() {
        return prefs.getBoolean(KEY_PRIVACY_MODE, false);
    }

    public void setPrivacyModeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_PRIVACY_MODE, enabled).apply();
    }

    public void resetCustomizationPreferences() {
        prefs.edit()
                .putString(KEY_THEME_ID, ThemeRegistry.THEME_MIDNIGHT_PURPLE)
                .putBoolean(KEY_DYNAMIC_COLOR, false)
                .putBoolean(KEY_GRID_VIEW, true)
                .apply();
    }
}
