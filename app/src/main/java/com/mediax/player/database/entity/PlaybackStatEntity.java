package com.mediax.player.database.entity;
import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName = "playback_stats")
public class PlaybackStatEntity { @PrimaryKey @NonNull public String statDate = ""; public long videoWatchMs, audioListenMs; public int tracksCompleted; }
