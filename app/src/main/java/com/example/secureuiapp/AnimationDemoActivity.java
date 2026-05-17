package com.example.secureuiapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.secureuiapp.utils.AnimationUtils;
import com.google.android.material.card.MaterialCardView;

public class AnimationDemoActivity extends AppCompatActivity {

    private Button btnPulse, btnBounce, btnFadeIn, btnEnter;
    private MaterialCardView demoCard;
    private View[] animatedViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animation_demo);

        btnPulse = findViewById(R.id.btnPulse);
        btnBounce = findViewById(R.id.btnBounce);
        btnFadeIn = findViewById(R.id.btnFadeIn);
        btnEnter = findViewById(R.id.btnEnter);
        demoCard = findViewById(R.id.demoCard);
        Button btnBack = findViewById(R.id.btnBack);

        demoCard.setVisibility(View.INVISIBLE);

        animatedViews = new View[]{
                findViewById(R.id.tvAnimationTitle),
                btnPulse,
                btnBounce,
                btnFadeIn,
                btnEnter
        };

        animateEntrance();

        btnPulse.setOnClickListener(v -> {
            resetDemoCard();
            AnimationUtils.pulseAnimation(demoCard, 500);
        });

        btnBounce.setOnClickListener(v -> {
            resetDemoCard();
            AnimationUtils.bounceAnimation(demoCard);
        });

        btnFadeIn.setOnClickListener(v -> {
            demoCard.setVisibility(View.INVISIBLE);
            AnimationUtils.fadeInAnimation(demoCard, 0);
        });

        btnEnter.setOnClickListener(v -> {
            demoCard.setVisibility(View.INVISIBLE);
            AnimationUtils.enterAnimation(demoCard);
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void resetDemoCard() {
        demoCard.setVisibility(View.VISIBLE);
        demoCard.setAlpha(1f);
        demoCard.setScaleX(1f);
        demoCard.setScaleY(1f);
        demoCard.setTranslationY(0f);
    }

    private void animateEntrance() {
        for (int i = 0; i < animatedViews.length; i++) {
            AnimationUtils.fadeInAnimation(animatedViews[i], i * 100);
        }

        AnimationUtils.fadeInAnimation(demoCard, animatedViews.length * 100);
    }
}
