package com.shopkart.app;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Bottom navigation: Home, Categories, Cart, Orders, Profile. */
public class MainActivity extends BaseActivity {
    private static final int HOME = 0, CATEGORIES = 1, CART = 2, ORDERS = 3, PROFILE = 4;
    private static final int VOICE_REQUEST = 10;

    private int tab = HOME;
    private boolean showCompleted;
    private FrameLayout container;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (tab == ORDERS) showOrders();
            handler.postDelayed(this, 15_000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        container = findViewById(R.id.container);
        tab = savedInstanceState != null ? savedInstanceState.getInt("tab")
                : getIntent().getIntExtra("tab", HOME);
        int[] nav = {R.id.nav0, R.id.nav1, R.id.nav2, R.id.nav3, R.id.nav4};
        for (int i = 0; i < nav.length; i++) {
            final int index = i;
            findViewById(nav[i]).setOnClickListener(v -> select(index));
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        tab = intent.getIntExtra("tab", tab);
    }

    @Override
    protected void onResume() {
        super.onResume();
        select(tab);
        handler.postDelayed(ticker, 15_000L);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(ticker);
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab", tab);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (tab != HOME) select(HOME);
        else super.onBackPressed();
    }

    private void select(int index) {
        tab = index;
        int[] icons = {R.id.navIcon0, R.id.navIcon1, R.id.navIcon2, R.id.navIcon3, R.id.navIcon4};
        int[] labels = {R.id.navText0, R.id.navText1, R.id.navText2, R.id.navText3, R.id.navText4};
        for (int i = 0; i < icons.length; i++) {
            ((ImageView) findViewById(icons[i])).setAlpha(i == index ? 1f : 0.4f);
            ((TextView) findViewById(labels[i])).setTextColor(
                    getColor(i == index ? R.color.primary : R.color.text_muted));
        }
        if (index == HOME) showHome();
        else if (index == CATEGORIES) showCategories();
        else if (index == CART) showCart();
        else if (index == ORDERS) showOrders();
        else showProfile();
    }

    private View page(int layout) {
        View view = LayoutInflater.from(this).inflate(layout, container, false);
        container.removeAllViews();
        container.addView(view);
        return view;
    }

    // ---------- Home ----------
    private void showHome() {
        View root = page(R.layout.tab_home);
        String first = store.getString("name", "Akshay").split(" ")[0];
        Ui.text(root, R.id.greeting, "Hi, " + first + " \uD83D\uDC4B");
        root.findViewById(R.id.btnBell).setOnClickListener(v -> Ui.info(this,
                getString(R.string.notifications),
                store.getBool("notifications", true)
                        ? "• Mega Sale: up to 70% OFF\n• Coupon SHOPKART1299 available"
                        : "Notifications band hain. Settings mein chalu karein."));

        EditText search = root.findViewById(R.id.search);
        search.setOnEditorActionListener((v, action, event) -> {
            boolean enter = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (action != EditorInfo.IME_ACTION_SEARCH && !enter) return false;
            String q = search.getText().toString().trim();
            if (!q.isEmpty()) openList(null, q);
            return true;
        });
        root.findViewById(R.id.btnMic).setOnClickListener(v -> voiceSearch());
        root.findViewById(R.id.banner).setOnClickListener(v ->
                startActivity(new Intent(this, OffersActivity.class)));
        root.findViewById(R.id.btnViewAll).setOnClickListener(v -> openList(null, null));

        LinearLayout chips = root.findViewById(R.id.chips);
        for (int i = 0; i < 5; i++) {
            String category = Catalog.CATEGORIES[i];
            addChip(chips, Catalog.CATEGORY_ICONS[i], category.split(" ")[0], v -> openList(category, null));
        }
        addChip(chips, R.drawable.art_more, "More", v -> select(CATEGORIES));

        LinearLayout deals = root.findViewById(R.id.deals);
        for (int id : new int[]{1, 5, 6, 2, 9}) {
            Product p = Catalog.byId(id);
            View card = LayoutInflater.from(this).inflate(R.layout.item_deal, deals, false);
            ((ImageView) card.findViewById(R.id.image)).setImageResource(p.image);
            Ui.text(card, R.id.name, p.name);
            Ui.bindPrice(card, p);
            card.setOnClickListener(v -> openProduct(p.id));
            deals.addView(card);
        }

        LinearLayout recommended = root.findViewById(R.id.recommended);
        ProductAdapter adapter = new ProductAdapter(this, store, () -> {
        });
        List<Product> picks = new ArrayList<>();
        for (int id : new int[]{3, 7, 14}) picks.add(Catalog.byId(id));
        adapter.submit(picks);
        fillRecommended(recommended, adapter);
    }

    private void fillRecommended(LinearLayout parent, ProductAdapter adapter) {
        parent.removeAllViews();
        for (int i = 0; i < adapter.getCount(); i++) {
            Product p = adapter.getItem(i);
            View row = adapter.getView(i, null, parent);
            row.setOnClickListener(v -> openProduct(p.id));
            View heart = row.findViewById(R.id.heart);
            heart.setOnClickListener(v -> {
                store.toggleWishlist(p.id);
                fillRecommended(parent, adapter);
            });
            parent.addView(row);
        }
    }

    private void addChip(LinearLayout parent, int image, String label, View.OnClickListener listener) {
        View chip = LayoutInflater.from(this).inflate(R.layout.item_chip, parent, false);
        ((ImageView) chip.findViewById(R.id.image)).setImageResource(image);
        Ui.text(chip, R.id.name, label);
        chip.setOnClickListener(listener);
        parent.addView(chip);
    }

    @SuppressWarnings("deprecation")
    private void voiceSearch() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        try {
            startActivityForResult(intent, VOICE_REQUEST);
        } catch (ActivityNotFoundException e) {
            toast("Is phone par voice search available nahi hai");
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != VOICE_REQUEST || resultCode != RESULT_OK || data == null) return;
        ArrayList<String> words = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (words != null && !words.isEmpty()) openList(null, words.get(0));
    }

