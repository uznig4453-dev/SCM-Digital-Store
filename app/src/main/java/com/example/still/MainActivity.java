package com.example.still;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.example.still.fragments.CartFragment;
import com.example.still.interfaces.CartListener;
import com.example.still.models.CartItem;
import com.example.still.models.Product;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements CartListener {

    private List<CartItem> cartItems = new ArrayList<>();
    private List<Product> allProducts = new ArrayList<>();
    private CartFragment cartFragment;

    private boolean isLoggedIn = false;
    private String currentUserEmail = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();

            AppBarConfiguration appBarConfig = new AppBarConfiguration.Builder(
                    R.id.nav_home,
                    R.id.nav_search,
                    R.id.nav_cart,
                    R.id.nav_profile
            ).build();

            NavigationUI.setupWithNavController(bottomNav, navController);
        }

        loadProductsFromDB();
    }

    private void loadProductsFromDB() {
        allProducts.add(new Product(1, "Samsung Galaxy S24",
                "Флагманский смартфон с AI-функциями",
                89999.0, 99999.0, 4.8, 2100,
                "https://content.onliner.by/news/970x485/05efadf21f15305aef84",
                true, 1));

        allProducts.add(new Product(2, "iPhone 15 Pro",
                "Новейший iPhone с титановым корпусом",
                99999.0, null, 4.9, 2100,
                "https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/iphone-15-pro-finish-select-202309-6-7inch?wid=5120&hei=2880&fmt=png-alpha",
                true, 1));

        allProducts.add(new Product(3, "Xiaomi 14 Ultra",
                "Флагман с камерой Leica и быстрой зарядкой",
                79999.0, 89999.0, 4.7, 850,
                "https://spb.wishmaster.me/upload/resize_cache/iblock/daf6/50f",
                true, 1));

        allProducts.add(new Product(4, "MacBook Pro 16\"",
                "Мощный ноутбук для профессионалов",
                199999.0, 219999.0, 4.9, 3400,
                "https://avatars.mds.yandex.net/get-marketpic/936727/pic040b",
                true, 2));

        allProducts.add(new Product(5, "Samsung Galaxy Book 4",
                "Ультрабук с AI-функциями и длительным временем работы",
                129999.0, 139999.0, 4.6, 520,
                "https://cdn.samsungstore.ru/iblock/2d6/2d69b39d4d37233821",
                true, 2));
    }

    // ===================== МЕТОДЫ ДЛЯ АВТОРИЗАЦИИ =====================

    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    public String getCurrentUserEmail() {
        return currentUserEmail;
    }

    public void setLoggedIn(boolean loggedIn, String email) {
        this.isLoggedIn = loggedIn;
        this.currentUserEmail = email;
    }

    // ===================== МЕТОДЫ КОРЗИНЫ =====================

    @Override
    public void onAddToCart(Product product) {
        for (CartItem item : cartItems) {
            if (item.getProductId() == product.getId()) {
                item.setQuantity(item.getQuantity() + 1);
                Toast.makeText(this, "Количество увеличено: " + product.getName(), Toast.LENGTH_SHORT).show();
                updateCartFragment();
                return;
            }
        }

        CartItem newItem = new CartItem(
                cartItems.size() + 1,
                currentUserEmail != null ? currentUserEmail : "guest",
                product.getId(),
                1
        );
        cartItems.add(newItem);
        Toast.makeText(this, "✅ " + product.getName() + " добавлен в корзину", Toast.LENGTH_SHORT).show();
        updateCartFragment();
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public List<Product> getAllProducts() {
        return allProducts;
    }

    private void updateCartFragment() {
        if (cartFragment != null) {
            cartFragment.updateCart();
        }
    }

    public void registerCartFragment(CartFragment fragment) {
        this.cartFragment = fragment;
        if (cartFragment != null) {
            cartFragment.updateCart();
        }
    }
}