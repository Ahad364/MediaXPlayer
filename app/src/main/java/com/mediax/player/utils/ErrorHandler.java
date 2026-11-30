package com.mediax.player.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mediax.player.R;

import java.io.IOException;

/**
 * Translates platform exceptions into safe, user-readable messages without leaking internal paths.
 */
public final class ErrorHandler {

    private ErrorHandler() {
    }

    @NonNull
    public static String resolveMessage(@NonNull Context context, @Nullable Throwable throwable) {
        if (throwable == null) {
            return context.getString(R.string.error_generic);
        }
        if (throwable instanceof SecurityException) {
            return context.getString(R.string.error_permission_denied);
        }
        if (throwable instanceof IOException) {
            return context.getString(R.string.error_io_failure);
        }
        if (throwable instanceof OutOfMemoryError) {
            return context.getString(R.string.error_out_of_memory);
        }
        return context.getString(R.string.error_generic);
    }
}
