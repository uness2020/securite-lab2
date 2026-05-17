package com.example.secureuiapp;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private MaterialButton btnLogin;
    private TextInputEditText etUsername, etPassword;
    private ImageView ivSettings;
    private TextView tvSensitiveInfo;
    private boolean isDarkModeEnabled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
        );

        setContentView(R.layout.activity_main);

        btnLogin = findViewById(R.id.btnLogin);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        ivSettings = findViewById(R.id.ivSettings);
        tvSensitiveInfo = findViewById(R.id.tvSensitiveInfo);

        checkForOverlayPermission();
        setupClickListeners();
        setupDemoButtons();
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> {
            if (checkForOverlayPermission()) {
                return;
            }

            animateButton(btnLogin);

            String username = etUsername.getText() != null ? etUsername.getText().toString() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Connexion en cours...", Toast.LENGTH_SHORT).show();
            }
        });

        ivSettings.setOnClickListener(v -> {
            isDarkModeEnabled = !isDarkModeEnabled;
            if (isDarkModeEnabled) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        tvSensitiveInfo.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                String originalText = tvSensitiveInfo.getText().toString();
                tvSensitiveInfo.setText("Information sensible masquée pour votre sécurité");

                tvSensitiveInfo.postDelayed(() -> {
                    tvSensitiveInfo.setText(originalText);
                }, 3000);
            }
        });
    }

    private void setupDemoButtons() {
        Button btnThemeDemo = findViewById(R.id.btnThemeDemo);
        Button btnAnimationDemo = findViewById(R.id.btnAnimationDemo);
        Button btnSecurityDemo = findViewById(R.id.btnSecurityDemo);

        btnThemeDemo.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ThemeTestActivity.class);
            startActivity(intent);
        });

        btnAnimationDemo.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AnimationDemoActivity.class);
            startActivity(intent);
        });

        btnSecurityDemo.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecurityDemoActivity.class);
            startActivity(intent);
        });
    }

    private boolean checkForOverlayPermission() {
        if (Settings.canDrawOverlays(this)) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Risque de sécurité détecté")
                    .setMessage("Une application peut dessiner par-dessus cet écran, ce qui représente un risque de sécurité. Veuillez désactiver cette permission dans les paramètres.")
                    .setPositiveButton("Comprendre", null)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
            return true;
        }
        return false;
    }

    private void animateButton(View button) {
        ValueAnimator scaleAnimator = ValueAnimator.ofFloat(1f, 1.1f, 1f);
        scaleAnimator.setDuration(300);
        scaleAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleAnimator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            button.setScaleX(value);
            button.setScaleY(value);
        });
        scaleAnimator.start();
    }
}
