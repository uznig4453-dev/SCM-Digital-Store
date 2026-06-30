package com.example.still.models;

import com.google.gson.annotations.SerializedName;

public class CartItem {
    private long id;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("product_id")
    private long productId;

    private int quantity;

    @SerializedName("created_at")
    private String createdAt;

    public CartItem() {}

    public CartItem(long id, String userId, long productId, int quantity) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}