package com.mediax.player.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.mediax.player.database.entity.HiddenFolderEntity;

import java.util.List;

@Dao
public interface HiddenFolderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void hideFolder(HiddenFolderEntity folder);

    @Query("DELETE FROM hidden_folders WHERE bucketId = :bucketId")
    void unhideFolder(String bucketId);

    @Query("SELECT * FROM hidden_folders ORDER BY displayName ASC")
    LiveData<List<HiddenFolderEntity>> observeHiddenFolders();

    @Query("SELECT bucketId FROM hidden_folders")
    List<String> getHiddenBucketIdsSync();
}
