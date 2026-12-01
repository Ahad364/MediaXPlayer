package com.mediax.player.ui.player;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.common.TrackGroup;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.Tracks;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.SeekParameters;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.audio.DefaultAudioSink;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.ui.AspectRatioFrameLayout;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.database.entity.VideoBookmarkEntity;
import com.mediax.player.databinding.ActivityVideoPlayerBinding;
import com.mediax.player.repository.MediaFoundationRepository;
import com.mediax.player.repository.StatsRepository;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.utils.TimeFormatter;
import com.mediax.player.video.AudioDelayProcessor;
import com.mediax.player.video.ScreenshotHelper;
import com.mediax.player.video.SrtVttParser;
import com.mediax.player.video.VideoGestureController;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@OptIn(markerClass = UnstableApi.class)
public class VideoPlayerActivity extends AppCompatActivity {

    public static final String EXTRA_URI = "extra_video_uri";
    public static final String EXTRA_TITLE = "extra_video_title";
    public static final String EXTRA_DURATION_MS = "extra_video_duration";
    public static final String EXTRA_RESOLUTION = "extra_video_resolution";
    public static final String EXTRA_SIZE_BYTES = "extra_video_size";
    public static final String EXTRA_RESUME_MS = "extra_video_resume";

    private ActivityVideoPlayerBinding binding;
    private MediaXApplication app;
    private PreferenceManager prefs;
    private MediaFoundationRepository repository;
    private StatsRepository statsRepository;

    private ExoPlayer exoPlayer;
    private DefaultTrackSelector trackSelector;
    private AudioDelayProcessor audioDelayProcessor;
    private AudioManager audioManager;
    private VideoGestureController gestureController;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private String mediaUri = "";
    private String mediaTitle = "Video";
    private long resumePositionMs = -1L;
    private long totalDurationMs = 0L;
    private long sessionWatchStartMs = 0L;

    private boolean controlsVisible = true;
    private boolean controlsLocked = false;
    private float currentSpeed = 1.0f;
    private int aspectModeIndex = 0;
    private long abPointA = -1L, abPointB = -1L;
    private float detectedFps = 30f, zoomScale = 1.0f, panX = 0f, panY = 0f;
    private List<SrtVttParser.TimedCue> externalSubCues = Collections.emptyList();
    private long subtitleDelayMs = 0L;
    private boolean hasDrmContent = false;
    private long gestureSeekBasePos = 0L, gestureSeekTargetPos = 0L;
    private float currentBrightness = -1f;
    private List<VideoBookmarkEntity> activeBookmarks = Collections.emptyList();

