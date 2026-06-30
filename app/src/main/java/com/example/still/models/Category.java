package com.example.still.models;

import com.google.gson.annotations.SerializedName;

public class Category {
    private long id;
    private String name;

    @SerializedName("icon_url")
    private String iconUrl;

    @SerializedName("created_at")
    private String createdAt;

    public Category() {}

    public Category(long id, String name, String iconUrl) {
        this.id = id;
        this.name = name;
        this.iconUrl = iconUrl;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}