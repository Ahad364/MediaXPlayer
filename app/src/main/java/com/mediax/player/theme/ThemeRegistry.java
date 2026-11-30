package com.mediax.player.theme;

import androidx.annotation.NonNull;
import androidx.annotation.StyleRes;

import com.mediax.player.R;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Registry of MediaX Player's 10 original themes (Midnight Purple default).
 */
public final class ThemeRegistry {

    public static final String THEME_MIDNIGHT_PURPLE = "midnight_purple";
    public static final String THEME_OCEAN_BLUE = "ocean_blue";
    public static final String THEME_EMERALD_DARK = "emerald_dark";
    public static final String THEME_PURE_LIGHT = "pure_light";
    public static final String THEME_AMOLED_BLACK = "amoled_black";
    public static final String THEME_SUNSET_ORANGE = "sunset_orange";
    public static final String THEME_ROSE_PINK = "rose_pink";
    public static final String THEME_GRAPHITE_GRAY = "graphite_gray";
    public static final String THEME_CYBER_CYAN = "cyber_cyan";
    public static final String THEME_ROYAL_GOLD = "royal_gold";

    public static final class ThemeSpec {
        public final String id;
        public final String displayName;
        public final boolean isDark;
        @StyleRes
        public final int styleRes;

        public ThemeSpec(@NonNull String id, @NonNull String displayName, boolean isDark, @StyleRes int styleRes) {
            this.id = id;
            this.displayName = displayName;
            this.isDark = isDark;
            this.styleRes = styleRes;
        }
    }

    private static final List<ThemeSpec> ALL_THEMES = Collections.unmodifiableList(Arrays.asList(
            new ThemeSpec(THEME_MIDNIGHT_PURPLE, "Midnight Purple", true, R.style.Theme_MediaX_MidnightPurple),
            new ThemeSpec(THEME_OCEAN_BLUE, "Ocean Blue", true, R.style.Theme_MediaX_OceanBlue),
            new ThemeSpec(THEME_EMERALD_DARK, "Emerald Dark", true, R.style.Theme_MediaX_EmeraldDark),
            new ThemeSpec(THEME_PURE_LIGHT, "Pure Light", false, R.style.Theme_MediaX_PureLight),
            new ThemeSpec(THEME_AMOLED_BLACK, "AMOLED Black", true, R.style.Theme_MediaX_AmoledBlack),
            new ThemeSpec(THEME_SUNSET_ORANGE, "Sunset Orange", true, R.style.Theme_MediaX_SunsetOrange),
            new ThemeSpec(THEME_ROSE_PINK, "Rose Pink", true, R.style.Theme_MediaX_RosePink),
            new ThemeSpec(THEME_GRAPHITE_GRAY, "Graphite Gray", true, R.style.Theme_MediaX_GraphiteGray),
            new ThemeSpec(THEME_CYBER_CYAN, "Cyber Cyan", true, R.style.Theme_MediaX_CyberCyan),
            new ThemeSpec(THEME_ROYAL_GOLD, "Royal Gold", true, R.style.Theme_MediaX_RoyalGold)
    ));

    private ThemeRegistry() {
    }

    @NonNull
    public static List<ThemeSpec> getAllThemes() {
        return ALL_THEMES;
    }

    @NonNull
    public static ThemeSpec findById(@NonNull String themeId) {
        for (ThemeSpec spec : ALL_THEMES) {
            if (spec.id.equals(themeId)) {
                return spec;
            }
        }
        return ALL_THEMES.get(0);
    }
}
