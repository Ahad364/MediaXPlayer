package com.mediax.player.database.entity;
import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName = "playlists")
public class PlaylistEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    @NonNull public String name = "";
    @NonNull public String mediaType = "AUDIO";
    public long createdAt;
    public long updatedAt;
}
