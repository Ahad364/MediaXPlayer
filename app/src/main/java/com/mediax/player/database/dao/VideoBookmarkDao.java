package com.mediax.player.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.mediax.player.database.entity.VideoBookmarkEntity;

import java.util.List;

@Dao
public interface VideoBookmarkDao {
    @Insert
    long insert(VideoBookmarkEntity bookmark);

    @Query("SELECT * FROM video_bookmarks WHERE mediaUri = :uri ORDER BY positionMs ASC")
    LiveData<List<VideoBookmarkEntity>> observeForVideo(String uri);

    @Query("DELETE FROM video_bookmarks WHERE id = :id")
    void deleteById(long id);
}
