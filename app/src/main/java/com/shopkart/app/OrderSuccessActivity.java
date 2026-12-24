package com.shopkart.app;

import android.os.Bundle;

public class OrderSuccessActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_success);
        Ui.text(findViewById(android.R.id.content), R.id.info,
                getIntent().getStringExtra("amount") + "\n" + getString(R.string.demo_payment));
        findViewById(R.id.btnTrack).setOnClickListener(v -> {
            openTab(3);
            finish();
        });
        findViewById(R.id.btnContinue).setOnClickListener(v -> {
            openTab(0);
            finish();
        });
    }
}
