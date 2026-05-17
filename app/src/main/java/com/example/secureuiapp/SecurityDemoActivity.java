package com.example.secureuiapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SecurityDemoActivity extends AppCompatActivity {

    private TextView tvSecurityStatus;
    private SwitchMaterial switchSecureFlag;
    private TextView tvSensitiveData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_demo);

        tvSecurityStatus = findViewById(R.id.tvSecurityStatus);
        switchSecureFlag = findViewById(R.id.switchSecureFlag);
        Button btnCheckOverlays = findViewById(R.id.btnCheckOverlays);
        Button btnSimulateTalkback = findViewById(R.id.btnSimulateTalkback);
        Button btnOpenSettings = findViewById(R.id.btnOpenSettings);
        tvSensitiveData = findViewById(R.id.tvSensitiveData);
        Button btnBack = findViewById(R.id.btnBack);

        switchSecureFlag.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                getWindow().setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE
                );
                tvSecurityStatus.setText("FLAG_SECURE activé - Les captures d'écran sont bloquées");
            } else {
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                tvSecurityStatus.setText("FLAG_SECURE désactivé - Les captures d'écran sont autorisées");
            }
        });

        btnCheckOverlays.setOnClickListener(v -> checkForOverlayPermission());

        btnSimulateTalkback.setOnClickListener(v -> simulateTalkbackFocus());

        btnOpenSettings.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> finish());

        updateSecurityStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSecurityStatus();
    }

    private void updateSecurityStatus() {
        boolean hasSecureFlag = (getWindow().getAttributes().flags
                & WindowManager.LayoutParams.FLAG_SECURE) != 0;
        switchSecureFlag.setChecked(hasSecureFlag);
        tvSecurityStatus.setText(hasSecureFlag ?
                "FLAG_SECURE activé - Les captures d'écran sont bloquées" :
                "FLAG_SECURE désactivé - Les captures d'écran sont autorisées");
    }

    private boolean checkForOverlayPermission() {
        if (Settings.canDrawOverlays(this)) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Risque de sécurité détecté")
                    .setMessage("Une application peut dessiner par-dessus cet écran, ce qui représente un risque de TapJacking. Voulez-vous désactiver cette permission dans les paramètres?")
                    .setPositiveButton("Ouvrir les paramètres", (dialog, which) -> {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + getPackageName()));
                        startActivity(intent);
                    })
                    .setNegativeButton("Ignorer", null)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
            return true;
        } else {
            Toast.makeText(this, "Aucun risque d'overlay détecté", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void simulateTalkbackFocus() {
        tvSensitiveData.requestFocus();

        String originalText = tvSensitiveData.getText().toString();
        tvSensitiveData.setText("Données masquées pour la protection contre TalkBack");

        Toast.makeText(this,
                "TalkBack pourrait lire les données sensibles. Nous les masquons temporairement.",
                Toast.LENGTH_LONG).show();

        tvSensitiveData.postDelayed(() -> {
            tvSensitiveData.setText(originalText);
            Toast.makeText(SecurityDemoActivity.this,
                    "Données restaurées après la lecture par TalkBack",
                    Toast.LENGTH_SHORT).show();
        }, 5000);
    }
}
