package com.mediax.player;
import static org.junit.Assert.*;
import com.mediax.player.theme.ThemeRegistry;
import org.junit.Test;
public class ThemeRegistryTest {
    @Test public void tenThemes() { assertTrue(ThemeRegistry.getAllThemes().size() >= 10); }
    @Test public void fallback() { assertEquals(ThemeRegistry.THEME_MIDNIGHT_PURPLE, ThemeRegistry.findById("x").id); }
}