    // ---------- Categories ----------
    private void showCategories() {
        View root = page(R.layout.tab_categories);
        LinearLayout grid = root.findViewById(R.id.grid);
        LinearLayout row = null;
        int count = Catalog.CATEGORIES.length;
        for (int i = 0; i <= count; i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                grid.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            View card = LayoutInflater.from(this).inflate(R.layout.item_category, row, false);
            String category = i < count ? Catalog.CATEGORIES[i] : null;
            ((ImageView) card.findViewById(R.id.image)).setImageResource(
                    i < count ? Catalog.CATEGORY_ICONS[i] : R.drawable.art_more);
            Ui.text(card, R.id.name, i < count ? category : "All Products");
            card.setOnClickListener(v -> openList(category, null));
            row.addView(card);
        }
    }

    // ---------- Cart ----------
    private void showCart() {
        View root = page(R.layout.tab_cart);
        Map<Integer, Integer> cart = store.cart();
        Ui.text(root, R.id.cartTitle, getString(R.string.my_cart) + " (" + cart.size() + ")");
        boolean empty = cart.isEmpty();
        root.findViewById(R.id.emptyView).setVisibility(empty ? View.VISIBLE : View.GONE);
        root.findViewById(R.id.fullView).setVisibility(empty ? View.GONE : View.VISIBLE);
        root.findViewById(R.id.btnShop).setOnClickListener(v -> select(HOME));
        if (empty) return;

        LinearLayout items = root.findViewById(R.id.items);
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product p = Catalog.byId(entry.getKey());
            int qty = entry.getValue();
            View row = LayoutInflater.from(this).inflate(R.layout.item_cart, items, false);
            ((ImageView) row.findViewById(R.id.image)).setImageResource(p.image);
            Ui.text(row, R.id.name, p.name);
            Ui.text(row, R.id.spec, p.spec);
            Ui.text(row, R.id.price, Ui.money(p.price * qty));
            Ui.text(row, R.id.qty, String.valueOf(qty));
            row.setOnClickListener(v -> openProduct(p.id));
            row.findViewById(R.id.plus).setOnClickListener(v -> changeQty(p.id, qty + 1));
            row.findViewById(R.id.minus).setOnClickListener(v -> changeQty(p.id, Math.max(1, qty - 1)));
            row.findViewById(R.id.remove).setOnClickListener(v -> changeQty(p.id, 0));
            items.addView(row);
        }
        TextView coupon = root.findViewById(R.id.btnCoupon);
        coupon.setText(getString(R.string.coupons) + "  (" + store.coupon() + ")  ›");
        coupon.setOnClickListener(v -> chooseCoupon());
        ((View) coupon.getParent()).setOnClickListener(v -> chooseCoupon());
        Ui.priceDetails(root.findViewById(R.id.price), store);
        Button checkout = root.findViewById(R.id.btnCheckout);
        checkout.setOnClickListener(v -> startActivity(new Intent(this, CheckoutActivity.class)));
    }

    private void changeQty(int id, int quantity) {
        store.setQuantity(id, quantity);
        showCart();
    }

    private void chooseCoupon() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.coupons)
                .setItems(Store.COUPON_INFO, (dialog, which) -> {
                    store.setString("coupon", Store.COUPONS[which]);
                    showCart();
                    if (store.discount() == 0) toast("Is coupon ki shart poori nahi hui");
                })
                .show();
    }

    // ---------- Orders ----------
    private void showOrders() {
        View old = container.getChildCount() > 0 ? container.getChildAt(0) : null;
        boolean refresh = old != null && old.findViewById(R.id.orders) != null;
        View root = refresh ? old : page(R.layout.tab_orders);
        Button ongoing = root.findViewById(R.id.btnOngoing);
        Button completed = root.findViewById(R.id.btnCompleted);
        styleToggle(ongoing, !showCompleted);
        styleToggle(completed, showCompleted);
        ongoing.setOnClickListener(v -> {
            showCompleted = false;
            showOrders();
        });
        completed.setOnClickListener(v -> {
            showCompleted = true;
            showOrders();
        });

        LinearLayout list = root.findViewById(R.id.orders);
        list.removeAllViews();
        long now = System.currentTimeMillis();
        for (Store.Order order : store.orders()) {
            boolean done = order.cancelled || order.step(now) == 4;
            if (done == showCompleted) addOrder(list, order, now);
        }
        root.findViewById(R.id.empty).setVisibility(list.getChildCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void styleToggle(Button button, boolean active) {
        button.setBackgroundResource(active ? R.drawable.bg_button : R.drawable.bg_button_outline);
        button.setTextColor(getColor(active ? R.color.white : R.color.primary));
    }

    private void addOrder(LinearLayout list, Store.Order order, long now) {
        if (order.items.isEmpty()) return;
        Product p = Catalog.byId(order.items.get(0));
        if (p == null) return;
        View card = LayoutInflater.from(this).inflate(R.layout.item_order, list, false);
        ((ImageView) card.findViewById(R.id.image)).setImageResource(p.image);
        int more = order.items.size() - 1;
        Ui.text(card, R.id.name, more > 0 ? p.name + " + " + more + " more" : p.name);
        Ui.text(card, R.id.meta, Ui.money(order.total) + (order.cancelled ? "  •  Cancelled" : ""));

        LinearLayout steps = card.findViewById(R.id.steps);
        String[] names = {"Order Placed", "Packed", "Shipped", "Out for Delivery", "Delivered"};
        SimpleDateFormat format = new SimpleDateFormat("d MMM, hh:mm a", Locale.ENGLISH);
        int current = order.step(now);
        for (int i = 0; i < names.length && !order.cancelled; i++) {
            boolean reached = i <= current;
            TextView step = new TextView(this);
            String when = (reached ? "" : "Expected ") + format.format(new Date(order.time + i * 60_000L));
            step.setText((reached ? "●  " : "○  ") + names[i] + "\n      " + when);
            step.setTextColor(getColor(reached ? R.color.success : R.color.text_muted));
            step.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            steps.addView(step);
        }

        View map = card.findViewById(R.id.btnMap);
        View cancel = card.findViewById(R.id.btnCancel);
        map.setVisibility(order.cancelled || current == 4 ? View.GONE : View.VISIBLE);
        cancel.setVisibility(order.cancelled || current >= 2 ? View.GONE : View.VISIBLE);
        map.setOnClickListener(v -> openMap());
        cancel.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage("Order cancel karna hai?")
                .setPositiveButton(R.string.cancel_order, (d, w) -> {
                    store.cancelOrder(order.time);
                    showOrders();
                })
                .setNegativeButton(R.string.cancel, null)
                .show());
        list.addView(card);
    }

    private void openMap() {
        Uri place = Uri.parse("geo:0,0?q=" + Uri.encode(store.getString("address", CheckoutActivity.DEFAULT_ADDRESS)));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, place));
        } catch (ActivityNotFoundException e) {
            toast("Map app nahi mili");
        }
    }

    // ---------- Profile ----------
    private void showProfile() {
        View root = page(R.layout.tab_profile);
        Ui.text(root, R.id.name, store.getString("name", "Akshay"));
        Ui.text(root, R.id.contact, store.getString("contact", ""));
        LinearLayout menu = root.findViewById(R.id.menu);
        Ui.row(menu, R.drawable.ic_orders, getString(R.string.my_orders), null, v -> select(ORDERS));
        Ui.row(menu, R.drawable.ic_heart, getString(R.string.wishlist), null,
                v -> startActivity(new Intent(this, WishlistActivity.class)));
        Ui.row(menu, R.drawable.ic_tag, getString(R.string.offers), null,
                v -> startActivity(new Intent(this, OffersActivity.class)));
        Ui.row(menu, R.drawable.ic_pin, getString(R.string.addresses), null,
                v -> CheckoutActivity.editAddress(this, store, null));
        Ui.row(menu, R.drawable.ic_card, getString(R.string.payment_methods), null, v -> Ui.info(this,
                getString(R.string.payment_methods), "UPI, Card, Net Banking, Wallet, Cash on Delivery"));
        Ui.row(menu, R.drawable.ic_gear, getString(R.string.settings), null,
                v -> startActivity(new Intent(this, SettingsActivity.class)));
        Ui.row(menu, R.drawable.ic_help, getString(R.string.help), null,
                v -> Ui.info(this, getString(R.string.help), "support@shopkart.example"));
        Ui.row(menu, R.drawable.ic_logout, getString(R.string.logout), null, v -> {
            store.logout();
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        });
    }
}
