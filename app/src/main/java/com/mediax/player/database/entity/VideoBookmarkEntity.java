package com.mediax.player.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "video_bookmarks",
        indices = {@Index(value = "mediaUri")}
)
public class VideoBookmarkEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String mediaUri = "";

    public long positionMs;

    @NonNull
    public String label = "";

    public long createdAt;
}
