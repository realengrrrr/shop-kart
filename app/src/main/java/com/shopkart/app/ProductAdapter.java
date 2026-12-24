package com.shopkart.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** ViewHolder pattern: rows recycle hoti hain, isliye scrolling smooth rehti hai. */
public class ProductAdapter extends BaseAdapter {
    private final BaseActivity activity;
    private final Store store;
    private final Runnable onWishlistChange;
    private final List<Product> items = new ArrayList<>();

    public ProductAdapter(BaseActivity activity, Store store, Runnable onWishlistChange) {
        this.activity = activity;
        this.store = store;
        this.onWishlistChange = onWishlistChange;
    }

    public void submit(List<Product> products) {
        items.clear();
        items.addAll(products);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Product getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    private static class Holder {
        ImageView image, heart, addCart;
        TextView name, spec, rating;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        Holder h;
        if (view == null) {
            view = LayoutInflater.from(activity).inflate(R.layout.item_product, parent, false);
            h = new Holder();
            h.image = view.findViewById(R.id.image);
            h.heart = view.findViewById(R.id.heart);
            h.addCart = view.findViewById(R.id.addCart);
            h.name = view.findViewById(R.id.name);
            h.spec = view.findViewById(R.id.spec);
            h.rating = view.findViewById(R.id.rating);
            view.setTag(h);
        } else {
            h = (Holder) view.getTag();
        }

        Product p = getItem(position);
        h.image.setImageResource(p.image);
        h.name.setText(p.name);
        h.spec.setText(p.spec);
        h.rating.setText(String.format(Locale.US, "★ %.1f (%,d)", p.rating, p.reviews));
        Ui.bindPrice(view, p);
        h.heart.setImageResource(store.wishlist().contains(p.id)
                ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
        h.heart.setOnClickListener(v -> {
            store.toggleWishlist(p.id);
            notifyDataSetChanged();
            onWishlistChange.run();
        });
        h.addCart.setOnClickListener(v -> {
            store.addToCart(p.id);
            activity.toast(p.name + " ✓ " + activity.getString(R.string.cart));
        });
        return view;
    }
}
