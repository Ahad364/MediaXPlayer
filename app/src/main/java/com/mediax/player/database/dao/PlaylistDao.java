package com.mediax.player.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.mediax.player.database.entity.PlaylistEntity;
import com.mediax.player.database.entity.PlaylistItemEntity;

import java.util.List;

@Dao
public interface PlaylistDao {
    @Insert
    long insertPlaylist(PlaylistEntity playlist);

    @Insert
    long insertItem(PlaylistItemEntity item);

    @Query("SELECT * FROM playlists ORDER BY updatedAt DESC")
    LiveData<List<PlaylistEntity>> observeAllPlaylists();

    @Query("SELECT * FROM playlist_items WHERE playlistId = :playlistId ORDER BY sortOrder ASC")
    LiveData<List<PlaylistItemEntity>> observeItems(long playlistId);

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    void deletePlaylist(long playlistId);
}
