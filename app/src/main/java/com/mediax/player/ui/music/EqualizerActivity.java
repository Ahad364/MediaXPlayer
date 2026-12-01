package com.mediax.player.ui.music;

import android.content.ComponentName;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionCommand;
import androidx.media3.session.SessionResult;
import androidx.media3.session.SessionToken;

import com.google.android.material.chip.Chip;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.databinding.ActivityEqualizerBinding;
import com.mediax.player.music.AudioEffectsManager;
import com.mediax.player.service.MediaXPlaybackService;
import com.mediax.player.theme.ThemeManager;

import java.util.List;

/**
 * Hardware Equalizer Presets, Band Sliders, Bass Boost & Crossfade Settings.
 */
@OptIn(markerClass = UnstableApi.class)
public class EqualizerActivity extends AppCompatActivity {

    private ActivityEqualizerBinding binding;
    private PreferenceManager prefs;
    private AudioEffectsManager localPreviewEffects;
    private ListenableFuture<MediaController> controllerFuture;
    private MediaController mediaController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MediaXApplication app = (MediaXApplication) getApplication();
        prefs = app.getPreferenceManager();
        ThemeManager.applyTheme(this, prefs);
        super.onCreate(savedInstanceState);

        binding = ActivityEqualizerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_equalizer);
        }

        localPreviewEffects = new AudioEffectsManager(prefs);
        setupCrossfadeAndBass();
        connectToServiceSession();
    }

    private void setupCrossfadeAndBass() {
        int crossfade = prefs.getCrossfadeSeconds();
        binding.seekCrossfade.setMax(10);
        binding.seekCrossfade.setProgress(crossfade);
        updateCrossfadeLabel(crossfade);

        binding.seekCrossfade.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                if (fromUser) {
                    prefs.setCrossfadeSeconds(progress);
                    updateCrossfadeLabel(progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        int bass = prefs.getBassBoostStrength();
        binding.seekBassBoost.setMax(1000);
        binding.seekBassBoost.setProgress(bass);
        binding.tvBassValue.setText((bass / 10) + "%");
        binding.seekBassBoost.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                if (fromUser) {
                    prefs.setBassBoostStrength(progress);
                    binding.tvBassValue.setText((progress / 10) + "%");
                    localPreviewEffects.applySavedEffects();
                    notifyServiceRefreshEffects();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        binding.switchEqEnabled.setChecked(prefs.isEqEnabled());
        binding.switchEqEnabled.setOnCheckedChangeListener((b, checked) -> {
            prefs.setEqEnabled(checked);
            localPreviewEffects.applySavedEffects();
            notifyServiceRefreshEffects();
        });
    }

    private void updateCrossfadeLabel(int sec) {
        binding.tvCrossfadeValue.setText(sec == 0
                ? getString(R.string.label_gapless_active)
                : getString(R.string.label_crossfade_seconds, sec));
    }

    private void connectToServiceSession() {
        SessionToken token = new SessionToken(this, new ComponentName(this, MediaXPlaybackService.class));
        controllerFuture = new MediaController.Builder(this, token).buildAsync();
        controllerFuture.addListener(() -> {
            try {
                mediaController = controllerFuture.get();
                ListenableFuture<SessionResult> resFuture = mediaController.sendCustomCommand(
                        new SessionCommand(MediaXPlaybackService.CMD_GET_STATE, Bundle.EMPTY), Bundle.EMPTY);
                resFuture.addListener(() -> {
                    try {
                        SessionResult res = resFuture.get();
                        int sessionId = res.extras.getInt(MediaXPlaybackService.RES_AUDIO_SESSION_ID, 0);
                        bindHardwareEq(sessionId);
                    } catch (Exception e) {
                        bindHardwareEq(0);
                    }
                }, MoreExecutors.directExecutor());
            } catch (Exception e) {
                bindHardwareEq(0);
            }
        }, MoreExecutors.directExecutor());
    }

    private void bindHardwareEq(int sessionId) {
        if (sessionId != 0) {
            localPreviewEffects.attachToSession(sessionId);
        }
        runOnUiThread(() -> {
            if (binding == null) return;
            if (!localPreviewEffects.isEqualizerSupported()) {
                binding.tvEqStatus.setVisibility(View.VISIBLE);
                binding.tvEqStatus.setText(sessionId == 0
                        ? R.string.msg_eq_start_music_first
                        : R.string.msg_eq_hardware_unavailable);
                return;
            }
            binding.tvEqStatus.setVisibility(View.GONE);
            buildPresetChips();
            buildBandSliders();
        });
    }

    private void buildPresetChips() {
        binding.chipGroupPresets.removeAllViews();
        List<String> presets = localPreviewEffects.getPresetNames();
        int activePreset = prefs.getEqPresetIndex();
        for (int i = 0; i < presets.size(); i++) {
            final int idx = i;
            Chip chip = new Chip(this);
            chip.setText(presets.get(i));
            chip.setCheckable(true);
            chip.setChecked(i == activePreset && prefs.getEqBandsCsv().isEmpty());
            chip.setOnClickListener(v -> {
                localPreviewEffects.usePreset(idx);
                notifyServiceRefreshEffects();
                buildBandSliders();
            });
            binding.chipGroupPresets.addView(chip);
        }
    }

    private void buildBandSliders() {
        binding.layoutEqBands.removeAllViews();
        int bands = localPreviewEffects.getNumberOfBands();
        short[] range = localPreviewEffects.getBandLevelRange();
        int minMb = range[0];
        int maxMb = range[1];
        int span = Math.max(1, maxMb - minMb);

        for (short i = 0; i < bands; i++) {
            final short bandIdx = i;
            int freqHz = localPreviewEffects.getCenterFreqHz(bandIdx);
            short currentMb = localPreviewEffects.getBandLevel(bandIdx);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, 12, 0, 12);

            TextView label = new TextView(this);
            label.setText(freqHz + " Hz (" + (currentMb / 100) + " dB)");

            SeekBar bar = new SeekBar(this);
            bar.setMax(span);
            bar.setProgress(Math.max(0, currentMb - minMb));
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        short nextMb = (short) (minMb + progress);
                        label.setText(freqHz + " Hz (" + (nextMb / 100) + " dB)");
                        localPreviewEffects.setBandLevel(bandIdx, nextMb);
                        notifyServiceRefreshEffects();
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });

            row.addView(label);
            row.addView(bar);
            binding.layoutEqBands.addView(row);
        }
    }

    private void notifyServiceRefreshEffects() {
        if (mediaController != null) {
            mediaController.sendCustomCommand(
                    new SessionCommand(MediaXPlaybackService.CMD_REFRESH_EFFECTS, Bundle.EMPTY),
                    Bundle.EMPTY
            );
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (localPreviewEffects != null) localPreviewEffects.release();
        if (controllerFuture != null) MediaController.releaseFuture(controllerFuture);
        binding = null;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
