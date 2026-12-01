package com.mediax.player.ui.splash;
import android.content.Intent;
import android.os.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import com.mediax.player.MediaXApplication;
import com.mediax.player.databinding.ActivitySplashBinding;
import com.mediax.player.ui.MainActivity;
import com.mediax.player.ui.onboarding.OnboardingActivity;
public class SplashActivity extends AppCompatActivity {
    private boolean keepSplash = true;
    @Override protected void onCreate(Bundle savedInstanceState) {
        SplashScreen ss = SplashScreen.installSplashScreen(this); ss.setKeepOnScreenCondition(() -> keepSplash);
        super.onCreate(savedInstanceState);
        ActivitySplashBinding b = ActivitySplashBinding.inflate(getLayoutInflater()); setContentView(b.getRoot());
        MediaXApplication app = (MediaXApplication) getApplication(); keepSplash = false;
        b.splashContainer.setAlpha(0f); b.splashContainer.animate().alpha(1f).setDuration(350L).start();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(app.getPreferenceManager().isOnboardingCompleted() ? new Intent(this, MainActivity.class) : new Intent(this, OnboardingActivity.class)); finish();
        }, 650L);
    }
}
