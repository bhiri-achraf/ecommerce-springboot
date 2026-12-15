package com.shop.ecommerce.catalog.product.entity;

// stock of a product = the stock of its active SKUs added together
public enum StockLevel {
    OUT_OF_STOCK(0, 0),
    LOW_STOCK(1, 5),
    IN_STOCK(6, Integer.MAX_VALUE);

    private final int min;
    private final int max;

    StockLevel(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public int min() { return min; }

    public int max() { return max; }

    public static StockLevel of(int stock) {
        if (stock <= OUT_OF_STOCK.max) return OUT_OF_STOCK;
        if (stock <= LOW_STOCK.max) return LOW_STOCK;
        return IN_STOCK;
    }
}
