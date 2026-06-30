package com.example.still.interfaces;

import com.example.still.models.Product;

public interface CartListener {
    void onAddToCart(Product product);
}