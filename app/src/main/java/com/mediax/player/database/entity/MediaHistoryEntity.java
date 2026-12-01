package com.mediax.player.database.entity;
import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName = "media_history", indices = {@Index(value = "mediaUri", unique = true), @Index(value = "lastPlayedAt")})
public class MediaHistoryEntity { @PrimaryKey(autoGenerate = true) public long id; @NonNull public String mediaUri = ""; @NonNull public String mediaType = "VIDEO"; @NonNull public String title = ""; public long durationMs, lastPositionMs, lastPlayedAt; public int playCount; }
