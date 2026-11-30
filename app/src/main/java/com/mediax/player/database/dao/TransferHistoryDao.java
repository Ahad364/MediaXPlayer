package com.mediax.player.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.mediax.player.database.entity.TransferHistoryEntity;

import java.util.List;

@Dao
public interface TransferHistoryDao {
    @Insert
    long insert(TransferHistoryEntity entry);

    @Query("SELECT * FROM transfer_history ORDER BY timestamp DESC")
    LiveData<List<TransferHistoryEntity>> observeAll();

    @Query("DELETE FROM transfer_history")
    void clearAll();
}
