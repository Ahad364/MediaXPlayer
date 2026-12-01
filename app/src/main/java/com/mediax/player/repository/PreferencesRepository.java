package com.mediax.player.repository;
import androidx.annotation.NonNull;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.theme.ThemeManager;
public class PreferencesRepository {
    private final PreferenceManager preferenceManager;
    public PreferencesRepository(@NonNull PreferenceManager p) { this.preferenceManager = p; }
    @NonNull public String getSelectedThemeId() { return preferenceManager.getSelectedThemeId(); }
    public void setSelectedThemeId(@NonNull String id) { preferenceManager.setSelectedThemeId(id); ThemeManager.applyAppNightMode(id); }
    public void resetCustomization() { preferenceManager.resetCustomizationPreferences(); ThemeManager.applyAppNightMode(preferenceManager.getSelectedThemeId()); }
}
