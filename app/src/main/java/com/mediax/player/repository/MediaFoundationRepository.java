package com.mediax.player.repository;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.mediax.player.data.AppExecutors;
import com.mediax.player.data.Result;
import com.mediax.player.database.MediaXDatabase;
import com.mediax.player.database.entity.MediaHistoryEntity;
import com.mediax.player.model.MediaSummary;
import com.mediax.player.utils.ErrorHandler;
import com.mediax.player.utils.PermissionManager;

import java.util.List;

/**
 * Repository mediating MediaStore queries and Room database metadata.
 * Never fabricates mock counts; returns real device totals when permission is granted.
 */
public class MediaFoundationRepository {

    private final Context appContext;
    private final AppExecutors executors;
    private final MediaXDatabase database;

    public MediaFoundationRepository(@NonNull Context context,
                                     @NonNull AppExecutors executors,
                                     @NonNull MediaXDatabase database) {
        this.appContext = context.getApplicationContext();
        this.executors = executors;
        this.database = database;
    }

    public LiveData<Result<MediaSummary>> loadMediaSummary() {
        MutableLiveData<Result<MediaSummary>> resultLiveData = new MutableLiveData<>();
        resultLiveData.setValue(Result.loading(null));

        executors.mediaScanIO().execute(() -> {
            boolean hasVideo = PermissionManager.hasVideoPermission(appContext);
            boolean hasAudio = PermissionManager.hasAudioPermission(appContext);

            if (!hasVideo && !hasAudio) {
                resultLiveData.postValue(Result.success(new MediaSummary(0, 0, false)));
                return;
            }

            try {
                int videos = hasVideo ? queryMediaCount(MediaStore.Video.Media.EXTERNAL_CONTENT_URI) : 0;
                int audios = hasAudio ? queryMediaCount(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI) : 0;
                resultLiveData.postValue(Result.success(new MediaSummary(videos, audios, true)));
            } catch (Exception e) {
                resultLiveData.postValue(Result.error(ErrorHandler.resolveMessage(appContext, e), null));
            }
        });

        return resultLiveData;
    }

    public LiveData<List<MediaHistoryEntity>> observeRecentHistory(int limit) {
        return database.mediaHistoryDao().observeRecent(limit);
    }

    public LiveData<Integer> observeFavoritesCount() {
        return database.favoriteDao().observeCount();
    }

    private int queryMediaCount(@NonNull Uri collectionUri) {
        ContentResolver resolver = appContext.getContentResolver();
        String[] projection = new String[]{MediaStore.MediaColumns._ID};
        try (Cursor cursor = resolver.query(collectionUri, projection, null, null, null)) {
            return cursor != null ? cursor.getCount() : 0;
        }
    }
}
