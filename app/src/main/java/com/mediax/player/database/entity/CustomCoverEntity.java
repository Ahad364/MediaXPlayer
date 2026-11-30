package com.mediax.player.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "custom_covers")
public class CustomCoverEntity {
    @PrimaryKey
    @NonNull
    public String mediaUri = "";

    @NonNull
    public String coverFilePath = "";

    public long updatedAt;
}
