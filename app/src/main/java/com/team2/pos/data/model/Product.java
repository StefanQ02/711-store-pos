package com.team2.pos.data.model;

/** Table: products */
public class Product {
    public long productId;
    public String barcode;
    public String name;
    public long categoryId;
    public double price;
    public double cost;
    public int stockQty;
    public int lowStockLevel;

    public Product() {}

    public Product(long productId, String barcode, String name, long categoryId,
                   double price, double cost, int stockQty, int lowStockLevel) {
        this.productId = productId;
        this.barcode = barcode;
        this.name = name;
        this.categoryId = categoryId;
        this.price = price;
        this.cost = cost;
        this.stockQty = stockQty;
        this.lowStockLevel = lowStockLevel;
    }

    public boolean isOutOfStock() {
        return stockQty <= 0;
    }

    public boolean isLowStock() {
        return stockQty > 0 && stockQty <= lowStockLevel;
    }
}
