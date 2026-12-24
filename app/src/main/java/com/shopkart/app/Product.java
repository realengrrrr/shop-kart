package com.shopkart.app;

/** Ek product ka data. */
public class Product {
    public final int id;
    public final String name, brand, category, spec, color;
    public final int price, mrp, image, reviews;
    public final float rating;

    public Product(int id, String name, String brand, String category, String spec, String color,
                   int price, int mrp, float rating, int reviews, int image) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.category = category;
        this.spec = spec;
        this.color = color;
        this.price = price;
        this.mrp = mrp;
        this.rating = rating;
        this.reviews = reviews;
        this.image = image;
    }

    public int discountPercent() {
        return mrp <= price ? 0 : Math.round((mrp - price) * 100f / mrp);
    }
}
