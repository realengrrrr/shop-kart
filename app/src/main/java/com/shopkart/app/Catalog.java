package com.shopkart.app;

import java.util.ArrayList;
import java.util.List;

/** Offline demo catalogue. Real app mein yeh data server/API se aayega. */
public final class Catalog {
    public static final String[] CATEGORIES = {
            "Mobiles", "Electronics", "Fashion", "Home & Kitchen", "Beauty",
            "Sports", "Books", "Toys"
    };
    public static final int[] CATEGORY_ICONS = {
            R.drawable.art_phone_purple, R.drawable.art_tv, R.drawable.art_shirt, R.drawable.art_sofa,
            R.drawable.art_lipstick, R.drawable.art_bike, R.drawable.art_books, R.drawable.art_toy
    };

    private static final List<Product> ALL = new ArrayList<>();

    static {
        add(1, "iQOO Z10x 5G", "iQOO", "Mobiles", "8GB | 128GB", "Titanium Blue", 14999, 16999, 4.5f, 12478, R.drawable.art_phone_purple);
        add(2, "Nothing Phone (2a)", "Nothing", "Mobiles", "8GB | 256GB", "Black", 23999, 27999, 4.4f, 8700, R.drawable.art_phone_black);
        add(3, "Samsung Galaxy A35", "Samsung", "Mobiles", "8GB | 128GB", "Ice Blue", 28999, 32999, 4.6f, 9100, R.drawable.art_phone_blue);
        add(4, "Redmi Note 14 Pro", "Redmi", "Mobiles", "8GB | 128GB", "Navy", 19999, 21999, 4.3f, 6500, R.drawable.art_phone_navy);
        add(5, "Noise Headphone", "Noise", "Electronics", "Bluetooth | 40H", "Black", 1299, 2499, 4.2f, 5300, R.drawable.art_headphone);
        add(6, "Smart Watch Pro", "Noise", "Electronics", "AMOLED | 7 days", "Black", 3499, 4999, 4.1f, 3100, R.drawable.art_watch);
        add(7, "Aspire Lite Laptop", "Acer", "Electronics", "16GB | 512GB SSD", "Silver", 42990, 55990, 4.3f, 2100, R.drawable.art_laptop);
        add(8, "Smart TV 43 inch", "Redmi", "Electronics", "4K Ultra HD", "Black", 24999, 34999, 4.4f, 4400, R.drawable.art_tv);
        add(9, "Cotton Casual Shirt", "Roadster", "Fashion", "Sizes S to XXL", "Blue", 699, 1399, 4.0f, 1800, R.drawable.art_shirt);
        add(10, "Summer Dress", "Zara", "Fashion", "Sizes XS to L", "Pink", 1499, 2299, 4.2f, 950, R.drawable.art_dress);
        add(11, "3 Seater Sofa", "Wakefit", "Home & Kitchen", "Fabric | Wooden legs", "Tan", 15999, 22999, 4.3f, 720, R.drawable.art_sofa);
        add(12, "Matte Lipstick", "Lakme", "Beauty", "Long lasting | 3.6g", "Rose", 349, 499, 4.1f, 6400, R.drawable.art_lipstick);
        add(13, "Mountain Bicycle", "Hero", "Sports", "21 Speed | 26T", "Red", 8999, 12999, 4.2f, 610, R.drawable.art_bike);
        add(14, "Programming Books Set", "Pearson", "Books", "Set of 3 | Paperback", "Multi", 899, 1350, 4.7f, 2300, R.drawable.art_books);
        add(15, "Building Blocks", "Funskool", "Toys", "120 pieces | Age 4+", "Multi", 599, 899, 4.5f, 1200, R.drawable.art_toy);
    }

    private Catalog() {
    }

    private static void add(int id, String name, String brand, String category, String spec, String color,
                            int price, int mrp, float rating, int reviews, int image) {
        ALL.add(new Product(id, name, brand, category, spec, color, price, mrp, rating, reviews, image));
    }

    public static List<Product> all() {
        return new ArrayList<>(ALL);
    }

    /** Null return hota hai agar id na mile. */
    public static Product byId(int id) {
        for (Product p : ALL) {
            if (p.id == id) return p;
        }
        return null;
    }
}
