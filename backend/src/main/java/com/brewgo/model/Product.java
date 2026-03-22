package com.brewgo.model;

public class Product {
    private int id;
    private int categoryId;
    private String name;
    private String description;
    private double price;
    private String imageUrl;
    private boolean available;   // derived: stockQty > 0
    private int stockQty;        // from inventory JOIN

    public Product() {}

    public int getId() { return id; }
    public int getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public boolean isAvailable() { return available; }
    public int getStockQty() { return stockQty; }

    public void setId(int id) { this.id = id; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(double price) { this.price = price; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }
}
