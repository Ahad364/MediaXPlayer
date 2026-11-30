package com.mediax.player.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transfer_history")
public class TransferHistoryEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String direction = "SEND";

    @NonNull
    public String fileName = "";

    public long fileSizeBytes;

    @NonNull
    public String peerName = "";

    @NonNull
    public String status = "COMPLETED";

    public long timestamp;
}
