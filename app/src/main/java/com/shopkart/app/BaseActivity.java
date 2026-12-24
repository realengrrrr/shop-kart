package com.shopkart.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/** Sab screens ka base: dark mode, language aur common helpers. */
public abstract class BaseActivity extends Activity {
    protected Store store;
    private String appliedLook;

    @Override
    protected void attachBaseContext(Context base) {
        Store s = new Store(base);
        Configuration config = new Configuration(base.getResources().getConfiguration());
        int night = s.getBool("dark", false) ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | night;
        config.setLocale(Locale.forLanguageTag(s.getString("lang", "en")));
        super.attachBaseContext(base.createConfigurationContext(config));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);
        appliedLook = look();
        if (store.getBool("data_saver", false)) {
            getWindow().setWindowAnimations(0);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Settings badalne par purani screens bhi update hon
        if (!look().equals(appliedLook)) recreate();
    }

    private String look() {
        return store.getBool("dark", false) + store.getString("lang", "en");
    }

    protected void setupHeader(String title) {
        ((TextView) findViewById(R.id.headerTitle)).setText(title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    protected void setHeaderAction(int viewId, int icon, int description, View.OnClickListener listener) {
        ImageView view = findViewById(viewId);
        view.setImageResource(icon);
        view.setContentDescription(getString(description));
        view.setVisibility(View.VISIBLE);
        view.setOnClickListener(listener);
    }

    public void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    public void openProduct(int id) {
        startActivity(new Intent(this, ProductDetailActivity.class).putExtra("id", id));
    }

    public void openList(String category, String query) {
        startActivity(new Intent(this, ProductListActivity.class)
                .putExtra("category", category)
                .putExtra("query", query));
    }

    public void openTab(int tab) {
        startActivity(new Intent(this, MainActivity.class)
                .putExtra("tab", tab)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
    }
}
