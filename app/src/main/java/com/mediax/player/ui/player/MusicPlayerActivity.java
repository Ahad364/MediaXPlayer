package com.mediax.player.ui.player;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.databinding.ActivityMusicPlayerBinding;
import com.mediax.player.repository.MediaFoundationRepository;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.utils.TimeFormatter;

public class MusicPlayerActivity extends AppCompatActivity {

    public static final String EXTRA_URI = "extra_audio_uri";
    public static final String EXTRA_TITLE = "extra_audio_title";
    public static final String EXTRA_ARTIST = "extra_audio_artist";
    public static final String EXTRA_ALBUM = "extra_audio_album";
    public static final String EXTRA_DURATION_MS = "extra_audio_duration";

    private ActivityMusicPlayerBinding binding;
    private MediaFoundationRepository repository;
    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private String audioUri = "";
    private String title = "Unknown Track";
    private long totalDurationMs = 0L;
    private boolean isPrepared = false;

    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && isPrepared && mediaPlayer.isPlaying() && binding != null) {
                int pos = mediaPlayer.getCurrentPosition();
                binding.seekBar.setProgress(pos);
                binding.tvCurrentTime.setText(TimeFormatter.formatDuration(pos));
            }
            handler.postDelayed(this, 500L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MediaXApplication app = (MediaXApplication) getApplication();
        ThemeManager.applyTheme(this, app.getPreferenceManager());
        super.onCreate(savedInstanceState);

        binding = ActivityMusicPlayerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_now_playing);
        }

        repository = new MediaFoundationRepository(app, app.getAppExecutors(), app.getDatabase());

        audioUri = getIntent().getStringExtra(EXTRA_URI);
        if (audioUri == null) audioUri = "";
        String t = getIntent().getStringExtra(EXTRA_TITLE);
        if (t != null) title = t;
        String artist = getIntent().getStringExtra(EXTRA_ARTIST);
        String album = getIntent().getStringExtra(EXTRA_ALBUM);
        totalDurationMs = getIntent().getLongExtra(EXTRA_DURATION_MS, 0L);

        binding.tvTrackTitle.setText(title);
        binding.tvTrackArtist.setText((artist == null ? "Unknown Artist" : artist)
                + " • " + (album == null ? "Unknown Album" : album));
        binding.tvTotalTime.setText(TimeFormatter.formatDuration(totalDurationMs));

        setupControls();
        initPlayer();
        if (!audioUri.isEmpty()) {
            repository.checkFavorite(audioUri, this::updateFavIcon);
        }
    }

    private void setupControls() {
        binding.btnPlayPause.setOnClickListener(v -> {
            if (!isPrepared || mediaPlayer == null) return;
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                binding.btnPlayPause.setIconResource(R.drawable.ic_play);
            } else {
                mediaPlayer.start();
                binding.btnPlayPause.setIconResource(R.drawable.ic_pause);
            }
        });

        binding.btnRewind.setOnClickListener(v -> seekBy(-10_000));
        binding.btnForward.setOnClickListener(v -> seekBy(10_000));
        binding.btnFavorite.setOnClickListener(v ->
                repository.toggleFavorite(audioUri, "AUDIO", title, this::updateFavIcon)
        );

        binding.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) binding.tvCurrentTime.setText(TimeFormatter.formatDuration(progress));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                if (isPrepared && mediaPlayer != null) {
                    mediaPlayer.seekTo(seekBar.getProgress());
                }
            }
        });
    }

    private void initPlayer() {
        if (audioUri.isEmpty()) {
            Toast.makeText(this, R.string.error_io_failure, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .build());
        try {
            mediaPlayer.setDataSource(this, Uri.parse(audioUri));
            mediaPlayer.setOnPreparedListener(mp -> {
                isPrepared = true;
                totalDurationMs = mp.getDuration();
                binding.seekBar.setMax((int) totalDurationMs);
                binding.tvTotalTime.setText(TimeFormatter.formatDuration(totalDurationMs));
                mp.start();
                binding.btnPlayPause.setIconResource(R.drawable.ic_pause);
                handler.post(progressRunnable);
            });
            mediaPlayer.setOnCompletionListener(mp -> binding.btnPlayPause.setIconResource(R.drawable.ic_play));
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(this, R.string.error_playback_unsupported, Toast.LENGTH_SHORT).show();
                return true;
            });
            mediaPlayer.prepareAsync();
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_io_failure, Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void seekBy(int deltaMs) {
        if (!isPrepared || mediaPlayer == null) return;
        int next = Math.max(0, Math.min(mediaPlayer.getCurrentPosition() + deltaMs, (int) totalDurationMs));
        mediaPlayer.seekTo(next);
        binding.seekBar.setProgress(next);
        binding.tvCurrentTime.setText(TimeFormatter.formatDuration(next));
    }

    private void updateFavIcon(boolean fav) {
        if (binding != null) {
            binding.btnFavorite.setIconResource(fav ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!audioUri.isEmpty() && mediaPlayer != null && isPrepared) {
            repository.recordPlaybackHistory(audioUri, "AUDIO", title, totalDurationMs, mediaPlayer.getCurrentPosition());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (mediaPlayer != null) {
            try {
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
        binding = null;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
