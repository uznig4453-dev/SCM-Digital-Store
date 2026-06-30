package com.example.still.api;

import com.example.still.models.Category;
import com.example.still.models.CartItem;
import com.example.still.models.Product;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface ApiService {

    // ==================== PRODUCTS ====================

    @GET("products")
    Call<List<Product>> getProducts();

    @GET("products")
    Call<List<Product>> getProductsByCategory(
            @Query("category_id") long categoryId
    );

    @GET("products")
    Call<List<Product>> searchProducts(
            @Query("name") String query
    );

    @GET("products")
    Call<Product> getProductById(
            @Query("id") long productId
    );

    // ==================== CATEGORIES ====================

    @GET("categories")
    Call<List<Category>> getCategories();

    // ==================== CART ====================

    @GET("cart_items")
    Call<List<CartItem>> getCartItems(
            @Query("user_id") String userId
    );

    @POST("cart_items")
    Call<CartItem> addToCart(@Body CartItem cartItem);

    @DELETE("cart_items")
    Call<Void> removeFromCart(
            @Query("id") long cartItemId
    );

    @DELETE("cart_items")
    Call<Void> clearCart(
            @Query("user_id") String userId
    );
}