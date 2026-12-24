package com.shopkart.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class OnboardingActivity extends BaseActivity {
    private static final String[] TITLES = {
            "Shop Smart,\nSave More", "Fast Delivery", "Secure Checkout", "Track Every Order"};
    private static final String[] SUBTITLES = {
            "Discover best deals, limited offers and top brands in one place.",
            "Free delivery on every order, right to your door.",
            "UPI, cards, net banking or cash on delivery.",
            "Know where your parcel is, from packing to delivery."};
    private static final int[] IMAGES = {
            R.drawable.art_onboarding, R.drawable.art_toy, R.drawable.art_watch, R.drawable.art_headphone};
    private int page;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);
        if (savedInstanceState != null) page = savedInstanceState.getInt("page");
        findViewById(R.id.btnSkip).setOnClickListener(v -> done());
        findViewById(R.id.btnNext).setOnClickListener(v -> {
            if (page == TITLES.length - 1) done();
            else {
                page++;
                show();
            }
        });
        show();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("page", page);
    }

    private void show() {
        View root = findViewById(android.R.id.content);
        Ui.text(root, R.id.title, TITLES[page]);
        Ui.text(root, R.id.subtitle, SUBTITLES[page]);
        ((ImageView) findViewById(R.id.art)).setImageResource(IMAGES[page]);
        ((Button) findViewById(R.id.btnNext)).setText(
                page == TITLES.length - 1 ? R.string.get_started : R.string.next);

        LinearLayout dots = findViewById(R.id.dots);
        dots.removeAllViews();
        for (int i = 0; i < TITLES.length; i++) {
            View dot = new View(this);
            dot.setBackgroundResource(i == page ? R.drawable.bg_dot_on : R.drawable.bg_dot_off);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    Ui.dp(this, i == page ? 22 : 8), Ui.dp(this, 8));
            lp.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
            dots.addView(dot, lp);
        }
    }

    private void done() {
        store.setBool("onboarded", true);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
