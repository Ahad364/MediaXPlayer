package com.mediax.player.utils;
import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
public final class GlobalExceptionHandler implements Thread.UncaughtExceptionHandler {
    private static final String TAG = "MediaXCrashGuard";
    private final Thread.UncaughtExceptionHandler dh;
    private GlobalExceptionHandler(@NonNull Thread.UncaughtExceptionHandler dh) { this.dh = dh; }
    public static void install(@NonNull Context ctx) { Thread.UncaughtExceptionHandler c = Thread.getDefaultUncaughtExceptionHandler(); if (c != null && !(c instanceof GlobalExceptionHandler)) Thread.setDefaultUncaughtExceptionHandler(new GlobalExceptionHandler(c)); }
    @Override public void uncaughtException(@NonNull Thread t, @NonNull Throwable e) { Log.e(TAG, "Unhandled: " + e.getClass().getSimpleName()); dh.uncaughtException(t, e); }
}
