package com.mediax.player.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.mediax.player.MediaXApplication;
import com.mediax.player.databinding.ActivitySplashBinding;
import com.mediax.player.ui.MainActivity;
import com.mediax.player.ui.onboarding.OnboardingActivity;

public class SplashActivity extends AppCompatActivity {

    private boolean keepSplash = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        splashScreen.setKeepOnScreenCondition(() -> keepSplash);

        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        MediaXApplication app = (MediaXApplication) getApplication();
        keepSplash = false;

        binding.splashContainer.setAlpha(0f);
        binding.splashContainer.animate().alpha(1f).setDuration(350L).start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent next = app.getPreferenceManager().isOnboardingCompleted()
                    ? new Intent(this, MainActivity.class)
                    : new Intent(this, OnboardingActivity.class);
            startActivity(next);
            finish();
        }, 700L);
    }
}
