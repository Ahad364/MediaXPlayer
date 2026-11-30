package com.mediax.player.utils;

import android.content.Context;
import android.content.res.Configuration;

import androidx.annotation.NonNull;

public final class ResponsiveUtils {

    private ResponsiveUtils() {
    }

    public static int calculateVideoGridSpan(@NonNull Context context) {
        Configuration config = context.getResources().getConfiguration();
        int widthDp = config.screenWidthDp;
        if (widthDp >= 840) return 4;
        if (widthDp >= 600) return 3;
        return 2;
    }

    public static int calculateThemeGridSpan(@NonNull Context context) {
        int widthDp = context.getResources().getConfiguration().screenWidthDp;
        return widthDp >= 600 ? 3 : 2;
    }
}
