package com.mediax.player.video;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.provider.MediaStore;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mediax.player.data.AppExecutors;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Captures non-DRM video frames via PixelCopy and saves PNGs using Scoped Storage.
 */
public final class ScreenshotHelper {

    public interface Callback {
        void onSuccess(@NonNull String savedLocation);
        void onFailure(@NonNull String reason);
    }

    private ScreenshotHelper() {
    }

    public static void captureFromSurface(@NonNull Context context,
                                          @Nullable View videoSurfaceView,
                                          boolean isDrmProtected,
                                          @NonNull AppExecutors executors,
                                          @NonNull Callback callback) {
        if (isDrmProtected) {
            callback.onFailure("Screenshot blocked by DRM content protection.");
            return;
        }
        if (!(videoSurfaceView instanceof SurfaceView)) {
            callback.onFailure("Active surface does not support PixelCopy capture.");
            return;
        }
        SurfaceView surfaceView = (SurfaceView) videoSurfaceView;
        int w = surfaceView.getWidth();
        int h = surfaceView.getHeight();
        if (w <= 0 || h <= 0 || !surfaceView.getHolder().getSurface().isValid()) {
            callback.onFailure("Video surface is not ready yet.");
            return;
        }

        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        HandlerThread copyThread = new HandlerThread("MediaXPixelCopy");
        copyThread.start();
        Handler copyHandler = new Handler(copyThread.getLooper());

        PixelCopy.request(surfaceView, bitmap, copyResult -> {
            copyThread.quitSafely();
            if (copyResult != PixelCopy.SUCCESS) {
                bitmap.recycle();
                executors.mainThread().execute(() -> callback.onFailure("PixelCopy failed (code " + copyResult + ")."));
                return;
            }
            executors.diskIO().execute(() -> {
                try {
                    String location = saveBitmapScoped(context.getApplicationContext(), bitmap);
                    executors.mainThread().execute(() -> callback.onSuccess(location));
                } catch (Exception e) {
                    executors.mainThread().execute(() -> callback.onFailure("Could not save screenshot."));
                } finally {
                    bitmap.recycle();
                }
            });
        }, copyHandler);
    }

    @NonNull
    private static String saveBitmapScoped(@NonNull Context context, @NonNull Bitmap bitmap) throws Exception {
        String filename = "MediaX_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".png";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MediaX");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);

            Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IllegalStateException("MediaStore insert returned null");
            try (OutputStream os = resolver.openOutputStream(uri)) {
                if (os == null) throw new IllegalStateException("Cannot open output stream");
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, os);
            }
            values.clear();
            values.put(MediaStore.Images.Media.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
            return "Pictures/MediaX/" + filename;
        } else {
            File dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if (dir == null) dir = context.getFilesDir();
            File mediaxDir = new File(dir, "MediaX");
            if (!mediaxDir.exists()) mediaxDir.mkdirs();
            File outFile = new File(mediaxDir, filename);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }
            return outFile.getName();
        }
    }
}
