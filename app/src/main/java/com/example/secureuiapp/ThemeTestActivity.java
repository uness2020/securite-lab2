package com.example.secureuiapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class ThemeTestActivity extends AppCompatActivity {

    private SwitchMaterial switchTheme;
    private TextView tvThemeStatus;
    private MaterialCardView cardExample;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme_test);

        switchTheme = findViewById(R.id.switchTheme);
        tvThemeStatus = findViewById(R.id.tvThemeStatus);
        cardExample = findViewById(R.id.cardExample);
        Button btnBack = findViewById(R.id.btnBack);

        boolean isDarkMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES;
        switchTheme.setChecked(isDarkMode);
        updateThemeStatus(isDarkMode);

        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    public void onResume() {
        super.onResume();
        boolean isDarkMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES;
        updateThemeStatus(isDarkMode);
    }

    private void updateThemeStatus(boolean isDarkMode) {
        tvThemeStatus.setText(isDarkMode ? "Mode sombre activé" : "Mode clair activé");

        cardExample.setAlpha(0f);
        cardExample.animate()
                .alpha(1f)
                .setDuration(500)
                .start();
    }
}
