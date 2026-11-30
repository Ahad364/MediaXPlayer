package com.mediax.player.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.mediax.player.database.dao.CustomCoverDao;
import com.mediax.player.database.dao.FavoriteDao;
import com.mediax.player.database.dao.HiddenFolderDao;
import com.mediax.player.database.dao.MediaHistoryDao;
import com.mediax.player.database.dao.PlaybackStatDao;
import com.mediax.player.database.dao.PlaylistDao;
import com.mediax.player.database.dao.TransferHistoryDao;
import com.mediax.player.database.dao.UserPreferenceDao;
import com.mediax.player.database.dao.VideoBookmarkDao;
import com.mediax.player.database.entity.CustomCoverEntity;
import com.mediax.player.database.entity.FavoriteEntity;
import com.mediax.player.database.entity.HiddenFolderEntity;
import com.mediax.player.database.entity.MediaHistoryEntity;
import com.mediax.player.database.entity.PlaybackStatEntity;
import com.mediax.player.database.entity.PlaylistEntity;
import com.mediax.player.database.entity.PlaylistItemEntity;
import com.mediax.player.database.entity.TransferHistoryEntity;
import com.mediax.player.database.entity.UserPreferenceEntity;
import com.mediax.player.database.entity.VideoBookmarkEntity;

/**
 * Central Room database for MediaX Player metadata, history, playlists, and statistics.
 */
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
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MediaXDatabase.class,
                            DATABASE_NAME
                    ).build();
                }
            }
        }
        return instance;
    }
}
