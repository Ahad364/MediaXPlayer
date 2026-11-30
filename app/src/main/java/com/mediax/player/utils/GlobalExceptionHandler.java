package com.mediax.player.utils;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

/**
 * Logs uncaught exceptions safely without exposing credentials or user media paths,
 * then delegates to the system default handler.
 */
public final class GlobalExceptionHandler implements Thread.UncaughtExceptionHandler {

    private static final String TAG = "MediaXCrashGuard";
    private final Thread.UncaughtExceptionHandler defaultHandler;

    private GlobalExceptionHandler(@NonNull Thread.UncaughtExceptionHandler defaultHandler) {
        this.defaultHandler = defaultHandler;
    }

    public static void install(@NonNull Context context) {
        Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
        if (current != null && !(current instanceof GlobalExceptionHandler)) {
            Thread.setDefaultUncaughtExceptionHandler(new GlobalExceptionHandler(current));
        }
    }

    @Override
    public void uncaughtException(@NonNull Thread thread, @NonNull Throwable throwable) {
        Log.e(TAG, "Unhandled error on thread " + thread.getName() + ": " + throwable.getClass().getSimpleName());
        defaultHandler.uncaughtException(thread, throwable);
    }
}
