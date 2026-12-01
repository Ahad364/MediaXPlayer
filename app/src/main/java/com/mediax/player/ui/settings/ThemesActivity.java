package com.mediax.player.ui.settings;
import android.os.*;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import com.mediax.player.MediaXApplication;
import com.mediax.player.R;
import com.mediax.player.adapter.ThemeAdapter;
import com.mediax.player.data.PreferenceManager;
import com.mediax.player.databinding.ActivityThemesBinding;
import com.mediax.player.theme.*;
import com.mediax.player.utils.ResponsiveUtils;
public class ThemesActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        PreferenceManager prefs = ((MediaXApplication) getApplication()).getPreferenceManager();
        ThemeManager.applyTheme(this, prefs); super.onCreate(savedInstanceState);
        ActivityThemesBinding b = ActivityThemesBinding.inflate(getLayoutInflater()); setContentView(b.getRoot()); setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); getSupportActionBar().setTitle(R.string.title_themes); }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            b.switchDynamicColor.setVisibility(View.VISIBLE); b.switchDynamicColor.setChecked(prefs.isDynamicColorEnabled());
            b.switchDynamicColor.setOnCheckedChangeListener((bv, c) -> { prefs.setDynamicColorEnabled(c); recreate(); });
        } else b.switchDynamicColor.setVisibility(View.GONE);
        b.rvThemes.setLayoutManager(new GridLayoutManager(this, ResponsiveUtils.calculateThemeGridSpan(this)));
        b.rvThemes.setAdapter(new ThemeAdapter(ThemeRegistry.getAllThemes(), prefs.getSelectedThemeId(), t -> { prefs.setSelectedThemeId(t.id); ThemeManager.applyAppNightMode(t.id); recreate(); }));
    }
    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}
