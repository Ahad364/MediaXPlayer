package com.mediax.player.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.mediax.player.data.AppExecutors;
import com.mediax.player.database.MediaXDatabase;
import com.mediax.player.database.entity.PlaybackStatEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Aggregates real playback duration and completed track counts into Room playback_stats.
 */
public class StatsRepository {

    public static final class AggregatedStats {
        public final long videoMs;
        public final long audioMs;
        public final int completedCount;

        public AggregatedStats(long videoMs, long audioMs, int completedCount) {
            this.videoMs = videoMs;
            this.audioMs = audioMs;
            this.completedCount = completedCount;
        }
    }

    private final AppExecutors executors;
    private final MediaXDatabase database;

    public StatsRepository(@NonNull AppExecutors executors, @NonNull MediaXDatabase database) {
        this.executors = executors;
        this.database = database;
    }

    @NonNull
    public static String todayDateKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    @NonNull
    public static AggregatedStats aggregate(@NonNull List<PlaybackStatEntity> rows, int maxDays) {
        long v = 0L;
        long a = 0L;
        int c = 0;
        int limit = Math.min(maxDays, rows.size());
        for (int i = 0; i < limit; i++) {
            PlaybackStatEntity row = rows.get(i);
            v += Math.max(0L, row.videoWatchMs);
            a += Math.max(0L, row.audioListenMs);
            c += Math.max(0, row.tracksCompleted);
        }
        return new AggregatedStats(v, a, c);
    }

    public void addVideoWatchTime(long deltaMs, boolean completed) {
        if (deltaMs <= 0L && !completed) return;
        executors.diskIO().execute(() -> {
            String key = todayDateKey();
            PlaybackStatEntity row = database.playbackStatDao().findByDateSync(key);
            if (row == null) {
                row = new PlaybackStatEntity();
                row.statDate = key;
            }
            row.videoWatchMs += Math.max(0L, deltaMs);
            if (completed) row.tracksCompleted += 1;
            database.playbackStatDao().upsert(row);
        });
    }

    public void addAudioListenTime(long deltaMs, boolean completed) {
        if (deltaMs <= 0L && !completed) return;
        executors.diskIO().execute(() -> {
            String key = todayDateKey();
            PlaybackStatEntity row = database.playbackStatDao().findByDateSync(key);
            if (row == null) {
                row = new PlaybackStatEntity();
                row.statDate = key;
            }
            row.audioListenMs += Math.max(0L, deltaMs);
            if (completed) row.tracksCompleted += 1;
            database.playbackStatDao().upsert(row);
        });
    }

    public LiveData<List<PlaybackStatEntity>> observeMonthlyStats() {
        return database.playbackStatDao().observeRecentDays(30);
    }

    public void resetAllStats() {
        executors.diskIO().execute(() -> database.playbackStatDao().clearAll());
    }
}
