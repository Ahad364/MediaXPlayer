package com.mediax.player.service;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.session.LibraryResult;
import androidx.media3.session.MediaLibraryService;
import androidx.media3.session.MediaSession;
import androidx.media3.session.SessionCommand;
import androidx.media3.session.SessionCommands;
import androidx.media3.session.SessionResult;

import com.google.common.collect.ImmutableList;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.mediax.player.MediaXApplication;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.database.entity.FavoriteEntity;
import com.mediax.player.media.MediaLibraryScanner;
import com.mediax.player.model.AudioItem;
import com.mediax.player.music.AudioEffectsManager;
import com.mediax.player.repository.MediaFoundationRepository;
import com.mediax.player.repository.StatsRepository;
import com.mediax.player.ui.player.MusicPlayerActivity;
import com.mediax.player.utils.PermissionManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Foreground MediaLibraryService handling background audio playback, gapless queues,
 * crossfade volume ramping, sleep timer, notification/lock-screen controls,
 * hardware Equalizer/BassBoost, and playback statistics.
 */
@OptIn(markerClass = UnstableApi.class)
public class MediaXPlaybackService extends MediaLibraryService {

    public static final String CMD_SET_SLEEP_TIMER = "com.mediax.player.CMD_SET_SLEEP_TIMER";
    public static final String CMD_GET_STATE = "com.mediax.player.CMD_GET_STATE";
    public static final String CMD_REFRESH_EFFECTS = "com.mediax.player.CMD_REFRESH_EFFECTS";

    public static final String ARG_SLEEP_MODE = "sleep_mode"; // 0=off, >0=minutes, -1=end of track
    public static final String RES_AUDIO_SESSION_ID = "audio_session_id";
    public static final String RES_SLEEP_REMAINING_MS = "sleep_remaining_ms";
    public static final String RES_SLEEP_END_OF_TRACK = "sleep_end_of_track";

    private static final String ROOT_ID = "mediax_root";
    private static final String NODE_ALL_SONGS = "node_all_songs";
    private static final String NODE_FAVORITES = "node_favorites";

    private MediaLibrarySession mediaLibrarySession;
    private ExoPlayer exoPlayer;
    private AudioEffectsManager audioEffectsManager;
    private PreferenceManager prefs;
    private MediaFoundationRepository repository;
    private StatsRepository statsRepository;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long sleepEndTimeMs = 0L;
    private boolean sleepEndOfTrack = false;
    private long lastTickTimeMs = 0L;
    private long pendingStatListenMs = 0L;

