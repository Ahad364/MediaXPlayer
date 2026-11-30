package com.mediax.player.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.mediax.player.database.entity.MediaHistoryEntity;

import java.util.List;

@Dao
public interface MediaHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(MediaHistoryEntity entity);

    @Query("SELECT * FROM media_history ORDER BY lastPlayedAt DESC LIMIT :limit")
    LiveData<List<MediaHistoryEntity>> observeRecent(int limit);

    @Query("SELECT * FROM media_history WHERE mediaUri = :uri LIMIT 1")
    MediaHistoryEntity findByUri(String uri);

    @Query("DELETE FROM media_history")
    void clearAll();
}
