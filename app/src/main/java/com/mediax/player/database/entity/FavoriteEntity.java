package com.mediax.player.database.entity;
import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName = "favorites")
public class FavoriteEntity {
    @PrimaryKey @NonNull public String mediaUri = "";
    @NonNull public String mediaType = "VIDEO";
    @NonNull public String title = "";
    public long addedAt;
}
