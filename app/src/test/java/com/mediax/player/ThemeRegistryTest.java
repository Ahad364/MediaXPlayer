package com.mediax.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.mediax.player.theme.ThemeRegistry;

import org.junit.Test;

public class ThemeRegistryTest {

    @Test
    public void registry_containsAtLeastTenThemes() {
        assertTrue(ThemeRegistry.getAllThemes().size() >= 10);
    }

    @Test
    public void unknownTheme_fallsBackToMidnightPurple() {
        ThemeRegistry.ThemeSpec spec = ThemeRegistry.findById("non_existent_theme");
        assertEquals(ThemeRegistry.THEME_MIDNIGHT_PURPLE, spec.id);
    }
}
