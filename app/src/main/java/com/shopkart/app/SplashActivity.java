package com.shopkart.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends BaseActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable next = () -> {
        Class<?> target = !store.getBool("onboarded", false) ? OnboardingActivity.class
                : store.getBool("logged_in", false) ? MainActivity.class : LoginActivity.class;
        startActivity(new Intent(this, target));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(next, 1500);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(next);
        super.onPause();
    }
}
