package com.shopkart.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;

public class CheckoutActivity extends BaseActivity {
    static final String DEFAULT_ADDRESS =
            "Akshay Kumar Srivastav\nH.N. 123, Sector 15,\nNoida, Uttar Pradesh – 201301";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        setupHeader(getString(R.string.checkout));
        showAddress();
        ((RadioGroup) findViewById(R.id.payments)).check(R.id.pay_upi);
        findViewById(R.id.btnChange).setOnClickListener(v -> editAddress(this, store, this::showAddress));
        findViewById(R.id.btnPay).setOnClickListener(v -> pay());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (store.cart().isEmpty()) {
            finish();
            return;
        }
        Ui.priceDetails(findViewById(R.id.price), store);
        ((Button) findViewById(R.id.btnPay)).setText("\uD83D\uDD12  Pay " + Ui.money(store.payable()));
    }

    private void showAddress() {
        Ui.text(findViewById(android.R.id.content), R.id.address, store.getString("address", DEFAULT_ADDRESS));
    }

    private void pay() {
        if (store.cart().isEmpty()) return;
        String amount = Ui.money(store.payable());
        store.placeOrder();
        startActivity(new Intent(this, OrderSuccessActivity.class).putExtra("amount", amount));
        finish();
    }

    /** Address dialog: Checkout aur Profile dono use karte hain. */
    static void editAddress(Activity activity, Store store, Runnable onSaved) {
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(3);
        input.setText(store.getString("address", DEFAULT_ADDRESS));
        new AlertDialog.Builder(activity)
                .setTitle(R.string.address)
                .setView(input)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    if (value.length() < 10) return;
                    store.setString("address", value);
                    if (onSaved != null) onSaved.run();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
