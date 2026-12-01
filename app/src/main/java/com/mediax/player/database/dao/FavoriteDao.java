package com.mediax.player.database.dao;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.mediax.player.database.entity.FavoriteEntity;
import java.util.List;
@Dao
public interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) void addFavorite(FavoriteEntity favorite);
    @Query("DELETE FROM favorites WHERE mediaUri = :uri") void removeFavorite(String uri);
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC") LiveData<List<FavoriteEntity>> observeAll();
    @Query("SELECT mediaUri FROM favorites") List<String> getAllFavoriteUrisSync();
    @Query("SELECT * FROM favorites WHERE mediaType = 'AUDIO' ORDER BY addedAt DESC") List<FavoriteEntity> listFavoriteAudioSync();
    @Query("SELECT COUNT(*) FROM favorites") LiveData<Integer> observeCount();
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE mediaUri = :uri)") boolean isFavoriteSync(String uri);
}
