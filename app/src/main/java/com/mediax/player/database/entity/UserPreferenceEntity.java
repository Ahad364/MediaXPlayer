package com.mediax.player.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_preferences")
public class UserPreferenceEntity {
    @PrimaryKey
    @NonNull
    public String prefKey = "";

    @NonNull
    public String prefValue = "";

    public long updatedAt;
}
