package com.mediax.player.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.mediax.player.database.entity.UserPreferenceEntity;

@Dao
public interface UserPreferenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void put(UserPreferenceEntity pref);

    @Query("SELECT * FROM user_preferences WHERE prefKey = :key LIMIT 1")
    UserPreferenceEntity get(String key);

    @Query("DELETE FROM user_preferences")
    void clearAll();
}
