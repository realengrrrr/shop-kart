package com.shopkart.app;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public class ProductDetailActivity extends BaseActivity {
    private static final String[] COLOR_HEX = {"#2F6BFF", "#E6E3F0", "#C9B8E8", "#22212A"};
    private static final String[] COLOR_NAMES = {"Titanium Blue", "Silver", "Lavender", "Black"};
    private Product product;
    private int selectedColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        product = Catalog.byId(getIntent().getIntExtra("id", -1));
        if (product == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_product_detail);
        setupHeader(product.name);

        View root = findViewById(android.R.id.content);
        ((ImageView) findViewById(R.id.image)).setImageResource(product.image);
        Ui.text(root, R.id.name, product.name);
        Ui.text(root, R.id.spec, product.spec);
        Ui.text(root, R.id.rating, String.format(Locale.US, "★ %.1f (%,d Reviews)",
                product.rating, product.reviews));
        Ui.bindPrice(root, product);
        showFeatures();
        if (savedInstanceState != null) selectedColor = savedInstanceState.getInt("color");
        showColors();

        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            if (store.cart().containsKey(product.id)) {
                openTab(2);
            } else {
                store.addToCart(product.id);
                toast("✓ " + getString(R.string.add_to_cart));
                updateAddButton();
            }
        });
        findViewById(R.id.btnBuy).setOnClickListener(v -> {
            if (!store.cart().containsKey(product.id)) store.addToCart(product.id);
            startActivity(new Intent(this, CheckoutActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (product == null) return;
        updateHeart();
        updateAddButton();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("color", selectedColor);
    }

    private void updateAddButton() {
        ((Button) findViewById(R.id.btnAdd)).setText(store.cart().containsKey(product.id)
                ? R.string.go_to_cart : R.string.add_to_cart);
    }

    private void updateHeart() {
        int icon = store.wishlist().contains(product.id) ? R.drawable.ic_heart_filled : R.drawable.ic_heart;
        setHeaderAction(R.id.headerAction1, icon, R.string.wishlist, v -> {
            store.toggleWishlist(product.id);
            updateHeart();
        });
    }

    private void showFeatures() {
        String[] features = "Mobiles".equals(product.category)
                ? new String[]{"6.72\"\nFHD+", "6000\nmAh", "50 MP\nCamera", "5G\nReady"}
                : new String[]{"Free\nDelivery", "7 Day\nReturns", "1 Year\nWarranty", "Secure\nPayment"};
        LinearLayout box = findViewById(R.id.features);
        for (String f : features) {
            TextView view = new TextView(this);
            view.setText(f);
            view.setGravity(Gravity.CENTER);
            view.setTextSize(12);
            view.setTextColor(getColor(R.color.text));
            view.setBackgroundResource(R.drawable.bg_soft);
            view.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
            box.addView(view, lp);
        }
    }

    /** Colour picker sirf mobiles ke liye; baaki products ka ek hi rang. */
    private void showColors() {
        LinearLayout box = findViewById(R.id.colors);
        box.removeAllViews();
        boolean mobile = "Mobiles".equals(product.category);
        TextView label = findViewById(R.id.colorLabel);
        label.setText(getString(R.string.color) + ": " + (mobile ? COLOR_NAMES[selectedColor] : product.color));
        if (!mobile) return;
        for (int i = 0; i < COLOR_HEX.length; i++) {
            final int index = i;
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(Color.parseColor(COLOR_HEX[i]));
            circle.setStroke(Ui.dp(this, i == selectedColor ? 3 : 1),
                    getColor(i == selectedColor ? R.color.primary : R.color.stroke));
            View dot = new View(this);
            dot.setBackground(circle);
            dot.setContentDescription(COLOR_NAMES[i]);
            dot.setOnClickListener(v -> {
                selectedColor = index;
                showColors();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 36), Ui.dp(this, 36));
            lp.setMarginEnd(Ui.dp(this, 14));
            box.addView(dot, lp);
        }
    }
}
