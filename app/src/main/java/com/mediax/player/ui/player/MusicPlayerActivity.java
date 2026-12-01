package com.mediax.player.ui.player;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionCommand;
import androidx.media3.session.SessionResult;
import androidx.media3.session.SessionToken;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.databinding.ActivityMusicPlayerBinding;
import com.mediax.player.music.LyricsManager;
import com.mediax.player.repository.MediaFoundationRepository;
import com.mediax.player.service.MediaXPlaybackService;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.ui.music.EqualizerActivity;
import com.mediax.player.utils.PermissionManager;
import com.mediax.player.utils.TimeFormatter;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Phase 4 Music Player UI connected via Media3 MediaController to MediaXPlaybackService.
 */
@OptIn(markerClass = UnstableApi.class)
public class MusicPlayerActivity extends AppCompatActivity {

    public static final String EXTRA_URI = "extra_audio_uri";
    public static final String EXTRA_TITLE = "extra_audio_title";
    public static final String EXTRA_ARTIST = "extra_audio_artist";
    public static final String EXTRA_ALBUM = "extra_audio_album";
    public static final String EXTRA_DURATION_MS = "extra_audio_duration";

    private static final String EXTRA_QUEUE_URIS = "extra_queue_uris";
    private static final String EXTRA_QUEUE_TITLES = "extra_queue_titles";
    private static final String EXTRA_QUEUE_ARTISTS = "extra_queue_artists";
    private static final String EXTRA_QUEUE_ALBUMS = "extra_queue_albums";
    private static final String EXTRA_START_INDEX = "extra_start_index";

    public static void launchSingle(@NonNull Context ctx, @NonNull String uri, @NonNull String title,
                                    @NonNull String artist, @NonNull String album) {
        Intent i = new Intent(ctx, MusicPlayerActivity.class);
        i.putExtra(EXTRA_URI, uri);
        i.putExtra(EXTRA_TITLE, title);
        i.putExtra(EXTRA_ARTIST, artist);
        i.putExtra(EXTRA_ALBUM, album);
        ctx.startActivity(i);
    }

    public static void launchQueue(@NonNull Context ctx,
                                   @NonNull ArrayList<String> uris,
                                   @NonNull ArrayList<String> titles,
                                   @NonNull ArrayList<String> artists,
                                   @NonNull ArrayList<String> albums,
                                   int startIndex) {
        Intent i = new Intent(ctx, MusicPlayerActivity.class);
        i.putStringArrayListExtra(EXTRA_QUEUE_URIS, uris);
        i.putStringArrayListExtra(EXTRA_QUEUE_TITLES, titles);
        i.putStringArrayListExtra(EXTRA_QUEUE_ARTISTS, artists);
        i.putStringArrayListExtra(EXTRA_QUEUE_ALBUMS, albums);
        i.putExtra(EXTRA_START_INDEX, startIndex);
        ctx.startActivity(i);
    }

    private ActivityMusicPlayerBinding binding;
    private MediaXApplication app;
    private PreferenceManager prefs;
    private MediaFoundationRepository repository;

    private ListenableFuture<MediaController> controllerFuture;
    private MediaController mediaController;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private String currentUri = "";
    private String currentTitle = "Now Playing";
    private int currentAudioSessionId = 0;
    private boolean visualizerShown = false;
    private boolean lyricsPanelOpen = false;
    private List<LyricsManager.LyricLine> loadedLyrics = Collections.emptyList();

