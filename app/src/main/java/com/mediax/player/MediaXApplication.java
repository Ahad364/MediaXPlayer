package com.mediax.player;

import android.app.Application;

import com.mediax.player.data.AppExecutors;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.database.MediaXDatabase;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.utils.GlobalExceptionHandler;

/**
 * Application entry point initializing core singletons, theme defaults,
 * Room database, and global uncaught exception handling.
 */
public class MediaXApplication extends Application {

    private AppExecutors appExecutors;
    private PreferenceManager preferenceManager;
    private MediaXDatabase database;

    @Override
    public void onCreate() {
        super.onCreate();
        GlobalExceptionHandler.install(this);

        appExecutors = AppExecutors.getInstance();
        preferenceManager = new PreferenceManager(this);
        database = MediaXDatabase.getInstance(this);

        ThemeManager.applyAppNightMode(preferenceManager.getSelectedThemeId());
    }

    public AppExecutors getAppExecutors() {
        return appExecutors;
    }

    public PreferenceManager getPreferenceManager() {
        return preferenceManager;
    }

    public MediaXDatabase getDatabase() {
        return database;
    }
}
