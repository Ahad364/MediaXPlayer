package com.mediax.player.utils;
import android.content.Context;
import androidx.annotation.NonNull;
public final class ResponsiveUtils {
    private ResponsiveUtils() {}
    public static int calculateVideoGridSpan(@NonNull Context context) {
        int widthDp = context.getResources().getConfiguration().screenWidthDp;
        if (widthDp >= 840) return 4;
        if (widthDp >= 600) return 3;
        return 2;
    }
    public static int calculateThemeGridSpan(@NonNull Context context) {
        return context.getResources().getConfiguration().screenWidthDp >= 600 ? 3 : 2;
    }
}
