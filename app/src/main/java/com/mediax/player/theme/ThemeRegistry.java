package com.mediax.player.theme;
import androidx.annotation.*;
import com.mediax.player.R;
import java.util.*;
public final class ThemeRegistry {
    public static final String THEME_MIDNIGHT_PURPLE = "midnight_purple", THEME_OCEAN_BLUE = "ocean_blue", THEME_EMERALD_DARK = "emerald_dark", THEME_PURE_LIGHT = "pure_light", THEME_AMOLED_BLACK = "amoled_black", THEME_SUNSET_ORANGE = "sunset_orange", THEME_ROSE_PINK = "rose_pink", THEME_GRAPHITE_GRAY = "graphite_gray", THEME_CYBER_CYAN = "cyber_cyan", THEME_ROYAL_GOLD = "royal_gold";
    public static final class ThemeSpec {
        public final String id, displayName; public final boolean isDark;
        @StyleRes public final int styleRes; @ColorInt public final int primaryPreviewColor, surfacePreviewColor;
        public ThemeSpec(@NonNull String id, @NonNull String displayName, boolean isDark, @StyleRes int styleRes, @ColorInt int p, @ColorInt int s) { this.id = id; this.displayName = displayName; this.isDark = isDark; this.styleRes = styleRes; this.primaryPreviewColor = p; this.surfacePreviewColor = s; }
    }
    private static final List<ThemeSpec> ALL_THEMES = Collections.unmodifiableList(Arrays.asList(
        new ThemeSpec(THEME_MIDNIGHT_PURPLE, "Midnight Purple", true, R.style.Theme_MediaX_MidnightPurple, 0xFFA78BFA, 0xFF0F0B1A),
        new ThemeSpec(THEME_OCEAN_BLUE, "Ocean Blue", true, R.style.Theme_MediaX_OceanBlue, 0xFF38BDF8, 0xFF081421),
        new ThemeSpec(THEME_EMERALD_DARK, "Emerald Dark", true, R.style.Theme_MediaX_EmeraldDark, 0xFF34D399, 0xFF071A14),
        new ThemeSpec(THEME_PURE_LIGHT, "Pure Light", false, R.style.Theme_MediaX_PureLight, 0xFF6D28D9, 0xFFF8F7FC),
        new ThemeSpec(THEME_AMOLED_BLACK, "AMOLED Black", true, R.style.Theme_MediaX_AmoledBlack, 0xFFA78BFA, 0xFF000000),
        new ThemeSpec(THEME_SUNSET_ORANGE, "Sunset Orange", true, R.style.Theme_MediaX_SunsetOrange, 0xFFFB923C, 0xFF1A0F08),
        new ThemeSpec(THEME_ROSE_PINK, "Rose Pink", true, R.style.Theme_MediaX_RosePink, 0xFFFB7185, 0xFF1C0C14),
        new ThemeSpec(THEME_GRAPHITE_GRAY, "Graphite Gray", true, R.style.Theme_MediaX_GraphiteGray, 0xFF9CA3AF, 0xFF121316),
        new ThemeSpec(THEME_CYBER_CYAN, "Cyber Cyan", true, R.style.Theme_MediaX_CyberCyan, 0xFF22D3EE, 0xFF07171B),
        new ThemeSpec(THEME_ROYAL_GOLD, "Royal Gold", true, R.style.Theme_MediaX_RoyalGold, 0xFFFBBF24, 0xFF1A1508)));
    private ThemeRegistry() {}
    @NonNull public static List<ThemeSpec> getAllThemes() { return ALL_THEMES; }
    @NonNull public static ThemeSpec findById(@NonNull String id) { for (ThemeSpec s : ALL_THEMES) if (s.id.equals(id)) return s; return ALL_THEMES.get(0); }
}