    private final Runnable serviceTicker = new Runnable() {
        @Override
        public void run() {
            if (exoPlayer != null) {
                long now = System.currentTimeMillis();
                if (exoPlayer.isPlaying() && lastTickTimeMs > 0L) {
                    long delta = Math.min(2000L, now - lastTickTimeMs);
                    pendingStatListenMs += delta;
                    if (pendingStatListenMs >= 5000L) {
                        statsRepository.addAudioListenTime(pendingStatListenMs, false);
                        pendingStatListenMs = 0L;
                    }
                    applyCrossfadeAndSleepFade(now);
                }
                lastTickTimeMs = now;
                checkSleepTimer(now);
            }
            handler.postDelayed(this, 500L);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        MediaXApplication app = (MediaXApplication) getApplication();
        prefs = app.getPreferenceManager();
        repository = new MediaFoundationRepository(app, app.getAppExecutors(), app.getDatabase());
        statsRepository = new StatsRepository(app.getAppExecutors(), app.getDatabase());
        audioEffectsManager = new AudioEffectsManager(prefs);

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .setUsage(C.USAGE_MEDIA)
                .build();

        exoPlayer = new ExoPlayer.Builder(this)
                .setAudioAttributes(audioAttributes, true)
                .setHandleAudioBecomingNoisy(true)
                .setWakeMode(C.WAKE_MODE_LOCAL)
                .build();
        exoPlayer.setPauseAtEndOfMediaItems(false); // Gapless playback enabled by default

        exoPlayer.addListener(new Player.Listener() {
            @Override
            public void onAudioSessionIdChanged(int audioSessionId) {
                audioEffectsManager.attachToSession(audioSessionId);
            }

            @Override
            public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                    statsRepository.addAudioListenTime(0L, true);
                    if (sleepEndOfTrack) {
                        sleepEndOfTrack = false;
                        exoPlayer.pause();
                        exoPlayer.setVolume(1.0f);
                    }
                }
                if (mediaItem != null && mediaItem.localConfiguration != null) {
                    String uri = mediaItem.localConfiguration.uri.toString();
                    String title = mediaItem.mediaMetadata.title != null
                            ? mediaItem.mediaMetadata.title.toString() : "Track";
                    repository.recordPlaybackHistory(uri, "AUDIO", title, Math.max(0L, exoPlayer.getDuration()), 0L);
                }
            }

            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_ENDED) {
                    statsRepository.addAudioListenTime(pendingStatListenMs, true);
                    pendingStatListenMs = 0L;
                    if (sleepEndOfTrack) sleepEndOfTrack = false;
                }
            }
        });

        audioEffectsManager.attachToSession(exoPlayer.getAudioSessionId());

        Intent openIntent = new Intent(this, MusicPlayerActivity.class);
        PendingIntent sessionActivity = PendingIntent.getActivity(
                this, 100, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        mediaLibrarySession = new MediaLibrarySession.Builder(this, exoPlayer, new LibraryCallback())
                .setSessionActivity(sessionActivity)
                .build();

        lastTickTimeMs = System.currentTimeMillis();
        handler.post(serviceTicker);
    }

    private void applyCrossfadeAndSleepFade(long nowMs) {
        float targetVolume = 1.0f;
        int crossfadeSec = prefs.getCrossfadeSeconds();
        if (crossfadeSec > 0 && exoPlayer.hasNextMediaItem()) {
            long dur = exoPlayer.getDuration();
            long pos = exoPlayer.getCurrentPosition();
            long fadeWindowMs = crossfadeSec * 500L;
            if (dur > fadeWindowMs * 2L && pos >= 0L) {
                if (pos < fadeWindowMs) {
                    targetVolume = Math.min(targetVolume, Math.max(0.15f, pos / (float) fadeWindowMs));
                } else if (dur - pos < fadeWindowMs) {
                    targetVolume = Math.min(targetVolume, Math.max(0.15f, (dur - pos) / (float) fadeWindowMs));
                }
            }
        }
        if (sleepEndTimeMs > 0L) {
            long remaining = sleepEndTimeMs - nowMs;
            if (remaining > 0L && remaining <= 5000L) {
                targetVolume = Math.min(targetVolume, Math.max(0.1f, remaining / 5000f));
            }
        }
        exoPlayer.setVolume(targetVolume);
    }

    private void checkSleepTimer(long nowMs) {
        if (sleepEndTimeMs > 0L && nowMs >= sleepEndTimeMs) {
            sleepEndTimeMs = 0L;
            exoPlayer.pause();
            exoPlayer.setVolume(1.0f);
        }
    }

    @Nullable
    @Override
    public MediaLibrarySession onGetSession(@NonNull MediaSession.ControllerInfo controllerInfo) {
        return mediaLibrarySession;
    }

    @Override
    public void onTaskRemoved(@Nullable Intent rootIntent) {
        if (exoPlayer == null || !exoPlayer.getPlayWhenReady() || exoPlayer.getMediaItemCount() == 0) {
            stopSelf();
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (pendingStatListenMs > 0L && statsRepository != null) {
            statsRepository.addAudioListenTime(pendingStatListenMs, false);
            pendingStatListenMs = 0L;
        }
        if (audioEffectsManager != null) {
            audioEffectsManager.release();
        }
        if (mediaLibrarySession != null) {
            mediaLibrarySession.release();
            mediaLibrarySession = null;
        }
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
        super.onDestroy();
    }

    private final class LibraryCallback implements MediaLibrarySession.Callback {

        @NonNull
        @Override
        public MediaSession.ConnectionResult onConnect(@NonNull MediaSession session,
                                                       @NonNull MediaSession.ControllerInfo controller) {
            SessionCommands sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
                    .buildUpon()
                    .add(new SessionCommand(CMD_SET_SLEEP_TIMER, Bundle.EMPTY))
                    .add(new SessionCommand(CMD_GET_STATE, Bundle.EMPTY))
                    .add(new SessionCommand(CMD_REFRESH_EFFECTS, Bundle.EMPTY))
                    .build();
            return new MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(sessionCommands)
                    .build();
        }

        @NonNull
        @Override
        public ListenableFuture<SessionResult> onCustomCommand(@NonNull MediaSession session,
                                                               @NonNull MediaSession.ControllerInfo controller,
                                                               @NonNull SessionCommand customCommand,
                                                               @NonNull Bundle args) {
            if (CMD_SET_SLEEP_TIMER.equals(customCommand.customAction)) {
                int mode = args.getInt(ARG_SLEEP_MODE, 0);
                if (mode == 0) {
                    sleepEndTimeMs = 0L;
                    sleepEndOfTrack = false;
                    if (exoPlayer != null) exoPlayer.setVolume(1.0f);
                } else if (mode < 0) {
                    sleepEndTimeMs = 0L;
                    sleepEndOfTrack = true;
                } else {
                    sleepEndOfTrack = false;
                    sleepEndTimeMs = System.currentTimeMillis() + (mode * 60_000L);
                }
                return Futures.immediateFuture(new SessionResult(SessionResult.RESULT_SUCCESS, buildStateBundle()));
            } else if (CMD_REFRESH_EFFECTS.equals(customCommand.customAction)) {
                if (audioEffectsManager != null) audioEffectsManager.applySavedEffects();
                return Futures.immediateFuture(new SessionResult(SessionResult.RESULT_SUCCESS, buildStateBundle()));
            } else if (CMD_GET_STATE.equals(customCommand.customAction)) {
                return Futures.immediateFuture(new SessionResult(SessionResult.RESULT_SUCCESS, buildStateBundle()));
            }
            return MediaLibrarySession.Callback.super.onCustomCommand(session, controller, customCommand, args);
        }

        @NonNull
        @Override
        public ListenableFuture<LibraryResult<MediaItem>> onGetLibraryRoot(@NonNull MediaLibrarySession session,
                                                                           @NonNull MediaSession.ControllerInfo browser,
                                                                           @Nullable LibraryParams params) {
            MediaItem root = new MediaItem.Builder()
                    .setMediaId(ROOT_ID)
                    .setMediaMetadata(new MediaMetadata.Builder()
                            .setTitle("MediaX Music")
                            .setIsBrowsable(true)
                            .setIsPlayable(false)
                            .build())
                    .build();
            return Futures.immediateFuture(LibraryResult.ofItem(root, params));
        }

        @NonNull
        @Override
        public ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> onGetChildren(@NonNull MediaLibrarySession session,
                                                                                         @NonNull MediaSession.ControllerInfo browser,
                                                                                         @NonNull String parentId,
                                                                                         int page,
                                                                                         int pageSize,
                                                                                         @Nullable LibraryParams params) {
            if (ROOT_ID.equals(parentId)) {
                ImmutableList<MediaItem> folders = ImmutableList.of(
                        browsableNode(NODE_ALL_SONGS, "All Songs"),
                        browsableNode(NODE_FAVORITES, "Favorites")
                );
                return Futures.immediateFuture(LibraryResult.ofItemList(folders, params));
            }
            if (NODE_ALL_SONGS.equals(parentId) && PermissionManager.hasAudioPermission(MediaXPlaybackService.this)) {
                List<String> hidden = ((MediaXApplication) getApplication()).getDatabase().hiddenFolderDao().getHiddenBucketIdsSync();
                List<AudioItem> tracks = MediaLibraryScanner.scanAudio(MediaXPlaybackService.this, hidden);
                List<MediaItem> items = new ArrayList<>();
                for (AudioItem a : tracks) {
                    items.add(new MediaItem.Builder()
                            .setMediaId(a.contentUri)
                            .setUri(a.contentUri)
                            .setMediaMetadata(new MediaMetadata.Builder()
                                    .setTitle(a.title)
                                    .setArtist(a.artist)
                                    .setAlbumTitle(a.album)
                                    .setIsBrowsable(false)
                                    .setIsPlayable(true)
                                    .build())
                            .build());
                }
                return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.copyOf(items), params));
            }
            if (NODE_FAVORITES.equals(parentId)) {
                List<FavoriteEntity> favs = ((MediaXApplication) getApplication()).getDatabase().favoriteDao().listFavoriteAudioSync();
                List<MediaItem> items = new ArrayList<>();
                for (FavoriteEntity f : favs) {
                    items.add(new MediaItem.Builder()
                            .setMediaId(f.mediaUri)
                            .setUri(f.mediaUri)
                            .setMediaMetadata(new MediaMetadata.Builder()
                                    .setTitle(f.title)
                                    .setIsBrowsable(false)
                                    .setIsPlayable(true)
                                    .build())
                            .build());
                }
                return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.copyOf(items), params));
            }
            return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.of(), params));
        }
    }

    @NonNull
    private Bundle buildStateBundle() {
        Bundle b = new Bundle();
        b.putInt(RES_AUDIO_SESSION_ID, exoPlayer != null ? exoPlayer.getAudioSessionId() : 0);
        long rem = sleepEndTimeMs > 0L ? Math.max(0L, sleepEndTimeMs - System.currentTimeMillis()) : 0L;
        b.putLong(RES_SLEEP_REMAINING_MS, rem);
        b.putBoolean(RES_SLEEP_END_OF_TRACK, sleepEndOfTrack);
        return b;
    }

    @NonNull
    private static MediaItem browsableNode(@NonNull String id, @NonNull String title) {
        return new MediaItem.Builder()
                .setMediaId(id)
                .setMediaMetadata(new MediaMetadata.Builder()
                        .setTitle(title)
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .build())
                .build();
    }
}
