package com.mediax.player.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.mediax.player.theme.ThemeRegistry;

public class PreferenceManager {

    public static final String SORT_DATE_DESC = "date_desc";
    public static final String SORT_NAME_ASC = "name_asc";
    public static final String SORT_SIZE_DESC = "size_desc";
    public static final String SORT_DURATION_DESC = "duration_desc";

    public static final String FILTER_ALL = "all";
    public static final String FILTER_HD_720 = "hd_720";
    public static final String FILTER_FHD_1080 = "fhd_1080";
    public static final String FILTER_UHD_4K = "uhd_4k";
    public static final String FILTER_SHORT = "short_5m";
    public static final String FILTER_LONG = "long_20m";
    public static final String FILTER_FAVORITES = "favorites";

    private static final String PREFS_NAME = "mediax_user_prefs";

    private static final String KEY_THEME_ID = "selected_theme_id";
    private static final String KEY_DYNAMIC_COLOR = "dynamic_color_enabled";
    private static final String KEY_ONBOARDING_DONE = "onboarding_completed";
    private static final String KEY_GRID_VIEW = "video_grid_view";
    private static final String KEY_PRIVACY_MODE = "privacy_mode_enabled";
    private static final String KEY_VIDEO_SORT = "video_sort_order";
    private static final String KEY_HOME_STATS = "home_show_stats";
    private static final String KEY_HOME_RECENT = "home_show_recent";
    private static final String KEY_HOME_QUICK_ACTIONS = "home_show_quick_actions";

    private static final String KEY_GESTURE_BRIGHTNESS = "gesture_brightness";
    private static final String KEY_GESTURE_VOLUME = "gesture_volume";
    private static final String KEY_GESTURE_SEEK = "gesture_seek";
    private static final String KEY_GESTURE_DOUBLE_TAP = "gesture_double_tap";
    private static final String KEY_GESTURE_PINCH_ZOOM = "gesture_pinch_zoom";
    private static final String KEY_DOUBLE_TAP_SECONDS = "double_tap_seconds";
    private static final String KEY_AUTO_RESUME_VIDEO = "auto_resume_video";

    // Phase 4 Audio Effects & Playback Preferences
    private static final String KEY_EQ_ENABLED = "audio_eq_enabled";
    private static final String KEY_EQ_PRESET = "audio_eq_preset";
    private static final String KEY_EQ_BANDS_CSV = "audio_eq_bands_csv";
    private static final String KEY_BASS_STRENGTH = "audio_bass_strength";
    private static final String KEY_CROSSFADE_SEC = "audio_crossfade_sec";
    private static final String KEY_VISUALIZER_ENABLED = "audio_visualizer_enabled";

    private final SharedPreferences prefs;

