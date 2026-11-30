package com.mediax.player.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.mediax.player.database.dao.*;
import com.mediax.player.database.entity.*;

@Database(
        entities = {
                MediaHistoryEntity.class,
                VideoBookmarkEntity.class,
                PlaylistEntity.class,
                PlaylistItemEntity.class,
                FavoriteEntity.class,
                CustomCoverEntity.class,
                PlaybackStatEntity.class,
                TransferHistoryEntity.class,
                HiddenFolderEntity.class,
                UserPreferenceEntity.class
        },
        version = 1,
        exportSchema = true
)
public abstract class MediaXDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "mediax_player.db";
    private static volatile MediaXDatabase instance;

    public abstract MediaHistoryDao mediaHistoryDao();
    public abstract VideoBookmarkDao videoBookmarkDao();
    public abstract PlaylistDao playlistDao();
    public abstract FavoriteDao favoriteDao();
    public abstract CustomCoverDao customCoverDao();
    public abstract PlaybackStatDao playbackStatDao();
    public abstract TransferHistoryDao transferHistoryDao();
    public abstract HiddenFolderDao hiddenFolderDao();
    public abstract UserPreferenceDao userPreferenceDao();

    public static MediaXDatabase getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (MediaXDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(), MediaXDatabase.class, DATABASE_NAME).build();
                }
            }
        }
        return instance;
    }
}
