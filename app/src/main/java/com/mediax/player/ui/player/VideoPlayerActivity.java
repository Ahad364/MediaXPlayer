package com.mediax.player.ui.player;

import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.databinding.ActivityVideoPlayerBinding;
import com.mediax.player.repository.MediaFoundationRepository;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.utils.TimeFormatter;

public class VideoPlayerActivity extends AppCompatActivity {

    public static final String EXTRA_URI = "extra_video_uri";
    public static final String EXTRA_TITLE = "extra_video_title";
    public static final String EXTRA_DURATION_MS = "extra_video_duration";
    public static final String EXTRA_RESOLUTION = "extra_video_resolution";
    public static final String EXTRA_SIZE_BYTES = "extra_video_size";
    public static final String EXTRA_RESUME_MS = "extra_video_resume";

    private ActivityVideoPlayerBinding binding;
    private MediaFoundationRepository repository;
    private MediaPlayer activeMediaPlayer;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private String mediaUri = "";
    private String mediaTitle = "Video";
    private long resumePositionMs = 0L;
    private long totalDurationMs = 0L;
    private boolean controlsVisible = true;
    private boolean controlsLocked = false;
    private boolean fillScreen = false;
    private float currentSpeed = 1.0f;

    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            if (binding != null && binding.videoView.isPlaying()) {
                int pos = binding.videoView.getCurrentPosition();
                binding.seekBar.setProgress(pos);
                binding.tvCurrentTime.setText(TimeFormatter.formatDuration(pos));
            }
            handler.postDelayed(this, 500L);
        }
    };

    private final Runnable autoHideRunnable = () -> setControlsVisible(false);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MediaXApplication app = (MediaXApplication) getApplication();
        ThemeManager.applyTheme(this, app.getPreferenceManager());
        super.onCreate(savedInstanceState);

        binding = ActivityVideoPlayerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        enterImmersiveMode();
        repository = new MediaFoundationRepository(app, app.getAppExecutors(), app.getDatabase());

        mediaUri = getIntent().getStringExtra(EXTRA_URI);
        if (mediaUri == null) mediaUri = "";
        String titleExtra = getIntent().getStringExtra(EXTRA_TITLE);
        if (titleExtra != null) mediaTitle = titleExtra;
        resumePositionMs = getIntent().getLongExtra(EXTRA_RESUME_MS, 0L);

        binding.tvVideoTitle.setText(mediaTitle);

        setupControls();
        setupVideoPlayback();
        refreshFavoriteIcon();
    }

    private void setupControls() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.videoTouchSurface.setOnClickListener(v -> setControlsVisible(!controlsVisible));

        binding.btnPlayPause.setOnClickListener(v -> {
            if (binding.videoView.isPlaying()) {
                binding.videoView.pause();
                binding.btnPlayPause.setIconResource(R.drawable.ic_play);
            } else {
                binding.videoView.start();
                binding.btnPlayPause.setIconResource(R.drawable.ic_pause);
            }
            scheduleAutoHide();
        });

        binding.btnRewind.setOnClickListener(v -> seekRelative(-10_000));
        binding.btnForward.setOnClickListener(v -> seekRelative(10_000));
        binding.btnAspectRatio.setOnClickListener(v -> toggleAspectFill());
        binding.btnSpeed.setOnClickListener(v -> showSpeedPicker());
        binding.btnInfo.setOnClickListener(v -> showVideoInfo());
        binding.btnFavorite.setOnClickListener(v -> repository.toggleFavorite(mediaUri, "VIDEO", mediaTitle, this::updateFavIcon));

        binding.btnLock.setOnClickListener(v -> {
            controlsLocked = !controlsLocked;
            binding.layoutCenterControls.setVisibility(controlsLocked ? View.GONE : View.VISIBLE);
            binding.layoutBottomControls.setVisibility(controlsLocked ? View.GONE : View.VISIBLE);
            binding.btnLock.setText(controlsLocked ? R.string.action_unlock : R.string.action_lock);
        });

        binding.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    binding.tvCurrentTime.setText(TimeFormatter.formatDuration(progress));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(autoHideRunnable);
            }
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                binding.videoView.seekTo(seekBar.getProgress());
                scheduleAutoHide();
            }
        });
    }

    private void setupVideoPlayback() {
        if (mediaUri.isEmpty()) {
            Toast.makeText(this, R.string.error_io_failure, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        binding.videoView.setVideoURI(Uri.parse(mediaUri));
        binding.videoView.setOnPreparedListener(mp -> {
            activeMediaPlayer = mp;
            totalDurationMs = mp.getDuration();
            binding.seekBar.setMax((int) totalDurationMs);
            binding.tvTotalTime.setText(TimeFormatter.formatDuration(totalDurationMs));
            if (resumePositionMs > 0 && resumePositionMs < totalDurationMs - 2000L) {
                binding.videoView.seekTo((int) resumePositionMs);
            }
            binding.videoView.start();
            binding.btnPlayPause.setIconResource(R.drawable.ic_pause);
            handler.post(progressRunnable);
            scheduleAutoHide();
        });
        binding.videoView.setOnCompletionListener(mp -> {
            binding.btnPlayPause.setIconResource(R.drawable.ic_play);
            setControlsVisible(true);
        });
        binding.videoView.setOnErrorListener((mp, what, extra) -> {
            Toast.makeText(this, R.string.error_playback_unsupported, Toast.LENGTH_LONG).show();
            return true;
        });
    }

    private void seekRelative(int deltaMs) {
        int next = Math.max(0, Math.min(binding.videoView.getCurrentPosition() + deltaMs, (int) totalDurationMs));
        binding.videoView.seekTo(next);
        binding.seekBar.setProgress(next);
        binding.tvCurrentTime.setText(TimeFormatter.formatDuration(next));
        scheduleAutoHide();
    }

    private void toggleAspectFill() {
        fillScreen = !fillScreen;
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                fillScreen ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        params.gravity = Gravity.CENTER;
        binding.videoView.setLayoutParams(params);
        scheduleAutoHide();
    }

    private void showSpeedPicker() {
        final String[] labels = {"0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "2.0x"};
        final float[] speeds = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.label_playback_speed)
                .setItems(labels, (d, idx) -> {
                    currentSpeed = speeds[idx];
                    binding.btnSpeed.setText(labels[idx]);
                    if (activeMediaPlayer != null) {
                        try {
                            PlaybackParams p = activeMediaPlayer.getPlaybackParams();
                            p.setSpeed(currentSpeed);
                            activeMediaPlayer.setPlaybackParams(p);
                        } catch (Exception ignored) {
                        }
                    }
                })
                .show();
    }

    private void showVideoInfo() {
        String res = getIntent().getStringExtra(EXTRA_RESOLUTION);
        long size = getIntent().getLongExtra(EXTRA_SIZE_BYTES, 0L);
        String msg = "Title: " + mediaTitle
                + "\nResolution: " + (res == null ? "Unknown" : res)
                + "\nDuration: " + TimeFormatter.formatDuration(totalDurationMs)
                + "\nSize: " + TimeFormatter.formatFileSize(size);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.label_video_info)
                .setMessage(msg)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void refreshFavoriteIcon() {
        if (!mediaUri.isEmpty()) {
            repository.checkFavorite(mediaUri, this::updateFavIcon);
        }
    }

    private void updateFavIcon(boolean isFav) {
        if (binding != null) {
            binding.btnFavorite.setIconResource(isFav ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        }
    }

    private void setControlsVisible(boolean visible) {
        controlsVisible = visible;
        if (binding == null) return;
        int vis = visible ? View.VISIBLE : View.GONE;
        binding.layoutTopControls.setVisibility(vis);
        if (!controlsLocked) {
            binding.layoutCenterControls.setVisibility(vis);
            binding.layoutBottomControls.setVisibility(vis);
        }
        if (visible) scheduleAutoHide();
    }

    private void scheduleAutoHide() {
        handler.removeCallbacks(autoHideRunnable);
        handler.postDelayed(autoHideRunnable, 4000L);
    }

    private void enterImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        controller.hide(WindowInsetsCompat.Type.systemBars());
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!mediaUri.isEmpty() && binding != null) {
            long pos = binding.videoView.getCurrentPosition();
            repository.recordPlaybackHistory(mediaUri, "VIDEO", mediaTitle, totalDurationMs, pos);
        }
        if (binding != null && binding.videoView.isPlaying()) {
            binding.videoView.pause();
            binding.btnPlayPause.setIconResource(R.drawable.ic_play);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (binding != null) {
            binding.videoView.stopPlayback();
            binding = null;
        }
    }
}