    public PreferenceManager(@NonNull Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @NonNull public String getSelectedThemeId() { return prefs.getString(KEY_THEME_ID, ThemeRegistry.THEME_MIDNIGHT_PURPLE); }
    public void setSelectedThemeId(@NonNull String themeId) { prefs.edit().putString(KEY_THEME_ID, themeId).apply(); }
    public boolean isDynamicColorEnabled() { return prefs.getBoolean(KEY_DYNAMIC_COLOR, false); }
    public void setDynamicColorEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply(); }
    public boolean isOnboardingCompleted() { return prefs.getBoolean(KEY_ONBOARDING_DONE, false); }
    public void setOnboardingCompleted(boolean completed) { prefs.edit().putBoolean(KEY_ONBOARDING_DONE, completed).apply(); }
    public boolean isGridViewEnabled() { return prefs.getBoolean(KEY_GRID_VIEW, true); }
    public void setGridViewEnabled(boolean grid) { prefs.edit().putBoolean(KEY_GRID_VIEW, grid).apply(); }
    public boolean isPrivacyModeEnabled() { return prefs.getBoolean(KEY_PRIVACY_MODE, false); }
    public void setPrivacyModeEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_PRIVACY_MODE, enabled).apply(); }
    @NonNull public String getVideoSortOrder() { return prefs.getString(KEY_VIDEO_SORT, SORT_DATE_DESC); }
    public void setVideoSortOrder(@NonNull String sortOrder) { prefs.edit().putString(KEY_VIDEO_SORT, sortOrder).apply(); }
    public boolean isShowHomeStats() { return prefs.getBoolean(KEY_HOME_STATS, true); }
    public void setShowHomeStats(boolean show) { prefs.edit().putBoolean(KEY_HOME_STATS, show).apply(); }
    public boolean isShowHomeRecent() { return prefs.getBoolean(KEY_HOME_RECENT, true); }
    public void setShowHomeRecent(boolean show) { prefs.edit().putBoolean(KEY_HOME_RECENT, show).apply(); }
    public boolean isShowHomeQuickActions() { return prefs.getBoolean(KEY_HOME_QUICK_ACTIONS, true); }
    public void setShowHomeQuickActions(boolean show) { prefs.edit().putBoolean(KEY_HOME_QUICK_ACTIONS, show).apply(); }

    public boolean isGestureBrightnessEnabled() { return prefs.getBoolean(KEY_GESTURE_BRIGHTNESS, true); }
    public void setGestureBrightnessEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_GESTURE_BRIGHTNESS, enabled).apply(); }
    public boolean isGestureVolumeEnabled() { return prefs.getBoolean(KEY_GESTURE_VOLUME, true); }
    public void setGestureVolumeEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_GESTURE_VOLUME, enabled).apply(); }
    public boolean isGestureSeekEnabled() { return prefs.getBoolean(KEY_GESTURE_SEEK, true); }
    public void setGestureSeekEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_GESTURE_SEEK, enabled).apply(); }
    public boolean isGestureDoubleTapEnabled() { return prefs.getBoolean(KEY_GESTURE_DOUBLE_TAP, true); }
    public void setGestureDoubleTapEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_GESTURE_DOUBLE_TAP, enabled).apply(); }
    public boolean isGesturePinchZoomEnabled() { return prefs.getBoolean(KEY_GESTURE_PINCH_ZOOM, true); }
    public void setGesturePinchZoomEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_GESTURE_PINCH_ZOOM, enabled).apply(); }
    public int getDoubleTapSeekSeconds() { return prefs.getInt(KEY_DOUBLE_TAP_SECONDS, 10); }
    public void setDoubleTapSeekSeconds(int seconds) { prefs.edit().putInt(KEY_DOUBLE_TAP_SECONDS, seconds).apply(); }
    public boolean isAutoResumeVideo() { return prefs.getBoolean(KEY_AUTO_RESUME_VIDEO, true); }
    public void setAutoResumeVideo(boolean enabled) { prefs.edit().putBoolean(KEY_AUTO_RESUME_VIDEO, enabled).apply(); }

    public boolean isEqEnabled() { return prefs.getBoolean(KEY_EQ_ENABLED, false); }
    public void setEqEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_EQ_ENABLED, enabled).apply(); }
    public int getEqPresetIndex() { return prefs.getInt(KEY_EQ_PRESET, 0); }
    public void setEqPresetIndex(int index) { prefs.edit().putInt(KEY_EQ_PRESET, index).apply(); }
    @NonNull public String getEqBandsCsv() { return prefs.getString(KEY_EQ_BANDS_CSV, ""); }
    public void setEqBandsCsv(@NonNull String csv) { prefs.edit().putString(KEY_EQ_BANDS_CSV, csv).apply(); }
    public int getBassBoostStrength() { return prefs.getInt(KEY_BASS_STRENGTH, 0); }
    public void setBassBoostStrength(int strength) { prefs.edit().putInt(KEY_BASS_STRENGTH, Math.max(0, Math.min(1000, strength))).apply(); }
    public int getCrossfadeSeconds() { return prefs.getInt(KEY_CROSSFADE_SEC, 0); }
    public void setCrossfadeSeconds(int seconds) { prefs.edit().putInt(KEY_CROSSFADE_SEC, Math.max(0, Math.min(10, seconds))).apply(); }
    public boolean isVisualizerEnabled() { return prefs.getBoolean(KEY_VISUALIZER_ENABLED, false); }
    public void setVisualizerEnabled(boolean enabled) { prefs.edit().putBoolean(KEY_VISUALIZER_ENABLED, enabled).apply(); }

    public void resetCustomizationPreferences() {
        prefs.edit()
                .putString(KEY_THEME_ID, ThemeRegistry.THEME_MIDNIGHT_PURPLE)
                .putBoolean(KEY_DYNAMIC_COLOR, false)
                .putBoolean(KEY_GRID_VIEW, true)
                .putString(KEY_VIDEO_SORT, SORT_DATE_DESC)
                .putBoolean(KEY_HOME_STATS, true)
                .putBoolean(KEY_HOME_RECENT, true)
                .putBoolean(KEY_HOME_QUICK_ACTIONS, true)
                .putBoolean(KEY_GESTURE_BRIGHTNESS, true)
                .putBoolean(KEY_GESTURE_VOLUME, true)
                .putBoolean(KEY_GESTURE_SEEK, true)
                .putBoolean(KEY_GESTURE_DOUBLE_TAP, true)
                .putBoolean(KEY_GESTURE_PINCH_ZOOM, true)
                .putInt(KEY_DOUBLE_TAP_SECONDS, 10)
                .putBoolean(KEY_AUTO_RESUME_VIDEO, true)
                .putBoolean(KEY_EQ_ENABLED, false)
                .putInt(KEY_EQ_PRESET, 0)
                .putString(KEY_EQ_BANDS_CSV, "")
                .putInt(KEY_BASS_STRENGTH, 0)
                .putInt(KEY_CROSSFADE_SEC, 0)
                .apply();
    }
}
