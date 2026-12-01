package com.mediax.player.utils;
import android.content.Context;
import androidx.annotation.*;
import com.mediax.player.R;
import java.io.IOException;
public final class ErrorHandler {
    private ErrorHandler() {}
    @NonNull public static String resolveMessage(@NonNull Context ctx, @Nullable Throwable t) {
        if (t == null) return ctx.getString(R.string.error_generic);
        if (t instanceof SecurityException) return ctx.getString(R.string.error_permission_denied);
        if (t instanceof IOException) return ctx.getString(R.string.error_io_failure);
        if (t instanceof OutOfMemoryError) return ctx.getString(R.string.error_out_of_memory);
        return ctx.getString(R.string.error_generic);
    }
}
