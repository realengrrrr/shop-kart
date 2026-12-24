package com.shopkart.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

/** Product listing: search, sort, price filter aur brand filter. */
public class ProductListActivity extends BaseActivity {
    private static final String[] SORTS = {"Popularity", "Price: Low to High", "Price: High to Low", "Rating"};
    private static final String[] FILTERS = {"All prices", "Under ₹1,000", "₹1,000 – ₹15,000", "Above ₹15,000"};

    private String category, query, brand;
    private int sort, filter;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);
        category = getIntent().getStringExtra("category");
        query = getIntent().getStringExtra("query");
        if (savedInstanceState != null) {
            sort = savedInstanceState.getInt("sort");
            filter = savedInstanceState.getInt("filter");
            brand = savedInstanceState.getString("brand");
        }
        setupHeader(query != null ? "“" + query + "”" : category != null ? category : "All Products");
        setHeaderAction(R.id.headerAction1, R.drawable.ic_cart, R.string.cart, v -> openTab(2));

        adapter = new ProductAdapter(this, store, () -> {
        });
        ListView list = findViewById(R.id.list);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.empty));
        list.setOnItemClickListener((parent, view, position, id) -> openProduct(adapter.getItem(position).id));

        findViewById(R.id.btnSort).setOnClickListener(v -> choose(R.string.sort, SORTS, i -> sort = i));
        findViewById(R.id.btnFilter).setOnClickListener(v -> choose(R.string.filter, FILTERS, i -> filter = i));
        findViewById(R.id.btnBrand).setOnClickListener(v -> {
            TreeSet<String> set = new TreeSet<>();
            for (Product p : base()) set.add(p.brand);
            List<String> options = new ArrayList<>(set);
            options.add(0, "All brands");
            choose(R.string.brand, options.toArray(new String[0]),
                    i -> brand = i == 0 ? null : options.get(i));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("sort", sort);
        out.putInt("filter", filter);
        out.putString("brand", brand);
    }

    private interface Choice {
        void pick(int index);
    }

    private void choose(int title, String[] options, Choice choice) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options, (dialog, which) -> {
                    choice.pick(which);
                    refresh();
                })
                .show();
    }

    /** Category + search ke baad ki list. */
    private List<Product> base() {
        List<Product> result = new ArrayList<>();
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT);
        for (Product p : Catalog.all()) {
            if (category != null && !category.equals(p.category)) continue;
            String text = (p.name + " " + p.brand + " " + p.category).toLowerCase(Locale.ROOT);
            if (text.contains(q)) result.add(p);
        }
        return result;
    }

    private void refresh() {
        List<Product> result = new ArrayList<>();
        for (Product p : base()) {
            if (brand != null && !brand.equals(p.brand)) continue;
            if (filter == 1 && p.price >= 1000) continue;
            if (filter == 2 && (p.price < 1000 || p.price > 15000)) continue;
            if (filter == 3 && p.price <= 15000) continue;
            result.add(p);
        }
        Comparator<Product> order = null;
        if (sort == 1) order = (a, b) -> Integer.compare(a.price, b.price);
        if (sort == 2) order = (a, b) -> Integer.compare(b.price, a.price);
        if (sort == 3) order = (a, b) -> Float.compare(b.rating, a.rating);
        if (order != null) result.sort(order);
        adapter.submit(result);
        ((Button) findViewById(R.id.btnBrand)).setText(brand != null ? brand : getString(R.string.brand));
    }
}