    private final ActivityResultLauncher<String[]> subtitlePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> { if (uri != null) loadExternalSubtitle(uri); });
    private final ActivityResultLauncher<String[]> customCoverLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null && !mediaUri.isEmpty()) repository.saveCustomVideoCover(mediaUri, uri, ok ->
                        Toast.makeText(this, ok ? R.string.msg_custom_cover_saved : R.string.error_io_failure, Toast.LENGTH_SHORT).show());
            });

    private final Runnable tickerRunnable = new Runnable() {
        @Override public void run() {
            if (exoPlayer != null && binding != null) {
                long pos = exoPlayer.getCurrentPosition();
                long dur = Math.max(0L, exoPlayer.getDuration());
                if (dur > 0L) totalDurationMs = dur;
                binding.seekBar.setMax((int) Math.min(Integer.MAX_VALUE, totalDurationMs));
                binding.seekBar.setProgress((int) Math.min(Integer.MAX_VALUE, pos));
                binding.tvCurrentTime.setText(TimeFormatter.formatDuration(pos));
                binding.tvTotalTime.setText(TimeFormatter.formatDuration(totalDurationMs));
                if (abPointA >= 0 && abPointB > abPointA && pos >= abPointB) exoPlayer.seekTo(abPointA);
                updateExternalSubtitleOverlay(pos);
            }
            handler.postDelayed(this, 60L);
        }
    };

    private final Runnable autoHideRunnable = () -> setControlsVisible(false);
    private final Runnable hideHudRunnable = () -> { if (binding != null) binding.tvGestureHud.setVisibility(View.GONE); };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        app = (MediaXApplication) getApplication();
        prefs = app.getPreferenceManager();
        ThemeManager.applyTheme(this, prefs);
        super.onCreate(savedInstanceState);

        binding = ActivityVideoPlayerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        enterImmersiveMode();

        repository = new MediaFoundationRepository(app, app.getAppExecutors(), app.getDatabase());
        statsRepository = new StatsRepository(app.getAppExecutors(), app.getDatabase());
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        mediaUri = getIntent().getStringExtra(EXTRA_URI);
        if (mediaUri == null) mediaUri = "";
        String t = getIntent().getStringExtra(EXTRA_TITLE);
        if (t != null) mediaTitle = t;
        resumePositionMs = getIntent().getLongExtra(EXTRA_RESUME_MS, -1L);
        totalDurationMs = getIntent().getLongExtra(EXTRA_DURATION_MS, 0L);
        binding.tvVideoTitle.setText(mediaTitle);

        setupControls();
        setupGestures();
        initExoPlayer();

        if (!mediaUri.isEmpty()) {
            repository.checkFavorite(mediaUri, this::updateFavIcon);
            repository.observeBookmarks(mediaUri).observe(this, list -> activeBookmarks = list == null ? Collections.emptyList() : list);
        }
    }

    private void initExoPlayer() {
        if (mediaUri.isEmpty()) { finish(); return; }
        audioDelayProcessor = new AudioDelayProcessor();
        trackSelector = new DefaultTrackSelector(this);
        DefaultRenderersFactory rf = new DefaultRenderersFactory(this) {
            @Override protected AudioSink buildAudioSink(@NonNull Context context, boolean efo, boolean eaopp) {
                return new DefaultAudioSink.Builder(context).setEnableFloatOutput(efo)
                        .setEnableAudioOutputPlaybackParameters(eaopp)
                        .setAudioProcessors(new AudioProcessor[]{audioDelayProcessor}).build();
            }
        }.setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER).setEnableDecoderFallback(true);

        exoPlayer = new ExoPlayer.Builder(this, rf).setTrackSelector(trackSelector).build();
        binding.playerView.setPlayer(exoPlayer);
        exoPlayer.addListener(new Player.Listener() {
            @Override public void onIsPlayingChanged(boolean isPlaying) {
                if (binding == null) return;
                binding.btnPlayPause.setIconResource(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play);
                if (isPlaying) {
                    sessionWatchStartMs = System.currentTimeMillis();
                    exoPlayer.setSeekParameters(SeekParameters.DEFAULT);
                    scheduleAutoHide();
                } else if (sessionWatchStartMs > 0L) {
                    statsRepository.addVideoWatchTime(System.currentTimeMillis() - sessionWatchStartMs, false);
                    sessionWatchStartMs = 0L;
                }
            }
            @Override public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_ENDED) statsRepository.addVideoWatchTime(0L, true);
            }
            @Override public void onTracksChanged(@NonNull Tracks tracks) {
                hasDrmContent = false;
                for (Tracks.Group g : tracks.getGroups()) {
                    if (g.getType() == C.TRACK_TYPE_VIDEO && g.isSelected()) {
                        for (int i = 0; i < g.length; i++) if (g.isTrackSelected(i)) {
                            Format f = g.getTrackFormat(i);
                            if (f.frameRate > 1f) detectedFps = f.frameRate;
                            if (f.drmInitData != null) hasDrmContent = true;
                        }
                    }
                }
            }
            @Override public void onPlayerError(@NonNull PlaybackException error) {
                Toast.makeText(VideoPlayerActivity.this, getString(R.string.error_playback_unsupported) + " (" + error.getErrorCodeName() + ")", Toast.LENGTH_LONG).show();
            }
        });

        exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(mediaUri)));
        exoPlayer.prepare();
        if (resumePositionMs >= 0L) {
            if (resumePositionMs > 0L) exoPlayer.seekTo(resumePositionMs);
            exoPlayer.play();
        } else if (prefs.isAutoResumeVideo()) {
            repository.loadSavedResumePosition(mediaUri, savedPos -> {
                if (exoPlayer != null) {
                    if (savedPos > 0L) { exoPlayer.seekTo(savedPos); showHud(getString(R.string.msg_resumed_at, TimeFormatter.formatDuration(savedPos))); }
                    exoPlayer.play();
                }
            });
        } else exoPlayer.play();
        handler.post(tickerRunnable);
    }

    private void setupControls() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnPlayPause.setOnClickListener(v -> { if (exoPlayer != null) { if (exoPlayer.isPlaying()) exoPlayer.pause(); else exoPlayer.play(); } });
        binding.btnRewind.setOnClickListener(v -> seekRelative(-prefs.getDoubleTapSeekSeconds() * 1000L));
        binding.btnForward.setOnClickListener(v -> seekRelative(prefs.getDoubleTapSeekSeconds() * 1000L));
        binding.btnStepBack.setOnClickListener(v -> stepFrame(false));
        binding.btnStepForward.setOnClickListener(v -> stepFrame(true));
        binding.btnSpeed.setOnClickListener(v -> showSpeedPicker());
        binding.btnAspectRatio.setOnClickListener(v -> cycleAspectRatio());
        binding.btnAudioTrack.setOnClickListener(v -> showTrackDialog(C.TRACK_TYPE_AUDIO));
        binding.btnSubtitleTrack.setOnClickListener(v -> showSubtitleMenu());
        binding.btnAbRepeat.setOnClickListener(v -> handleAbRepeatClick());
        binding.btnBookmark.setOnClickListener(v -> showBookmarksDialog());
        binding.btnScreenshot.setOnClickListener(v -> captureScreenshot());
        binding.btnMoreTools.setOnClickListener(v -> showMoreToolsMenu());
        binding.btnFavorite.setOnClickListener(v -> repository.toggleFavorite(mediaUri, "VIDEO", mediaTitle, this::updateFavIcon));
        binding.btnLock.setOnClickListener(v -> { controlsLocked = !controlsLocked; updateLockUi(); });
        binding.btnResetZoom.setOnClickListener(v -> resetZoom());
        binding.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) { if (u) binding.tvCurrentTime.setText(TimeFormatter.formatDuration(p)); }
            @Override public void onStartTrackingTouch(SeekBar s) { handler.removeCallbacks(autoHideRunnable); }
            @Override public void onStopTrackingTouch(SeekBar s) { if (exoPlayer != null) exoPlayer.seekTo(s.getProgress()); scheduleAutoHide(); }
        });
    }

    private void setupGestures() {
        gestureController = new VideoGestureController(this, prefs, new VideoGestureController.Listener() {
            @Override public void onSingleTap() { setControlsVisible(!controlsVisible); }
            @Override public void onDoubleTapSeek(boolean f) { if (!controlsLocked && exoPlayer != null) { seekRelative((f ? 1L : -1L) * prefs.getDoubleTapSeekSeconds() * 1000L); showHud((f ? "+" : "-") + prefs.getDoubleTapSeekSeconds() + "s"); } }
            @Override public void onBrightnessSwipe(float d) {
                if (controlsLocked) return; WindowManager.LayoutParams lp = getWindow().getAttributes();
                if (currentBrightness < 0f) currentBrightness = lp.screenBrightness < 0f ? 0.5f : lp.screenBrightness;
                currentBrightness = Math.max(0.05f, Math.min(1.0f, currentBrightness + d)); lp.screenBrightness = currentBrightness;
                getWindow().setAttributes(lp); showHud(getString(R.string.hud_brightness, Math.round(currentBrightness * 100f)));
            }
            @Override public void onVolumeSwipe(float d) {
                if (controlsLocked || audioManager == null) return; int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC), curr = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                int step = Math.round(d * max * 1.4f); if (step == 0 && Math.abs(d) > 0.03f) step = d > 0 ? 1 : -1;
                int next = Math.max(0, Math.min(max, curr + step)); audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0);
                showHud(getString(R.string.hud_volume, max > 0 ? Math.round((next * 100f) / max) : 0));
            }
            @Override public void onHorizontalSeekStart() { if (!controlsLocked && exoPlayer != null) { gestureSeekBasePos = exoPlayer.getCurrentPosition(); gestureSeekTargetPos = gestureSeekBasePos; } }
            @Override public void onHorizontalSeekDelta(long d) { if (!controlsLocked && exoPlayer != null) { gestureSeekTargetPos = Math.max(0L, Math.min(totalDurationMs, gestureSeekBasePos + d)); long diff = gestureSeekTargetPos - gestureSeekBasePos; showHud((diff >= 0 ? "+" : "-") + TimeFormatter.formatDuration(Math.abs(diff)) + " → " + TimeFormatter.formatDuration(gestureSeekTargetPos)); } }
            @Override public void onHorizontalSeekEnd() { if (!controlsLocked && exoPlayer != null) { exoPlayer.seekTo(gestureSeekTargetPos); scheduleHudHide(); } }
            @Override public void onPinchZoom(float s) { if (!controlsLocked) { zoomScale = Math.max(1.0f, Math.min(3.0f, zoomScale * s)); applyVideoTransform(); showHud(String.format(java.util.Locale.US, "Zoom %.1fx", zoomScale)); } }
            @Override public void onPan(float dx, float dy) { if (!controlsLocked && zoomScale > 1.02f) { panX += dx; panY += dy; applyVideoTransform(); } }
            @Override public void onGestureEnd() { scheduleHudHide(); }
        });
        binding.gestureOverlay.setOnTouchListener(gestureController);
    }

    private void applyVideoTransform() {
        AspectRatioFrameLayout frame = findAspectRatioFrame(binding.playerView);
        if (frame != null) { frame.setScaleX(zoomScale); frame.setScaleY(zoomScale); frame.setTranslationX(zoomScale > 1.02f ? panX : 0f); frame.setTranslationY(zoomScale > 1.02f ? panY : 0f); }
        boolean z = zoomScale > 1.05f; gestureController.setZoomed(z); binding.btnResetZoom.setVisibility(z ? View.VISIBLE : View.GONE);
    }
    private void resetZoom() { zoomScale = 1.0f; panX = 0f; panY = 0f; applyVideoTransform(); }
    private void seekRelative(long d) { if (exoPlayer != null) { exoPlayer.seekTo(Math.max(0L, Math.min(exoPlayer.getCurrentPosition() + d, Math.max(totalDurationMs, exoPlayer.getDuration())))); scheduleAutoHide(); } }
    private void stepFrame(boolean f) {
        if (exoPlayer == null) return; if (exoPlayer.isPlaying()) exoPlayer.pause(); exoPlayer.setSeekParameters(SeekParameters.EXACT);
        long fm = Math.max(16L, Math.round(1000f / Math.max(15f, detectedFps)));
        long next = Math.max(0L, exoPlayer.getCurrentPosition() + (f ? fm : -fm)); exoPlayer.seekTo(next);
        showHud((f ? "+1F (" : "-1F (") + TimeFormatter.formatDuration(next) + ")"); scheduleHudHide();
    }
    private void handleAbRepeatClick() {
        if (exoPlayer == null) return; long pos = exoPlayer.getCurrentPosition();
        if (abPointA < 0L) { abPointA = pos; binding.btnAbRepeat.setText("A " + TimeFormatter.formatDuration(abPointA)); showHud("A-B: Point A set"); }
        else if (abPointB < 0L) { if (pos <= abPointA + 300L) { Toast.makeText(this, R.string.msg_ab_point_b_after_a, Toast.LENGTH_SHORT).show(); return; } abPointB = pos; binding.btnAbRepeat.setText("A-B Active"); exoPlayer.seekTo(abPointA); showHud("A-B Loop Active"); }
        else { abPointA = -1L; abPointB = -1L; binding.btnAbRepeat.setText("A-B"); showHud("A-B Cleared"); }
        scheduleHudHide();
    }
    private void showBookmarksDialog() {
        if (exoPlayer == null) return; List<String> items = new ArrayList<>();
        items.add(getString(R.string.action_add_bookmark_now, TimeFormatter.formatDuration(exoPlayer.getCurrentPosition())));
        for (VideoBookmarkEntity b : activeBookmarks) items.add(TimeFormatter.formatDuration(b.positionMs) + " — " + b.label);
        new MaterialAlertDialogBuilder(this).setTitle(R.string.title_bookmarks).setItems(items.toArray(new String[0]), (d, idx) -> {
            if (idx == 0) promptNewBookmark(exoPlayer.getCurrentPosition());
            else { VideoBookmarkEntity t = activeBookmarks.get(idx - 1); new MaterialAlertDialogBuilder(this).setTitle(t.label).setPositiveButton(R.string.action_jump, (d2, w2) -> exoPlayer.seekTo(t.positionMs)).setNegativeButton(R.string.action_delete, (d2, w2) -> repository.deleteVideoBookmark(t.id)).show(); }
        }).show();
    }
    private void promptNewBookmark(long posMs) {
        EditText input = new EditText(this); input.setHint(R.string.hint_bookmark_note); int p = (int) (16 * getResources().getDisplayMetrics().density); input.setPadding(p, p, p, p);
        new MaterialAlertDialogBuilder(this).setTitle(getString(R.string.action_add_bookmark_now, TimeFormatter.formatDuration(posMs))).setView(input)
            .setPositiveButton(R.string.action_save, (d, w) -> { repository.addVideoBookmark(mediaUri, posMs, input.getText().toString()); Toast.makeText(this, R.string.msg_bookmark_saved, Toast.LENGTH_SHORT).show(); })
            .setNegativeButton(android.R.string.cancel, null).show();
    }
    private void showSpeedPicker() {
        final String[] labels = {"0.25x", "0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "2.0x", "3.0x", "4.0x"};
        final float[] speeds = {0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f, 4.0f};
        new MaterialAlertDialogBuilder(this).setTitle(R.string.label_playback_speed).setItems(labels, (d, idx) -> {
            currentSpeed = speeds[idx]; binding.btnSpeed.setText(labels[idx]); if (exoPlayer != null) exoPlayer.setPlaybackParameters(new PlaybackParameters(currentSpeed));
        }).show();
    }
    private void cycleAspectRatio() {
        aspectModeIndex = (aspectModeIndex + 1) % 5; AspectRatioFrameLayout frame = findAspectRatioFrame(binding.playerView);
        if (aspectModeIndex == 0) { binding.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT); if (frame != null) frame.setAspectRatio(0f); showHud("Aspect: Fit"); }
        else if (aspectModeIndex == 1) { binding.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM); showHud("Aspect: Zoom Crop"); }
        else if (aspectModeIndex == 2) { binding.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL); showHud("Aspect: Stretch Fill"); }
        else if (aspectModeIndex == 3) { binding.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT); if (frame != null) frame.setAspectRatio(16f / 9f); showHud("Aspect: 16:9"); }
        else { binding.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT); if (frame != null) frame.setAspectRatio(4f / 3f); showHud("Aspect: 4:3"); }
        scheduleHudHide();
    }
    private void showTrackDialog(int trackType) {
        if (exoPlayer == null || trackSelector == null) return; Tracks tracks = exoPlayer.getCurrentTracks();
        List<String> labels = new ArrayList<>(); List<TrackSelectionOverride> overrides = new ArrayList<>();
        if (trackType == C.TRACK_TYPE_TEXT) { labels.add(getString(R.string.label_subtitles_off)); overrides.add(null); }
        for (Tracks.Group g : tracks.getGroups()) {
            if (g.getType() != trackType) continue; TrackGroup mg = g.getMediaTrackGroup();
            for (int i = 0; i < g.length; i++) {
                if (!g.isTrackSupported(i)) continue; Format f = g.getTrackFormat(i);
                String name = f.label != null ? f.label : ((f.language != null ? f.language.toUpperCase(java.util.Locale.ROOT) : "UND") + " Track #" + (labels.size() + 1));
                if (g.isTrackSelected(i)) name = "✓ " + name; labels.add(name); overrides.add(new TrackSelectionOverride(mg, i));
            }
        }
        if (labels.isEmpty()) { Toast.makeText(this, R.string.msg_no_tracks_found, Toast.LENGTH_SHORT).show(); return; }
        new MaterialAlertDialogBuilder(this).setTitle(trackType == C.TRACK_TYPE_AUDIO ? R.string.title_audio_tracks : R.string.title_subtitles).setItems(labels.toArray(new String[0]), (d, idx) -> {
            DefaultTrackSelector.Parameters.Builder b = trackSelector.buildUponParameters();
            if (trackType == C.TRACK_TYPE_TEXT) { externalSubCues = Collections.emptyList(); binding.tvExternalSubtitle.setVisibility(View.GONE); }
            TrackSelectionOverride chosen = overrides.get(idx);
            if (chosen == null) b.setTrackTypeDisabled(trackType, true); else b.setTrackTypeDisabled(trackType, false).setOverrideForType(chosen);
            trackSelector.setParameters(b);
        }).show();
    }
    private void showSubtitleMenu() {
        String[] opts = {getString(R.string.title_embedded_subtitles), getString(R.string.action_load_external_subtitle), getString(R.string.action_subtitle_delay, subtitleDelayMs)};
        new MaterialAlertDialogBuilder(this).setTitle(R.string.title_subtitles).setItems(opts, (d, idx) -> {
            if (idx == 0) showTrackDialog(C.TRACK_TYPE_TEXT); else if (idx == 1) subtitlePickerLauncher.launch(new String[]{"*/*"}); else showSubtitleDelayDialog();
        }).show();
    }
    private void loadExternalSubtitle(@NonNull Uri uri) {
        app.getAppExecutors().diskIO().execute(() -> {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) return; BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder(); String line; while ((line = r.readLine()) != null) sb.append(line).append('\n');
                List<SrtVttParser.TimedCue> parsed = SrtVttParser.parse(sb.toString());
                app.getAppExecutors().mainThread().execute(() -> {
                    externalSubCues = parsed;
                    if (trackSelector != null) trackSelector.setParameters(trackSelector.buildUponParameters().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true));
                    Toast.makeText(this, getString(R.string.msg_subtitles_loaded, parsed.size()), Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) { app.getAppExecutors().mainThread().execute(() -> Toast.makeText(this, R.string.error_io_failure, Toast.LENGTH_SHORT).show()); }
        });
    }
    private void updateExternalSubtitleOverlay(long posMs) {
        if (externalSubCues.isEmpty()) { if (binding.tvExternalSubtitle.getVisibility() != View.GONE) binding.tvExternalSubtitle.setVisibility(View.GONE); return; }
        String text = SrtVttParser.findActiveText(externalSubCues, posMs, subtitleDelayMs);
        if (text == null || text.isEmpty()) binding.tvExternalSubtitle.setVisibility(View.GONE);
        else { binding.tvExternalSubtitle.setText(text); binding.tvExternalSubtitle.setVisibility(View.VISIBLE); }
    }
    private void showSubtitleDelayDialog() {
        final String[] labels = {"-2000ms", "-500ms", "-100ms", "Reset (0ms)", "+100ms", "+500ms", "+2000ms"}; final long[] deltas = {-2000L, -500L, -100L, 0L, 100L, 500L, 2000L};
        new MaterialAlertDialogBuilder(this).setTitle(getString(R.string.action_subtitle_delay, subtitleDelayMs)).setItems(labels, (d, idx) -> {
            subtitleDelayMs = deltas[idx] == 0L ? 0L : Math.max(-10000L, Math.min(10000L, subtitleDelayMs + deltas[idx])); showHud("Subtitle Delay: " + subtitleDelayMs + " ms"); scheduleHudHide();
        }).show();
    }
    private void showAudioDelayDialog() {
        long curr = audioDelayProcessor != null ? audioDelayProcessor.getDelayMs() : 0L;
        final String[] labels = {"-500ms", "-100ms", "Reset (0ms)", "+100ms", "+500ms"}; final long[] deltas = {-500L, -100L, 0L, 100L, 500L};
        new MaterialAlertDialogBuilder(this).setTitle(getString(R.string.action_audio_delay, curr)).setItems(labels, (d, idx) -> {
            if (audioDelayProcessor == null || exoPlayer == null) return;
            long next = deltas[idx] == 0L ? 0L : Math.max(-2000L, Math.min(2000L, curr + deltas[idx]));
            audioDelayProcessor.setDelayMs(next); exoPlayer.seekTo(exoPlayer.getCurrentPosition()); showHud("Audio Delay: " + next + " ms"); scheduleHudHide();
        }).show();
    }
    private void captureScreenshot() {
        ScreenshotHelper.captureFromSurface(this, binding.playerView.getVideoSurfaceView(), hasDrmContent, app.getAppExecutors(), new ScreenshotHelper.Callback() {
            @Override public void onSuccess(@NonNull String loc) { Toast.makeText(VideoPlayerActivity.this, getString(R.string.msg_screenshot_saved, loc), Toast.LENGTH_SHORT).show(); }
            @Override public void onFailure(@NonNull String reason) { Toast.makeText(VideoPlayerActivity.this, reason, Toast.LENGTH_LONG).show(); }
        });
    }
    private void showMoreToolsMenu() {
        long ad = audioDelayProcessor != null ? audioDelayProcessor.getDelayMs() : 0L;
        String[] opts = {getString(R.string.action_audio_delay, ad), getString(R.string.label_video_info), getString(R.string.action_rotate_screen), getString(R.string.action_set_custom_cover)};
        new MaterialAlertDialogBuilder(this).setTitle(R.string.title_player_tools).setItems(opts, (d, idx) -> {
            if (idx == 0) showAudioDelayDialog(); else if (idx == 1) showVideoInfo(); else if (idx == 2) setRequestedOrientation(getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE); else customCoverLauncher.launch(new String[]{"image/*"});
        }).show();
    }
    private void showVideoInfo() {
        StringBuilder sb = new StringBuilder().append("Title: ").append(mediaTitle).append("\nDuration: ").append(TimeFormatter.formatDuration(totalDurationMs)).append("\nSize: ").append(TimeFormatter.formatFileSize(getIntent().getLongExtra(EXTRA_SIZE_BYTES, 0L))).append("\nFPS: ").append(String.format(java.util.Locale.US, "%.2f", detectedFps));
        if (exoPlayer != null) { Format vf = exoPlayer.getVideoFormat(), af = exoPlayer.getAudioFormat(); if (vf != null) sb.append("\nVideo: ").append(vf.width).append("x").append(vf.height).append(" (").append(vf.sampleMimeType).append(")"); if (af != null) sb.append("\nAudio: ").append(af.sampleMimeType).append(" • ").append(af.channelCount).append("ch • ").append(af.sampleRate).append(" Hz"); }
        new MaterialAlertDialogBuilder(this).setTitle(R.string.label_video_info).setMessage(sb.toString()).setPositiveButton(android.R.string.ok, null).show();
    }
    private void updateLockUi() { binding.layoutTopControls.setVisibility(controlsLocked ? View.GONE : View.VISIBLE); binding.layoutCenterControls.setVisibility(controlsLocked ? View.GONE : View.VISIBLE); binding.layoutBottomControls.setVisibility(controlsLocked ? View.GONE : View.VISIBLE); binding.btnLock.setText(controlsLocked ? R.string.action_unlock : R.string.action_lock); }
    private void setControlsVisible(boolean visible) {
        controlsVisible = visible; if (binding == null) return;
        if (controlsLocked) { binding.btnLock.setVisibility(visible ? View.VISIBLE : View.GONE); return; }
        int vis = visible ? View.VISIBLE : View.GONE;
        binding.layoutTopControls.setVisibility(vis); binding.layoutCenterControls.setVisibility(vis); binding.layoutBottomControls.setVisibility(vis); binding.btnLock.setVisibility(vis);
        if (visible) scheduleAutoHide();
    }
    private void showHud(@NonNull String m) { if (binding == null) return; binding.tvGestureHud.setText(m); binding.tvGestureHud.setVisibility(View.VISIBLE); handler.removeCallbacks(hideHudRunnable); }
    private void scheduleHudHide() { handler.removeCallbacks(hideHudRunnable); handler.postDelayed(hideHudRunnable, 1200L); }
    private void scheduleAutoHide() { handler.removeCallbacks(autoHideRunnable); handler.postDelayed(autoHideRunnable, 4000L); }
    private void updateFavIcon(boolean f) { if (binding != null) binding.btnFavorite.setIconResource(f ? R.drawable.ic_favorite : R.drawable.ic_favorite_border); }
    @Nullable private AspectRatioFrameLayout findAspectRatioFrame(@NonNull ViewGroup r) {
        for (int i = 0; i < r.getChildCount(); i++) { View c = r.getChildAt(i); if (c instanceof AspectRatioFrameLayout) return (AspectRatioFrameLayout) c; if (c instanceof ViewGroup) { AspectRatioFrameLayout n = findAspectRatioFrame((ViewGroup) c); if (n != null) return n; } }
        return null;
    }
    private void enterImmersiveMode() { WindowCompat.setDecorFitsSystemWindows(getWindow(), false); WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()); c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE); c.hide(WindowInsetsCompat.Type.systemBars()); }
    @Override protected void onPause() {
        super.onPause();
        if (sessionWatchStartMs > 0L) { statsRepository.addVideoWatchTime(System.currentTimeMillis() - sessionWatchStartMs, false); sessionWatchStartMs = 0L; }
        if (exoPlayer != null && !mediaUri.isEmpty()) { repository.recordPlaybackHistory(mediaUri, "VIDEO", mediaTitle, Math.max(totalDurationMs, exoPlayer.getDuration()), exoPlayer.getCurrentPosition()); exoPlayer.pause(); }
    }
    @Override protected void onDestroy() { super.onDestroy(); handler.removeCallbacksAndMessages(null); if (exoPlayer != null) { exoPlayer.release(); exoPlayer = null; } binding = null; }
}
