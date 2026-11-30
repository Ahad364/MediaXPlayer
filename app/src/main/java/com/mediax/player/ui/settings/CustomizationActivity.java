package com.mediax.player.ui.settings;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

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

        binding.switchHomeStats.setOnCheckedChangeListener((b, checked) -> prefs.setShowHomeStats(checked));
        binding.switchHomeQuickActions.setOnCheckedChangeListener((b, checked) -> prefs.setShowHomeQuickActions(checked));
        binding.switchHomeRecent.setOnCheckedChangeListener((b, checked) -> prefs.setShowHomeRecent(checked));
        binding.switchGridView.setOnCheckedChangeListener((b, checked) -> prefs.setGridViewEnabled(checked));
        binding.switchPrivacyMode.setOnCheckedChangeListener((b, checked) -> {
            prefs.setPrivacyModeEnabled(checked);
            ThemeManager.applyPrivacyFlag(this, checked);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
