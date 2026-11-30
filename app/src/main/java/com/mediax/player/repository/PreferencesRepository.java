package com.mediax.player.repository;

import androidx.annotation.NonNull;

import com.mediax.player.data.PreferenceManager;
import com.mediax.player.theme.ThemeManager;

/**
 * Coordinates theme selection and user customization settings.
 */
public class PreferencesRepository {

    private final PreferenceManager preferenceManager;

    public PreferencesRepository(@NonNull PreferenceManager preferenceManager) {
        this.preferenceManager = preferenceManager;
    }

    @NonNull
    public String getSelectedThemeId() {
        return preferenceManager.getSelectedThemeId();
    }

    public void setSelectedThemeId(@NonNull String themeId) {
        preferenceManager.setSelectedThemeId(themeId);
        ThemeManager.applyAppNightMode(themeId);
    }

    public void resetCustomization() {
        preferenceManager.resetCustomizationPreferences();
        ThemeManager.applyAppNightMode(preferenceManager.getSelectedThemeId());
    }
}
