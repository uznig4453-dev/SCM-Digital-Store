package com.example.still.models;

import com.google.gson.annotations.SerializedName;

public class Product {
    private long id;
    private String name;
    private String description;
    private double price;

    @SerializedName("old_price")
    private Double oldPrice;

    private double rating;

    @SerializedName("reviews_count")
    private int reviewsCount;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("in_stock")
    private boolean inStock;

    @SerializedName("category_id")
    private long categoryId;

    @SerializedName("created_at")
    private String createdAt;

    // Конструкторы
    public Product() {}

    public Product(long id, String name, String description, double price,
                   Double oldPrice, double rating, int reviewsCount,
                   String imageUrl, boolean inStock, long categoryId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.oldPrice = oldPrice;
        this.rating = rating;
        this.reviewsCount = reviewsCount;
        this.imageUrl = imageUrl;
        this.inStock = inStock;
        this.categoryId = categoryId;
    }

    // Геттеры и сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public Double getOldPrice() { return oldPrice; }
    public void setOldPrice(Double oldPrice) { this.oldPrice = oldPrice; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewsCount() { return reviewsCount; }
    public void setReviewsCount(int reviewsCount) { this.reviewsCount = reviewsCount; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isInStock() { return inStock; }
    public void setInStock(boolean inStock) { this.inStock = inStock; }

    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}