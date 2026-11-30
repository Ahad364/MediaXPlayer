package com.mediax.player.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "playlist_items",
        foreignKeys = @ForeignKey(
                entity = PlaylistEntity.class,
                parentColumns = "id",
                childColumns = "playlistId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index(value = "playlistId")}
)
public class PlaylistItemEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long playlistId;

    @NonNull
    public String mediaUri = "";

    @NonNull
    public String title = "";

    public int sortOrder;
    public long addedAt;
}
