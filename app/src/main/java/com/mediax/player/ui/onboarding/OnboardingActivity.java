package com.mediax.player.ui.onboarding;
import android.content.Intent;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayoutMediator;
import com.mediax.player.*;
import com.mediax.player.adapter.OnboardingAdapter;
import com.mediax.player.databinding.ActivityOnboardingBinding;
import com.mediax.player.theme.ThemeManager;
import com.mediax.player.ui.MainActivity;
import com.mediax.player.utils.PermissionManager;
import java.util.*;
public class OnboardingActivity extends AppCompatActivity {
    private ActivityOnboardingBinding binding;
    private MediaXApplication app;
    private final ActivityResultLauncher<String[]> permLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), r -> finishOnboarding());
    @Override protected void onCreate(Bundle savedInstanceState) {
        app = (MediaXApplication) getApplication();
        ThemeManager.applyTheme(this, app.getPreferenceManager());
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        List<OnboardingAdapter.Page> pages = Arrays.asList(
            new OnboardingAdapter.Page(R.string.onboard_title_1, R.string.onboard_desc_1, R.drawable.ic_nav_video),
            new OnboardingAdapter.Page(R.string.onboard_title_2, R.string.onboard_desc_2, R.drawable.ic_nav_music),
            new OnboardingAdapter.Page(R.string.onboard_title_3, R.string.onboard_desc_3, R.drawable.ic_shield));
        binding.viewPager.setAdapter(new OnboardingAdapter(pages));
        new TabLayoutMediator(binding.tabIndicator, binding.viewPager, (t, p) -> {}).attach();
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int pos) { binding.btnNext.setText(pos == pages.size() - 1 ? R.string.action_get_started : R.string.action_next); }
        });
        binding.btnSkip.setOnClickListener(v -> finishOnboarding());
        binding.btnNext.setOnClickListener(v -> {
            int c = binding.viewPager.getCurrentItem();
            if (c < pages.size() - 1) binding.viewPager.setCurrentItem(c + 1, true);
            else if (!PermissionManager.hasAnyMediaPermission(this)) permLauncher.launch(PermissionManager.getRequiredMediaPermissions());
            else finishOnboarding();
        });
    }
    private void finishOnboarding() {
        app.getPreferenceManager().setOnboardingCompleted(true);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
