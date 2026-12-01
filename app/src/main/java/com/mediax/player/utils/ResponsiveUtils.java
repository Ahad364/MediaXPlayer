package com.mediax.player.utils;
import android.content.Context;
import androidx.annotation.NonNull;
public final class ResponsiveUtils {
    private ResponsiveUtils() {}
    public static int calculateVideoGridSpan(@NonNull Context ctx) { int w = ctx.getResources().getConfiguration().screenWidthDp; return w >= 840 ? 4 : (w >= 600 ? 3 : 2); }
    public static int calculateThemeGridSpan(@NonNull Context ctx) { return ctx.getResources().getConfiguration().screenWidthDp >= 600 ? 3 : 2; }
}
