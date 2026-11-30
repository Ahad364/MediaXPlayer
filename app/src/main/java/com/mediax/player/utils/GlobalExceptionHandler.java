package com.mediax.player.utils;
import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
public final class GlobalExceptionHandler implements Thread.UncaughtExceptionHandler {
    private static final String TAG = "MediaXCrashGuard";
    private final Thread.UncaughtExceptionHandler defaultHandler;
    private GlobalExceptionHandler(@NonNull Thread.UncaughtExceptionHandler dh) { this.defaultHandler = dh; }
    public static void install(@NonNull Context context) {
        Thread.UncaughtExceptionHandler curr = Thread.getDefaultUncaughtExceptionHandler();
        if (curr != null && !(curr instanceof GlobalExceptionHandler)) Thread.setDefaultUncaughtExceptionHandler(new GlobalExceptionHandler(curr));
    }
    @Override public void uncaughtException(@NonNull Thread t, @NonNull Throwable e) {
        Log.e(TAG, "Unhandled error on thread " + t.getName() + ": " + e.getClass().getSimpleName());
        defaultHandler.uncaughtException(t, e);
    }
}
