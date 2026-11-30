package com.mediax.player.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.mediax.player.database.entity.PlaybackStatEntity;

import java.util.List;

@Dao
public interface PlaybackStatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(PlaybackStatEntity stat);

    @Query("SELECT * FROM playback_stats ORDER BY statDate DESC LIMIT :days")
    LiveData<List<PlaybackStatEntity>> observeRecentDays(int days);

    @Query("DELETE FROM playback_stats")
    void clearAll();
}
