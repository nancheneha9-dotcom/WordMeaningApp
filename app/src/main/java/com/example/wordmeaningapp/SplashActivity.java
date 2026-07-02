package com.example.wordmeaningapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.wordmeaningapp.utils.MLKitTranslationManager;
import com.example.wordmeaningapp.utils.PreferenceManager;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3000; // 3 seconds


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PreferenceManager prefs = new PreferenceManager(this);
        AppCompatDelegate.setDefaultNightMode(
                prefs.isNightMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
        setContentView(R.layout.activity_splash);

        ImageView ivSplash = findViewById(R.id.ivSplash);

        // Gentle fade in animation for your image
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.splash_fade_in);
        ivSplash.startAnimation(fadeIn);

        // Pre-download German ML Kit model during splash
        MLKitTranslationManager.preDownloadGermanModel(
                new MLKitTranslationManager.ModelReadyCallback() {
                    @Override
                    public void onReady() {}

                    @Override
                    public void onFailure(String error) {}
                }
        );

        // Go to MainActivity after 3 seconds
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, SPLASH_DURATION);
    }

    @Override
    public void onBackPressed() {
        // Disable back button during splash
        super.onBackPressed();
    }
}