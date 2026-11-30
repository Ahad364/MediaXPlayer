package com.mediax.player.ui.settings;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.databinding.ActivityCustomizationBinding;
import com.mediax.player.theme.ThemeManager;

public class CustomizationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        PreferenceManager prefs = ((MediaXApplication) getApplication()).getPreferenceManager();
        ThemeManager.applyTheme(this, prefs);

        super.onCreate(savedInstanceState);
        ActivityCustomizationBinding binding = ActivityCustomizationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_customization);
        }

        binding.switchHomeStats.setChecked(prefs.isShowHomeStats());
        binding.switchHomeQuickActions.setChecked(prefs.isShowHomeQuickActions());
        binding.switchHomeRecent.setChecked(prefs.isShowHomeRecent());
        binding.switchGridView.setChecked(prefs.isGridViewEnabled());
        binding.switchPrivacyMode.setChecked(prefs.isPrivacyModeEnabled());

        binding.switchGestureBrightness.setChecked(prefs.isGestureBrightnessEnabled());
        binding.switchGestureVolume.setChecked(prefs.isGestureVolumeEnabled());
        binding.switchGestureSeek.setChecked(prefs.isGestureSeekEnabled());
        binding.switchGestureDoubleTap.setChecked(prefs.isGestureDoubleTapEnabled());
        binding.switchGesturePinch.setChecked(prefs.isGesturePinchZoomEnabled());
        binding.switchAutoResume.setChecked(prefs.isAutoResumeVideo());
        binding.btnDoubleTapSeconds.setText(getString(R.string.pref_double_tap_seconds_fmt, prefs.getDoubleTapSeekSeconds()));

        binding.switchHomeStats.setOnCheckedChangeListener((b, c) -> prefs.setShowHomeStats(c));
        binding.switchHomeQuickActions.setOnCheckedChangeListener((b, c) -> prefs.setShowHomeQuickActions(c));
        binding.switchHomeRecent.setOnCheckedChangeListener((b, c) -> prefs.setShowHomeRecent(c));
        binding.switchGridView.setOnCheckedChangeListener((b, c) -> prefs.setGridViewEnabled(c));
        binding.switchPrivacyMode.setOnCheckedChangeListener((b, c) -> {
            prefs.setPrivacyModeEnabled(c);
            ThemeManager.applyPrivacyFlag(this, c);
        });

        binding.switchGestureBrightness.setOnCheckedChangeListener((b, c) -> prefs.setGestureBrightnessEnabled(c));
        binding.switchGestureVolume.setOnCheckedChangeListener((b, c) -> prefs.setGestureVolumeEnabled(c));
        binding.switchGestureSeek.setOnCheckedChangeListener((b, c) -> prefs.setGestureSeekEnabled(c));
        binding.switchGestureDoubleTap.setOnCheckedChangeListener((b, c) -> prefs.setGestureDoubleTapEnabled(c));
        binding.switchGesturePinch.setOnCheckedChangeListener((b, c) -> prefs.setGesturePinchZoomEnabled(c));
        binding.switchAutoResume.setOnCheckedChangeListener((b, c) -> prefs.setAutoResumeVideo(c));

        binding.btnDoubleTapSeconds.setOnClickListener(v -> {
            final String[] labels = {"5s", "10s", "15s", "30s"};
            final int[] values = {5, 10, 15, 30};
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.pref_double_tap_seconds)
                    .setItems(labels, (d, idx) -> {
                        prefs.setDoubleTapSeekSeconds(values[idx]);
                        binding.btnDoubleTapSeconds.setText(getString(R.string.pref_double_tap_seconds_fmt, values[idx]));
                    })
                    .show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
