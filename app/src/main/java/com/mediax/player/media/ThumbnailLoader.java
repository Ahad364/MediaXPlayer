package com.mediax.player.media;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.LruCache;
import android.util.Size;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import com.mediax.player.data.AppExecutors;
import com.mediax.player.database.MediaXDatabase;
import com.mediax.player.database.entity.CustomCoverEntity;

import java.io.File;

/**
 * Memory-bounded LruCache thumbnail loader honoring Room Custom Video Covers first.
 */
public final class ThumbnailLoader {

    private static volatile ThumbnailLoader instance;
    private final LruCache<String, Bitmap> cache;
    private final AppExecutors executors;

    private ThumbnailLoader(@NonNull AppExecutors executors) {
        this.executors = executors;
        int maxMemoryKb = (int) (Runtime.getRuntime().maxMemory() / 1024L);
        int cacheSizeKb = Math.max(2048, maxMemoryKb / 10);
        this.cache = new LruCache<String, Bitmap>(cacheSizeKb) {
            @Override
            protected int sizeOf(@NonNull String key, @NonNull Bitmap bitmap) {
                return bitmap.getByteCount() / 1024;
            }
        };
    }

    public static ThumbnailLoader getInstance(@NonNull AppExecutors executors) {
        if (instance == null) {
            synchronized (ThumbnailLoader.class) {
                if (instance == null) instance = new ThumbnailLoader(executors);
            }
        }
        return instance;
    }

    public void evictVideo(@NonNull String uriString) {
        cache.remove("vid_" + uriString);
    }

    public void loadVideoThumbnail(@NonNull Context context,
                                   @NonNull ImageView target,
                                   long mediaId,
                                   @NonNull String uriString,
                                   @DrawableRes int fallbackRes) {
        String key = "vid_" + uriString;
        target.setTag(key);
        Bitmap cached = cache.get(key);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        target.setImageResource(fallbackRes);

        Context appCtx = context.getApplicationContext();
        executors.mediaScanIO().execute(() -> {
            Bitmap loaded = null;
            try {
                CustomCoverEntity custom = MediaXDatabase.getInstance(appCtx).customCoverDao().findByUri(uriString);
                if (custom != null && !custom.coverFilePath.isEmpty()) {
                    File file = new File(custom.coverFilePath);
                    if (file.exists()) {
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inSampleSize = 2;
                        loaded = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
                    }
                }
                if (loaded == null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        loaded = appCtx.getContentResolver().loadThumbnail(Uri.parse(uriString), new Size(320, 180), null);
                    } else {
                        loaded = MediaStore.Video.Thumbnails.getThumbnail(
                                appCtx.getContentResolver(), mediaId, MediaStore.Video.Thumbnails.MINI_KIND, null);
                    }
                }
            } catch (Exception ignored) {
            }
            if (loaded != null) {
                cache.put(key, loaded);
                Bitmap finalBmp = loaded;
                executors.mainThread().execute(() -> {
                    if (key.equals(target.getTag())) {
                        target.setImageBitmap(finalBmp);
                    }
                });
            }
        });
    }
}
