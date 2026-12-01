package com.mediax.player.media;
import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.*;
import android.widget.ImageView;
import androidx.annotation.*;
import com.mediax.player.data.AppExecutors;
import com.mediax.player.database.MediaXDatabase;
import com.mediax.player.database.entity.CustomCoverEntity;
import java.io.File;
public final class ThumbnailLoader {
    private static volatile ThumbnailLoader instance;
    private final LruCache<String, Bitmap> cache;
    private final AppExecutors executors;
    private ThumbnailLoader(@NonNull AppExecutors e) {
        this.executors = e; int kb = Math.max(2048, (int) (Runtime.getRuntime().maxMemory() / 1024L) / 10);
        this.cache = new LruCache<String, Bitmap>(kb) { @Override protected int sizeOf(@NonNull String k, @NonNull Bitmap b) { return b.getByteCount() / 1024; } };
    }
    public static ThumbnailLoader getInstance(@NonNull AppExecutors e) { if (instance == null) synchronized (ThumbnailLoader.class) { if (instance == null) instance = new ThumbnailLoader(e); } return instance; }
    public void evictVideo(@NonNull String uri) { cache.remove("vid_" + uri); }
    public void loadVideoThumbnail(@NonNull Context ctx, @NonNull ImageView target, long id, @NonNull String uri, @DrawableRes int fb) {
        String key = "vid_" + uri; target.setTag(key); Bitmap cached = cache.get(key);
        if (cached != null && !cached.isRecycled()) { target.setImageBitmap(cached); return; }
        target.setImageResource(fb); Context appCtx = ctx.getApplicationContext();
        executors.mediaScanIO().execute(() -> {
            Bitmap loaded = null;
            try {
                CustomCoverEntity custom = MediaXDatabase.getInstance(appCtx).customCoverDao().findByUri(uri);
                if (custom != null && !custom.coverFilePath.isEmpty()) {
                    File f = new File(custom.coverFilePath);
                    if (f.exists()) { BitmapFactory.Options o = new BitmapFactory.Options(); o.inSampleSize = 2; loaded = BitmapFactory.decodeFile(f.getAbsolutePath(), o); }
                }
                if (loaded == null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) loaded = appCtx.getContentResolver().loadThumbnail(Uri.parse(uri), new Size(320, 180), null);
                    else loaded = MediaStore.Video.Thumbnails.getThumbnail(appCtx.getContentResolver(), id, MediaStore.Video.Thumbnails.MINI_KIND, null);
                }
            } catch (Exception ignored) {}
            if (loaded != null) { cache.put(key, loaded); Bitmap b = loaded; executors.mainThread().execute(() -> { if (key.equals(target.getTag())) target.setImageBitmap(b); }); }
        });
    }
}
