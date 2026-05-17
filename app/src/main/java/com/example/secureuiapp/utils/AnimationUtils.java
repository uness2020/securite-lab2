package com.example.secureuiapp.utils;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.BounceInterpolator;

public class AnimationUtils {

    public static void pulseAnimation(View view, long duration) {
        ValueAnimator scaleAnimator = ValueAnimator.ofFloat(1f, 1.1f, 1f);
        scaleAnimator.setDuration(duration);
        scaleAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleAnimator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            view.setScaleX(value);
            view.setScaleY(value);
        });
        scaleAnimator.start();
    }

    public static void bounceAnimation(View view) {
        ObjectAnimator bounceAnimator = ObjectAnimator.ofFloat(view, "translationY", 0, -30, 0);
        bounceAnimator.setDuration(700);
        bounceAnimator.setInterpolator(new BounceInterpolator());
        bounceAnimator.start();
    }

    public static void fadeInAnimation(View view, long delay) {
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);

        ObjectAnimator fadeAnimator = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
        fadeAnimator.setDuration(500);
        fadeAnimator.setStartDelay(delay);
        fadeAnimator.start();
    }

    public static void enterAnimation(View view) {
        view.setAlpha(0f);
        view.setScaleX(0.8f);
        view.setScaleY(0.8f);
        view.setVisibility(View.VISIBLE);

        AnimatorSet animatorSet = new AnimatorSet();

        ObjectAnimator fadeAnimator = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
        ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(view, "scaleX", 0.8f, 1f);
        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(view, "scaleY", 0.8f, 1f);

        animatorSet.playTogether(fadeAnimator, scaleXAnimator, scaleYAnimator);
        animatorSet.setDuration(500);
        animatorSet.setInterpolator(new AnticipateOvershootInterpolator());
        animatorSet.start();
    }
}
