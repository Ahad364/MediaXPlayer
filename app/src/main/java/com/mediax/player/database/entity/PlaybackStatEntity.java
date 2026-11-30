package com.mediax.player.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "playback_stats")
public class PlaybackStatEntity {
    @PrimaryKey
    @NonNull
    public String statDate = "";

    public long videoWatchMs;
    public long audioListenMs;
    public int tracksCompleted;
}
