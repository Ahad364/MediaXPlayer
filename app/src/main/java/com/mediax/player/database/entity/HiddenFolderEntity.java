package com.mediax.player.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "hidden_folders")
public class HiddenFolderEntity {
    @PrimaryKey
    @NonNull
    public String bucketId = "";

    @NonNull
    public String folderPath = "";

    @NonNull
    public String displayName = "";

    public long hiddenAt;
}
