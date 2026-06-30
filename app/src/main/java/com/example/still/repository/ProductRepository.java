package com.example.still.repository;

import android.os.Handler;
import android.os.Looper;
import com.example.still.api.ApiService;
import com.example.still.api.SupabaseClient;
import com.example.still.models.Category;
import com.example.still.models.CartItem;
import com.example.still.models.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;
import java.util.function.Consumer;

public class ProductRepository {

    private final ApiService apiService;
    private final Handler mainHandler;

    public ProductRepository() {
        // Исправлено: SupabaseClient.getClient() вместо SupabaseClient
        this.apiService = SupabaseClient.getClient().create(ApiService.class);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // ==================== PRODUCTS ====================

    public void getProducts(Consumer<List<Product>> onSuccess, Consumer<String> onError) {
        apiService.getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> onSuccess.accept(response.body()));
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }

    public void getProductsByCategory(long categoryId, Consumer<List<Product>> onSuccess, Consumer<String> onError) {
        apiService.getProductsByCategory(categoryId).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> onSuccess.accept(response.body()));
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }

    public void searchProducts(String query, Consumer<List<Product>> onSuccess, Consumer<String> onError) {
        apiService.searchProducts("%" + query + "%").enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> onSuccess.accept(response.body()));
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }

    public void getProductById(long productId, Consumer<Product> onSuccess, Consumer<String> onError) {
        apiService.getProductById(productId).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> onSuccess.accept(response.body()));
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }

    // ==================== CATEGORIES ====================

    public void getCategories(Consumer<List<Category>> onSuccess, Consumer<String> onError) {
        apiService.getCategories().enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> onSuccess.accept(response.body()));
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }

    // ==================== CART ====================

    public void getCartItems(String userId, Consumer<List<CartItem>> onSuccess, Consumer<String> onError) {
        apiService.getCartItems(userId).enqueue(new Callback<List<CartItem>>() {
            @Override
            public void onResponse(Call<List<CartItem>> call, Response<List<CartItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> onSuccess.accept(response.body()));
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<List<CartItem>> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }

    public void addToCart(CartItem cartItem, Consumer<CartItem> onSuccess, Consumer<String> onError) {
        apiService.addToCart(cartItem).enqueue(new Callback<CartItem>() {
            @Override
            public void onResponse(Call<CartItem> call, Response<CartItem> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> onSuccess.accept(response.body()));
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<CartItem> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }

    public void removeFromCart(long cartItemId, Runnable onSuccess, Consumer<String> onError) {
        apiService.removeFromCart(cartItemId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    mainHandler.post(onSuccess);
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }

    public void clearCart(String userId, Runnable onSuccess, Consumer<String> onError) {
        apiService.clearCart(userId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    mainHandler.post(onSuccess);
                } else {
                    mainHandler.post(() -> onError.accept("Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                mainHandler.post(() -> onError.accept(t.getMessage()));
            }
        });
    }
}