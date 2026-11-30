package com.mediax.player.database.dao;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.mediax.player.database.entity.VideoBookmarkEntity;
import java.util.List;
@Dao
public interface VideoBookmarkDao {
    @Insert long insert(VideoBookmarkEntity bookmark);
    @Query("SELECT * FROM video_bookmarks WHERE mediaUri = :uri ORDER BY positionMs ASC") LiveData<List<VideoBookmarkEntity>> observeForVideo(String uri);
    @Query("SELECT * FROM video_bookmarks WHERE mediaUri = :uri ORDER BY positionMs ASC") List<VideoBookmarkEntity> listForVideoSync(String uri);
    @Query("DELETE FROM video_bookmarks WHERE id = :id") void deleteById(long id);
}
