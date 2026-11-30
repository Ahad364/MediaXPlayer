package com.mediax.player.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.mediax.player.MediaXApplication;
import com.mediax.player.data.Result;
import com.mediax.player.database.entity.MediaHistoryEntity;
import com.mediax.player.model.MediaSummary;
import com.mediax.player.repository.MediaFoundationRepository;
import com.mediax.player.repository.PreferencesRepository;

import java.util.List;

/**
 * Shared Activity/Fragment ViewModel for navigation state and real media library summary.
 */
public class MainViewModel extends AndroidViewModel {

    private final MediaFoundationRepository mediaRepository;
    private final PreferencesRepository preferencesRepository;
    private final MutableLiveData<Integer> refreshTrigger = new MutableLiveData<>(0);

    private final LiveData<Result<MediaSummary>> mediaSummary;

    public MainViewModel(@NonNull Application application) {
        super(application);
        MediaXApplication app = (MediaXApplication) application;
        this.mediaRepository = new MediaFoundationRepository(
                app,
                app.getAppExecutors(),
                app.getDatabase()
        );
        this.preferencesRepository = new PreferencesRepository(app.getPreferenceManager());
        this.mediaSummary = Transformations.switchMap(refreshTrigger, ignored -> mediaRepository.loadMediaSummary());
    }

    public LiveData<Result<MediaSummary>> getMediaSummary() {
        return mediaSummary;
    }

    public LiveData<List<MediaHistoryEntity>> observeRecentHistory() {
        return mediaRepository.observeRecentHistory(10);
    }

    public LiveData<Integer> observeFavoritesCount() {
        return mediaRepository.observeFavoritesCount();
    }

    public void refreshMediaSummary() {
        Integer current = refreshTrigger.getValue();
        refreshTrigger.setValue((current == null ? 0 : current) + 1);
    }

    @NonNull
    public String getSelectedThemeId() {
        return preferencesRepository.getSelectedThemeId();
    }

    public void selectTheme(@NonNull String themeId) {
        preferencesRepository.setSelectedThemeId(themeId);
    }

    public void resetCustomization() {
        preferencesRepository.resetCustomization();
    }
}