    private final ActivityResultLauncher<String> recordAudioPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    prefs.setVisualizerEnabled(true);
                    enableVisualizerUi(true);
                } else {
                    Toast.makeText(this, R.string.msg_visualizer_permission_denied, Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<String[]> lrcPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) loadLrcFile(uri);
            });

    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            if (mediaController != null && binding != null) {
                long dur = Math.max(0L, mediaController.getDuration());
                long pos = Math.max(0L, mediaController.getCurrentPosition());
                binding.seekBar.setMax((int) Math.min(Integer.MAX_VALUE, dur));
                binding.seekBar.setProgress((int) Math.min(Integer.MAX_VALUE, pos));
                binding.tvCurrentTime.setText(TimeFormatter.formatDuration(pos));
                binding.tvTotalTime.setText(TimeFormatter.formatDuration(dur));
                updateLyricsLine(pos);
            }
            handler.postDelayed(this, 400L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        app = (MediaXApplication) getApplication();
        prefs = app.getPreferenceManager();
        ThemeManager.applyTheme(this, prefs);
        super.onCreate(savedInstanceState);

        binding = ActivityMusicPlayerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_now_playing);
        }

        repository = new MediaFoundationRepository(app, app.getAppExecutors(), app.getDatabase());
        setupControls();
        connectController();
    }

    private void setupControls() {
        binding.btnPlayPause.setOnClickListener(v -> {
            if (mediaController == null) return;
            if (mediaController.isPlaying()) mediaController.pause();
            else mediaController.play();
        });

        binding.btnNext.setOnClickListener(v -> {
            if (mediaController != null && mediaController.hasNextMediaItem()) {
                mediaController.seekToNextMediaItem();
            }
        });

        binding.btnPrevious.setOnClickListener(v -> {
            if (mediaController != null) {
                if (mediaController.getCurrentPosition() > 3000L) mediaController.seekTo(0L);
                else if (mediaController.hasPreviousMediaItem()) mediaController.seekToPreviousMediaItem();
            }
        });

        binding.btnShuffle.setOnClickListener(v -> {
            if (mediaController == null) return;
            boolean next = !mediaController.getShuffleModeEnabled();
            mediaController.setShuffleModeEnabled(next);
            updateModeButtons();
        });

        binding.btnRepeat.setOnClickListener(v -> {
            if (mediaController == null) return;
            int mode = mediaController.getRepeatMode();
            int next = mode == Player.REPEAT_MODE_OFF ? Player.REPEAT_MODE_ALL
                    : (mode == Player.REPEAT_MODE_ALL ? Player.REPEAT_MODE_ONE : Player.REPEAT_MODE_OFF);
            mediaController.setRepeatMode(next);
            updateModeButtons();
        });

        binding.btnFavorite.setOnClickListener(v -> {
            if (!currentUri.isEmpty()) {
                repository.toggleFavorite(currentUri, "AUDIO", currentTitle, this::updateFavIcon);
            }
        });

        binding.btnEqualizer.setOnClickListener(v -> startActivity(new Intent(this, EqualizerActivity.class)));
        binding.btnSleepTimer.setOnClickListener(v -> showSleepTimerDialog());
        binding.btnVisualizerToggle.setOnClickListener(v -> toggleVisualizer());
        binding.btnLyricsToggle.setOnClickListener(v -> toggleLyricsPanel());
        binding.btnLoadLrc.setOnClickListener(v -> lrcPickerLauncher.launch(new String[]{"*/*"}));

        binding.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) binding.tvCurrentTime.setText(TimeFormatter.formatDuration(progress));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                if (mediaController != null) mediaController.seekTo(seekBar.getProgress());
            }
        });
    }

    private void connectController() {
        SessionToken token = new SessionToken(this, new ComponentName(this, MediaXPlaybackService.class));
        controllerFuture = new MediaController.Builder(this, token).buildAsync();
        controllerFuture.addListener(() -> {
            try {
                mediaController = controllerFuture.get();
                onControllerConnected();
            } catch (Exception e) {
                Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
            }
        }, MoreExecutors.directExecutor());
    }

    private void onControllerConnected() {
        if (mediaController == null || binding == null) return;

        mediaController.addListener(new Player.Listener() {
            @Override public void onIsPlayingChanged(boolean isPlaying) {
                if (binding != null) binding.btnPlayPause.setIconResource(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play);
            }

            @Override public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                syncMetadataFromController();
            }

            @Override public void onMediaMetadataChanged(@NonNull MediaMetadata mediaMetadata) {
                syncMetadataFromController();
            }
        });

        dispatchIntentQueueIfPresent();
        syncMetadataFromController();
        updateModeButtons();
        fetchServiceState();
        handler.post(progressRunnable);
    }

    private void dispatchIntentQueueIfPresent() {
        ArrayList<String> uris = getIntent().getStringArrayListExtra(EXTRA_QUEUE_URIS);
        if (uris != null && !uris.isEmpty()) {
            ArrayList<String> titles = getIntent().getStringArrayListExtra(EXTRA_QUEUE_TITLES);
            ArrayList<String> artists = getIntent().getStringArrayListExtra(EXTRA_QUEUE_ARTISTS);
            ArrayList<String> albums = getIntent().getStringArrayListExtra(EXTRA_QUEUE_ALBUMS);
            int startIdx = getIntent().getIntExtra(EXTRA_START_INDEX, 0);

            List<MediaItem> items = new ArrayList<>(uris.size());
            for (int i = 0; i < uris.size(); i++) {
                String u = uris.get(i);
                String t = titles != null && i < titles.size() ? titles.get(i) : "Track";
                String ar = artists != null && i < artists.size() ? artists.get(i) : "Unknown Artist";
                String al = albums != null && i < albums.size() ? albums.get(i) : "Unknown Album";
                items.add(buildMediaItem(u, t, ar, al));
            }
            mediaController.setMediaItems(items, Math.max(0, Math.min(startIdx, items.size() - 1)), 0L);
            mediaController.prepare();
            mediaController.play();
            return;
        }

        String singleUri = getIntent().getStringExtra(EXTRA_URI);
        if (singleUri != null && !singleUri.isEmpty()) {
            String t = getIntent().getStringExtra(EXTRA_TITLE);
            String ar = getIntent().getStringExtra(EXTRA_ARTIST);
            String al = getIntent().getStringExtra(EXTRA_ALBUM);
            mediaController.setMediaItem(buildMediaItem(singleUri, t == null ? "Track" : t,
                    ar == null ? "Unknown Artist" : ar, al == null ? "Unknown Album" : al));
            mediaController.prepare();
            mediaController.play();
        }
    }

    @NonNull
    private MediaItem buildMediaItem(@NonNull String uri, @NonNull String title,
                                     @NonNull String artist, @NonNull String album) {
        return new MediaItem.Builder()
                .setMediaId(uri)
                .setUri(Uri.parse(uri))
                .setMediaMetadata(new MediaMetadata.Builder()
                        .setTitle(title)
                        .setArtist(artist)
                        .setAlbumTitle(album)
                        .setIsBrowsable(false)
                        .setIsPlayable(true)
                        .build())
                .build();
    }

    private void syncMetadataFromController() {
        if (mediaController == null || binding == null) return;
        MediaItem item = mediaController.getCurrentMediaItem();
        if (item == null) return;

        currentUri = item.localConfiguration != null ? item.localConfiguration.uri.toString() : item.mediaId;
        MediaMetadata meta = item.mediaMetadata;
        currentTitle = meta.title != null ? meta.title.toString() : "Unknown Track";
        String artist = meta.artist != null ? meta.artist.toString() : "Unknown Artist";
        String album = meta.albumTitle != null ? meta.albumTitle.toString() : "Unknown Album";

        binding.tvTrackTitle.setText(currentTitle);
        binding.tvTrackArtist.setText(artist + " • " + album);
        binding.btnPlayPause.setIconResource(mediaController.isPlaying() ? R.drawable.ic_pause : R.drawable.ic_play);

        if (!currentUri.isEmpty()) {
            repository.checkFavorite(currentUri, this::updateFavIcon);
        }
    }

    private void fetchServiceState() {
        if (mediaController == null) return;
        ListenableFuture<SessionResult> f = mediaController.sendCustomCommand(
                new SessionCommand(MediaXPlaybackService.CMD_GET_STATE, Bundle.EMPTY), Bundle.EMPTY);
        f.addListener(() -> {
            try {
                SessionResult res = f.get();
                currentAudioSessionId = res.extras.getInt(MediaXPlaybackService.RES_AUDIO_SESSION_ID, 0);
                runOnUiThread(() -> {
                    if (prefs.isVisualizerEnabled() && PermissionManager.hasRecordAudioPermission(this)) {
                        enableVisualizerUi(true);
                    }
                });
            } catch (Exception ignored) {
            }
        }, MoreExecutors.directExecutor());
    }

    private void toggleVisualizer() {
        if (visualizerShown) {
            prefs.setVisualizerEnabled(false);
            enableVisualizerUi(false);
            return;
        }
        if (PermissionManager.hasRecordAudioPermission(this)) {
            prefs.setVisualizerEnabled(true);
            enableVisualizerUi(true);
        } else {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.title_visualizer_permission)
                    .setMessage(R.string.msg_visualizer_permission_rationale)
                    .setPositiveButton(R.string.action_continue, (d, w) ->
                            recordAudioPermLauncher.launch(Manifest.permission.RECORD_AUDIO))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        }
    }

    private void enableVisualizerUi(boolean enable) {
        if (binding == null) return;
        visualizerShown = enable;
        if (enable) {
            binding.visualizerView.setVisibility(View.VISIBLE);
            binding.ivAlbumIcon.setVisibility(View.GONE);
            boolean attached = binding.visualizerView.attachToSession(currentAudioSessionId);
            if (!attached) {
                Toast.makeText(this, R.string.msg_visualizer_unavailable, Toast.LENGTH_SHORT).show();
            }
        } else {
            binding.visualizerView.release();
            binding.visualizerView.setVisibility(View.GONE);
            binding.ivAlbumIcon.setVisibility(View.VISIBLE);
        }
    }

    private void toggleLyricsPanel() {
        lyricsPanelOpen = !lyricsPanelOpen;
        binding.cardLyricsPanel.setVisibility(lyricsPanelOpen ? View.VISIBLE : View.GONE);
        if (lyricsPanelOpen && loadedLyrics.isEmpty()) {
            binding.tvLyricsBody.setText(R.string.msg_no_lyrics_loaded);
        }
    }

    private void loadLrcFile(@NonNull Uri uri) {
        app.getAppExecutors().diskIO().execute(() -> {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) return;
                BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line).append('\n');
                List<LyricsManager.LyricLine> parsed = LyricsManager.parseLrc(sb.toString());
                app.getAppExecutors().mainThread().execute(() -> {
                    loadedLyrics = parsed;
                    lyricsPanelOpen = true;
                    binding.cardLyricsPanel.setVisibility(View.VISIBLE);
                    Toast.makeText(this, getString(R.string.msg_lyrics_loaded, parsed.size()), Toast.LENGTH_SHORT).show();
                    updateLyricsLine(mediaController != null ? mediaController.getCurrentPosition() : 0L);
                });
            } catch (Exception e) {
                app.getAppExecutors().mainThread().execute(() ->
                        Toast.makeText(this, R.string.error_io_failure, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void updateLyricsLine(long posMs) {
        if (!lyricsPanelOpen || binding == null || loadedLyrics.isEmpty()) return;
        int idx = LyricsManager.findActiveLineIndex(loadedLyrics, posMs);
        StringBuilder sb = new StringBuilder();
        int start = Math.max(0, idx - 1);
        int end = Math.min(loadedLyrics.size(), start + 5);
        for (int i = start; i < end; i++) {
            if (i == idx) sb.append("▶ ").append(loadedLyrics.get(i).text).append("\n");
            else sb.append(loadedLyrics.get(i).text).append("\n");
        }
        binding.tvLyricsBody.setText(sb.toString().trim());
    }

    private void showSleepTimerDialog() {
        final String[] labels = {
                getString(R.string.sleep_off),
                "15 min",
                "30 min",
                "45 min",
                "60 min",
                getString(R.string.sleep_end_of_track)
        };
        final int[] modes = {0, 15, 30, 45, 60, -1};
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.title_sleep_timer)
                .setItems(labels, (d, idx) -> {
                    if (mediaController == null) return;
                    Bundle args = new Bundle();
                    args.putInt(MediaXPlaybackService.ARG_SLEEP_MODE, modes[idx]);
                    mediaController.sendCustomCommand(
                            new SessionCommand(MediaXPlaybackService.CMD_SET_SLEEP_TIMER, Bundle.EMPTY), args);
                    Toast.makeText(this, getString(R.string.msg_sleep_timer_set, labels[idx]), Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void updateModeButtons() {
        if (mediaController == null || binding == null) return;
        binding.btnShuffle.setAlpha(mediaController.getShuffleModeEnabled() ? 1.0f : 0.45f);
        int repeat = mediaController.getRepeatMode();
        binding.btnRepeat.setAlpha(repeat == Player.REPEAT_MODE_OFF ? 0.45f : 1.0f);
        binding.btnRepeat.setText(repeat == Player.REPEAT_MODE_ONE ? "1" : (repeat == Player.REPEAT_MODE_ALL ? "All" : ""));
    }

    private void updateFavIcon(boolean fav) {
        if (binding != null) binding.btnFavorite.setIconResource(fav ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (binding != null) binding.visualizerView.release();
        if (controllerFuture != null) MediaController.releaseFuture(controllerFuture);
        binding = null;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
