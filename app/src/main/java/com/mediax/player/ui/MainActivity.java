package com.mediax.player.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.databinding.ActivityMainBinding;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.viewmodel.MainViewModel;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MainViewModel mainViewModel;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    private String appliedThemeId;
    private boolean appliedDynamicColor;
    private boolean appliedPrivacyMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MediaXApplication app = (MediaXApplication) getApplication();
        PreferenceManager prefs = app.getPreferenceManager();
        appliedThemeId = prefs.getSelectedThemeId();
        appliedDynamicColor = prefs.isDynamicColorEnabled();
        appliedPrivacyMode = prefs.isPrivacyModeEnabled();
        ThemeManager.applyTheme(this, prefs);

        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.topAppBar);
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.topAppBar.setPadding(0, bars.top, 0, 0);
            binding.bottomNavigation.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);
        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (host != null) {
            navController = host.getNavController();
            appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.nav_home,
                    R.id.nav_video,
                    R.id.nav_music,
                    R.id.nav_folder,
                    R.id.nav_tools,
                    R.id.nav_settings
            ).build();
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        PreferenceManager prefs = ((MediaXApplication) getApplication()).getPreferenceManager();
        if (!prefs.getSelectedThemeId().equals(appliedThemeId)
                || prefs.isDynamicColorEnabled() != appliedDynamicColor) {
            recreate();
            return;
        }
        if (prefs.isPrivacyModeEnabled() != appliedPrivacyMode) {
            appliedPrivacyMode = prefs.isPrivacyModeEnabled();
            ThemeManager.applyPrivacyFlag(this, appliedPrivacyMode);
        }
        if (mainViewModel != null) {
            mainViewModel.refreshMediaSummary();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && appBarConfiguration != null
                && NavigationUI.navigateUp(navController, appBarConfiguration))
                || super.onSupportNavigateUp();
    }

    public void navigateToTab(int tabId) {
        if (binding != null) {
            binding.bottomNavigation.setSelectedItemId(tabId);
        }
    }
}
