package com.shopkart.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Saara local data (cart, wishlist, orders, settings) SharedPreferences mein. */
public class Store {
    public static final String[] COUPONS = {"SHOPKART1299", "NEW200", "BANK10"};
    public static final String[] COUPON_INFO = {
            "SHOPKART1299: ₹1,299 off above ₹15,000",
            "NEW200: ₹200 off on first order",
            "BANK10: 10% off (max ₹1,000)"
    };
    private static final int MAX_QTY = 10;

    private final SharedPreferences prefs;

    public Store(Context context) {
        prefs = context.getSharedPreferences("shopkart", Context.MODE_PRIVATE);
    }

    // ---------- Generic ----------
    public boolean getBool(String key, boolean fallback) {
        return prefs.getBoolean(key, fallback);
    }

    public void setBool(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    public String getString(String key, String fallback) {
        return prefs.getString(key, fallback);
    }

    public void setString(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }

    // ---------- Session ----------
    public void login(String name, String contact) {
        setString("name", name);
        setString("contact", contact);
        setBool("logged_in", true);
        seedDemoData();
    }

    public void logout() {
        setBool("logged_in", false);
    }

    /** Pehli baar demo cart, wishlist aur ek order daalta hai. */
    private void seedDemoData() {
        if (getBool("seeded", false)) return;
        addToCart(1);
        addToCart(5);
        toggleWishlist(2);
        toggleWishlist(5);
        toggleWishlist(6);
        List<Integer> ids = new ArrayList<>();
        ids.add(1);
        saveOrder(ids, 14999, System.currentTimeMillis() - 90_000L);
        setBool("seeded", true);
    }

    // ---------- Cart ----------
    public Map<Integer, Integer> cart() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (String entry : getString("cart", "").split(",")) {
            String[] parts = entry.split(":");
            if (parts.length != 2) continue;
            try {
                int id = Integer.parseInt(parts[0]);
                if (Catalog.byId(id) != null) map.put(id, Integer.parseInt(parts[1]));
            } catch (NumberFormatException ignored) {
                // Kharab entry ko chhod do
            }
        }
        return map;
    }

    private void saveCart(Map<Integer, Integer> map) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<Integer, Integer> e : map.entrySet()) {
            out.append(e.getKey()).append(':').append(e.getValue()).append(',');
        }
        setString("cart", out.toString());
    }

    public void addToCart(int id) {
        Map<Integer, Integer> map = cart();
        Integer old = map.get(id);
        map.put(id, Math.min(MAX_QTY, old == null ? 1 : old + 1));
        saveCart(map);
    }

    public void setQuantity(int id, int quantity) {
        Map<Integer, Integer> map = cart();
        if (quantity <= 0) map.remove(id);
        else map.put(id, Math.min(MAX_QTY, quantity));
        saveCart(map);
    }

    public void clearCart() {
        setString("cart", "");
    }

    public int itemTotal() {
        int total = 0;
        for (Map.Entry<Integer, Integer> e : cart().entrySet()) {
            total += Catalog.byId(e.getKey()).price * e.getValue();
        }
        return total;
    }

    public String coupon() {
        return getString("coupon", COUPONS[0]);
    }

    public int discount() {
        return discountFor(coupon(), itemTotal(), orders().isEmpty());
    }

    /** Coupon rule: pure function, isliye test karna aasaan hai. */
    static int discountFor(String coupon, int total, boolean firstOrder) {
        if (COUPONS[0].equals(coupon)) return total >= 15000 ? 1299 : 0;
        if (COUPONS[1].equals(coupon)) return firstOrder && total >= 200 ? 200 : 0;
        if (COUPONS[2].equals(coupon)) return Math.min(1000, total / 10);
        return 0;
    }

    public int payable() {
        return itemTotal() - discount();
    }

    // ---------- Wishlist ----------
    public List<Integer> wishlist() {
        List<Integer> list = new ArrayList<>();
        for (String s : getString("wishlist", "").split(",")) {
            try {
                int id = Integer.parseInt(s);
                if (Catalog.byId(id) != null) list.add(id);
            } catch (NumberFormatException ignored) {
                // Khaali string
            }
        }
        return list;
    }

    public boolean toggleWishlist(int id) {
        List<Integer> list = wishlist();
        boolean added = !list.remove(Integer.valueOf(id));
        if (added) list.add(id);
        StringBuilder out = new StringBuilder();
        for (int i : list) out.append(i).append(',');
        setString("wishlist", out.toString());
        return added;
    }

    // ---------- Orders ----------
    public static class Order {
        public long time;
        public int total;
        public boolean cancelled;
        public final List<Integer> items = new ArrayList<>();

        /** 0 = Placed ... 4 = Delivered. Demo: har minute ek step. */
        public int step(long now) {
            return (int) Math.max(0, Math.min(4, (now - time) / 60_000L));
        }
    }

    public List<Order> orders() {
        List<Order> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(getString("orders", "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                Order order = new Order();
                order.time = o.getLong("time");
                order.total = o.getInt("total");
                order.cancelled = o.optBoolean("cancelled", false);
                JSONArray items = o.getJSONArray("items");
                for (int j = 0; j < items.length(); j++) order.items.add(items.getInt(j));
                list.add(order);
            }
        } catch (JSONException e) {
            list.clear();
        }
        return list;
    }

    private void writeOrders(List<Order> list) {
        try {
            JSONArray array = new JSONArray();
            for (Order order : list) {
                JSONObject o = new JSONObject();
                o.put("time", order.time);
                o.put("total", order.total);
                o.put("cancelled", order.cancelled);
                JSONArray items = new JSONArray();
                for (int id : order.items) items.put(id);
                o.put("items", items);
                array.put(o);
            }
            setString("orders", array.toString());
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    private void saveOrder(List<Integer> items, int total, long time) {
        List<Order> list = orders();
        Order order = new Order();
        order.time = time;
        order.total = total;
        order.items.addAll(items);
        list.add(0, order);
        writeOrders(list);
    }

    public void placeOrder() {
        saveOrder(new ArrayList<>(cart().keySet()), payable(), System.currentTimeMillis());
        clearCart();
    }

    public void cancelOrder(long time) {
        List<Order> list = orders();
        for (Order o : list) {
            if (o.time == time) o.cancelled = true;
        }
        writeOrders(list);
    }
}
