package com.mediax.player.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.mediax.player.database.entity.CustomCoverEntity;

@Dao
public interface CustomCoverDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(CustomCoverEntity entity);

    @Query("SELECT * FROM custom_covers WHERE mediaUri = :uri LIMIT 1")
    CustomCoverEntity findByUri(String uri);

    @Query("DELETE FROM custom_covers WHERE mediaUri = :uri")
    void deleteByUri(String uri);
}
