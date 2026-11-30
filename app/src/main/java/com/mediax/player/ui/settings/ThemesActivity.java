package com.mediax.player.ui.settings;
import android.os.*;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import com.mediax.player.*;
import com.mediax.player.adapter.ThemeAdapter;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.databinding.ActivityThemesBinding;
import com.mediax.player.theme.*;
import com.mediax.player.utils.ResponsiveUtils;
public class ThemesActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        PreferenceManager prefs = ((MediaXApplication) getApplication()).getPreferenceManager();
        ThemeManager.applyTheme(this, prefs);
        super.onCreate(savedInstanceState);
        ActivityThemesBinding binding = ActivityThemesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); getSupportActionBar().setTitle(R.string.title_themes); }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            binding.switchDynamicColor.setVisibility(View.VISIBLE);
            binding.switchDynamicColor.setChecked(prefs.isDynamicColorEnabled());
            binding.switchDynamicColor.setOnCheckedChangeListener((bv, c) -> { prefs.setDynamicColorEnabled(c); recreate(); });
        } else binding.switchDynamicColor.setVisibility(View.GONE);
        ThemeAdapter adapter = new ThemeAdapter(ThemeRegistry.getAllThemes(), prefs.getSelectedThemeId(), theme -> {
            prefs.setSelectedThemeId(theme.id); ThemeManager.applyAppNightMode(theme.id); recreate();
        });
        binding.rvThemes.setLayoutManager(new GridLayoutManager(this, ResponsiveUtils.calculateThemeGridSpan(this)));
        binding.rvThemes.setAdapter(adapter);
    }
    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}
