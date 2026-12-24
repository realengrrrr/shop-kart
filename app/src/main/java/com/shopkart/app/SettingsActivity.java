package com.shopkart.app;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;

import java.io.File;
import java.util.Locale;

public class SettingsActivity extends BaseActivity {
    private LinearLayout rows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setupHeader(getString(R.string.settings));
        rows = findViewById(R.id.rows);
        build();
    }

    private void build() {
        rows.removeAllViews();
        toggle(R.drawable.ic_bell, R.string.notifications, 0, "notifications", true);
        toggle(R.drawable.ic_check, R.string.app_updates, 0, "updates", true);
        toggle(R.drawable.ic_grid, R.string.data_saver, R.string.data_saver_sub, "data_saver", false);
        toggle(R.drawable.ic_gear, R.string.dark_mode, 0, "dark", false);

        View cache = Ui.row(rows, R.drawable.ic_trash, getString(R.string.clear_cache), null, v -> {
            delete(getCacheDir(), false);
            toast("Cache saaf ho gaya");
            build();
        });
        Ui.text(cache, R.id.rowValue, String.format(Locale.US, "%.1f MB", size(getCacheDir()) / 1048576f));

        boolean english = "en".equals(store.getString("lang", "en"));
        View language = Ui.row(rows, R.drawable.ic_help, getString(R.string.language), null, v -> {
            store.setString("lang", english ? "hi-Latn" : "en");
            recreate();
        });
        Ui.text(language, R.id.rowValue, english ? "English ›" : "Hinglish ›");

        View about = Ui.row(rows, R.drawable.ic_help, getString(R.string.about), null,
                v -> Ui.info(this, getString(R.string.app_name), "Assignment 2: High-Performance E-Commerce App"));
        Ui.text(about, R.id.rowValue, "v1.0 ›");
    }

    private void toggle(int icon, int title, int subtitle, String key, boolean fallback) {
        View row = Ui.row(rows, icon, getString(title), subtitle == 0 ? null : getString(subtitle), null);
        Switch control = row.findViewById(R.id.rowSwitch);
        row.findViewById(R.id.rowValue).setVisibility(View.GONE);
        control.setVisibility(View.VISIBLE);
        control.setChecked(store.getBool(key, fallback));
        row.setOnClickListener(v -> control.toggle());
        control.setOnCheckedChangeListener((button, checked) -> {
            store.setBool(key, checked);
            if ("dark".equals(key)) recreate();
        });
    }

    private static long size(File file) {
        if (file == null) return 0;
        if (file.isFile()) return file.length();
        long total = 0;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) total += size(child);
        return total;
    }

    private static void delete(File file, boolean self) {
        if (file == null) return;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) delete(child, true);
        if (self && !file.delete()) file.deleteOnExit();
    }
}
