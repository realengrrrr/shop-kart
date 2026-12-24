package com.shopkart.app;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Chhote UI helpers jo kai screens use karti hain. */
public final class Ui {
    private Ui() {
    }

    /** Indian format: 123456 -> ₹1,23,456 */
    public static String money(int amount) {
        String digits = String.valueOf(Math.abs(amount));
        if (digits.length() > 3) {
            String head = digits.substring(0, digits.length() - 3);
            String tail = digits.substring(digits.length() - 3);
            digits = head.replaceAll("(\\d)(?=(\\d\\d)+$)", "$1,") + "," + tail;
        }
        return (amount < 0 ? "−₹" : "₹") + digits;
    }

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static void text(View root, int id, CharSequence value) {
        ((TextView) root.findViewById(id)).setText(value);
    }

    public static void bindPrice(View root, Product p) {
        text(root, R.id.price, money(p.price));
        TextView mrp = root.findViewById(R.id.mrp);
        mrp.setText(money(p.mrp));
        mrp.setPaintFlags(mrp.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        text(root, R.id.off, p.discountPercent() + "% OFF");
    }

    /** item_row.xml se ek list row banata hai. */
    public static View row(ViewGroup parent, int icon, CharSequence title, CharSequence subtitle,
                           View.OnClickListener listener) {
        View row = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        ImageView image = row.findViewById(R.id.icon);
        image.setImageResource(icon);
        text(row, R.id.rowTitle, title);
        if (subtitle != null) {
            text(row, R.id.rowSub, subtitle);
            row.findViewById(R.id.rowSub).setVisibility(View.VISIBLE);
        }
        row.setOnClickListener(listener);
        parent.addView(row);
        return row;
    }

    /** "Item Total ........ ₹100" jaisi price line. */
    private static void line(LinearLayout parent, CharSequence label, CharSequence value,
                             int color, boolean bold) {
        Context c = parent.getContext();
        LinearLayout row = new LinearLayout(c);
        row.setPadding(0, dp(c, 6), 0, 0);
        TextView left = new TextView(c);
        left.setText(label);
        TextView right = new TextView(c);
        right.setText(value);
        left.setTextColor(c.getColor(R.color.text));
        right.setTextColor(c.getColor(color));
        if (bold) {
            left.setTextSize(16);
            right.setTextSize(16);
            left.setTypeface(null, android.graphics.Typeface.BOLD);
            right.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(right);
        parent.addView(row);
    }

    public static void priceDetails(LinearLayout parent, Store store) {
        Context c = parent.getContext();
        parent.removeAllViews();
        line(parent, c.getString(R.string.item_total), money(store.itemTotal()), R.color.text, false);
        line(parent, c.getString(R.string.delivery), c.getString(R.string.free), R.color.success, false);
        line(parent, c.getString(R.string.discount), money(-store.discount()), R.color.success, false);
        line(parent, c.getString(R.string.total), money(store.payable()), R.color.text, true);
    }

    public static void info(Context context, CharSequence title, CharSequence message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
