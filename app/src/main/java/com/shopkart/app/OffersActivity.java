package com.shopkart.app;

import android.os.Bundle;
import android.widget.LinearLayout;

public class OffersActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offers);
        setupHeader(getString(R.string.offers));
        LinearLayout list = findViewById(R.id.offers);
        offer(list, R.drawable.ic_card, "Bank Offers", "10% off, max ₹1,000", Store.COUPONS[2]);
        offer(list, R.drawable.ic_person, "New User Offer", "Flat ₹200 off on first order", Store.COUPONS[1]);
        offer(list, R.drawable.ic_tag, "Coupon Zone", "₹1,299 off above ₹15,000", Store.COUPONS[0]);
        Ui.row(list, R.drawable.ic_orders, "Exchange Offer", "Get extra value on old devices",
                v -> Ui.info(this, "Exchange Offer", "Demo: exchange abhi available nahi hai."));
    }

    private void offer(LinearLayout list, int icon, String title, String subtitle, String coupon) {
        Ui.row(list, icon, title, subtitle, v -> {
            store.setString("coupon", coupon);
            toast(coupon + " applied ✓");
        });
    }
}
