package com.shopkart.app;

import android.os.Bundle;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.List;

public class WishlistActivity extends BaseActivity {
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);
        setupHeader(getString(R.string.wishlist));
        setHeaderAction(R.id.headerAction1, R.drawable.ic_cart, R.string.cart, v -> openTab(2));
        adapter = new ProductAdapter(this, store, this::refresh);
        ListView list = findViewById(R.id.list);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.empty));
        list.setOnItemClickListener((parent, view, position, id) -> openProduct(adapter.getItem(position).id));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Product> products = new ArrayList<>();
        for (int id : store.wishlist()) products.add(Catalog.byId(id));
        adapter.submit(products);
        setupHeader(getString(R.string.wishlist) + " (" + products.size() + ")");
    }
}
