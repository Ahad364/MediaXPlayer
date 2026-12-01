package com.mediax.player.video;
import android.content.*;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import androidx.annotation.*;
import com.mediax.player.data.AppExecutors;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
public final class ScreenshotHelper {
    public interface Callback { void onSuccess(@NonNull String loc); void onFailure(@NonNull String reason); }
    private ScreenshotHelper() {}
    public static void captureFromSurface(@NonNull Context ctx, @Nullable View v, boolean drm, @NonNull AppExecutors ex, @NonNull Callback cb) {
        if (drm) { cb.onFailure("Screenshot blocked by DRM content protection."); return; }
        if (!(v instanceof SurfaceView)) { cb.onFailure("Active surface does not support PixelCopy."); return; }
        SurfaceView sv = (SurfaceView) v; int w = sv.getWidth(), h = sv.getHeight();
        if (w <= 0 || h <= 0 || !sv.getHolder().getSurface().isValid()) { cb.onFailure("Video surface not ready."); return; }
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        HandlerThread ht = new HandlerThread("MediaXPixelCopy"); ht.start();
        PixelCopy.request(sv, bmp, res -> {
            ht.quitSafely();
            if (res != PixelCopy.SUCCESS) { bmp.recycle(); ex.mainThread().execute(() -> cb.onFailure("PixelCopy failed.")); return; }
            ex.diskIO().execute(() -> {
                try { String loc = save(ctx.getApplicationContext(), bmp); ex.mainThread().execute(() -> cb.onSuccess(loc)); }
                catch (Exception e) { ex.mainThread().execute(() -> cb.onFailure("Could not save screenshot.")); }
                finally { bmp.recycle(); }
            });
        }, new Handler(ht.getLooper()));
    }
    @NonNull private static String save(@NonNull Context ctx, @NonNull Bitmap bmp) throws Exception {
        String fn = "MediaX_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".png";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues cv = new ContentValues(); cv.put(MediaStore.Images.Media.DISPLAY_NAME, fn); cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MediaX"); cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = ctx.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new IllegalStateException("Null URI");
            try (OutputStream os = ctx.getContentResolver().openOutputStream(uri)) { bmp.compress(Bitmap.CompressFormat.PNG, 100, os); }
            cv.clear(); cv.put(MediaStore.Images.Media.IS_PENDING, 0); ctx.getContentResolver().update(uri, cv, null, null);
            return "Pictures/MediaX/" + fn;
        }
        File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "MediaX"); if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, fn); try (FileOutputStream fos = new FileOutputStream(out)) { bmp.compress(Bitmap.CompressFormat.PNG, 100, fos); }
        return out.getName();
    }
}
