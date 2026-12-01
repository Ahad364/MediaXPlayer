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
    @Override protected void onCreate(Bundle savedInstanceState) {
        PreferenceManager prefs = ((MediaXApplication) getApplication()).getPreferenceManager();
        ThemeManager.applyTheme(this, prefs); super.onCreate(savedInstanceState);
        ActivityCustomizationBinding b = ActivityCustomizationBinding.inflate(getLayoutInflater()); setContentView(b.getRoot()); setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); getSupportActionBar().setTitle(R.string.title_customization); }
        b.switchHomeStats.setChecked(prefs.isShowHomeStats()); b.switchHomeQuickActions.setChecked(prefs.isShowHomeQuickActions());
        b.switchHomeRecent.setChecked(prefs.isShowHomeRecent()); b.switchGridView.setChecked(prefs.isGridViewEnabled()); b.switchPrivacyMode.setChecked(prefs.isPrivacyModeEnabled());
        b.switchGestureBrightness.setChecked(prefs.isGestureBrightnessEnabled()); b.switchGestureVolume.setChecked(prefs.isGestureVolumeEnabled());
        b.switchGestureSeek.setChecked(prefs.isGestureSeekEnabled()); b.switchGestureDoubleTap.setChecked(prefs.isGestureDoubleTapEnabled());
        b.switchGesturePinch.setChecked(prefs.isGesturePinchZoomEnabled()); b.switchAutoResume.setChecked(prefs.isAutoResumeVideo());
        b.btnDoubleTapSeconds.setText(getString(R.string.pref_double_tap_seconds_fmt, prefs.getDoubleTapSeekSeconds()));
        b.switchHomeStats.setOnCheckedChangeListener((v, c) -> prefs.setShowHomeStats(c));
        b.switchHomeQuickActions.setOnCheckedChangeListener((v, c) -> prefs.setShowHomeQuickActions(c));
        b.switchHomeRecent.setOnCheckedChangeListener((v, c) -> prefs.setShowHomeRecent(c));
        b.switchGridView.setOnCheckedChangeListener((v, c) -> prefs.setGridViewEnabled(c));
        b.switchPrivacyMode.setOnCheckedChangeListener((v, c) -> { prefs.setPrivacyModeEnabled(c); ThemeManager.applyPrivacyFlag(this, c); });
        b.switchGestureBrightness.setOnCheckedChangeListener((v, c) -> prefs.setGestureBrightnessEnabled(c));
        b.switchGestureVolume.setOnCheckedChangeListener((v, c) -> prefs.setGestureVolumeEnabled(c));
        b.switchGestureSeek.setOnCheckedChangeListener((v, c) -> prefs.setGestureSeekEnabled(c));
        b.switchGestureDoubleTap.setOnCheckedChangeListener((v, c) -> prefs.setGestureDoubleTapEnabled(c));
        b.switchGesturePinch.setOnCheckedChangeListener((v, c) -> prefs.setGesturePinchZoomEnabled(c));
        b.switchAutoResume.setOnCheckedChangeListener((v, c) -> prefs.setAutoResumeVideo(c));
        b.btnDoubleTapSeconds.setOnClickListener(v -> {
            final String[] labels = {"5s", "10s", "15s", "30s"}; final int[] vals = {5, 10, 15, 30};
            new MaterialAlertDialogBuilder(this).setTitle(R.string.pref_double_tap_seconds).setItems(labels, (d, idx) -> { prefs.setDoubleTapSeekSeconds(vals[idx]); b.btnDoubleTapSeconds.setText(getString(R.string.pref_double_tap_seconds_fmt, vals[idx])); }).show();
        });
    }
    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}
