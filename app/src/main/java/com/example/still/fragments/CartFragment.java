package com.example.still.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.still.MainActivity;
import com.example.still.R;
import com.example.still.adapters.CartAdapter;
import com.example.still.models.CartItem;
import com.example.still.models.Product;
import com.google.android.material.snackbar.Snackbar;

import java.text.DecimalFormat;
import java.util.List;

public class CartFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textEmpty;
    private TextView textTotalPrice;
    private TextView textTotalItems;
    private Button buttonCheckout;
    private LinearLayout cartSummary;

    private CartAdapter cartAdapter;
    private DecimalFormat df = new DecimalFormat("#,###");

    private MainActivity mainActivity;
    private View rootView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_cart, container, false);

        initViews(rootView);
        setupRecyclerView();
        setupCheckout();

        if (getActivity() instanceof MainActivity) {
            mainActivity = (MainActivity) getActivity();
            mainActivity.registerCartFragment(this);
        }

        return rootView;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_cart);
        progressBar = view.findViewById(R.id.progress_bar);
        textEmpty = view.findViewById(R.id.text_empty);
        textTotalPrice = view.findViewById(R.id.text_total_price);
        textTotalItems = view.findViewById(R.id.text_total_items);
        buttonCheckout = view.findViewById(R.id.button_checkout);
        cartSummary = view.findViewById(R.id.cart_summary);
    }

    private void setupRecyclerView() {
        cartAdapter = new CartAdapter(new CartAdapter.OnCartActionListener() {
            @Override
            public void onIncrease(CartItem cartItem) {
                updateQuantity(cartItem, cartItem.getQuantity() + 1);
            }

            @Override
            public void onDecrease(CartItem cartItem) {
                if (cartItem.getQuantity() > 1) {
                    updateQuantity(cartItem, cartItem.getQuantity() - 1);
                } else {
                    removeItem(cartItem);
                }
            }

            @Override
            public void onDelete(CartItem cartItem) {
                removeItem(cartItem);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(cartAdapter);
    }

    private void setupCheckout() {
        buttonCheckout.setOnClickListener(v -> {
            if (mainActivity == null || mainActivity.getCartItems().isEmpty()) {
                Toast.makeText(getContext(), "Корзина пуста", Toast.LENGTH_SHORT).show();
                return;
            }

            // Проверяем авторизацию
            if (mainActivity.isLoggedIn()) {
                // Если авторизован - переходим к оформлению
                Toast.makeText(getContext(), "Переход к оформлению заказа", Toast.LENGTH_SHORT).show();
                // Здесь будет переход на экран оформления заказа
            } else {
                // Если не авторизован - показываем диалог
                showLoginRequiredDialog();
            }
        });
    }

    private void showLoginRequiredDialog() {
        if (rootView == null) return;

        // Используем AlertDialog вместо Snackbar для надежности
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Требуется авторизация")
                .setMessage("Для оформления заказа необходимо войти в аккаунт или зарегистрироваться")
                .setPositiveButton("ВОЙТИ", (dialog, which) -> {
                    // Переходим на экран входа
                    NavController navController = Navigation.findNavController(rootView);
                    navController.navigate(R.id.action_cart_to_login);
                })
                .setNegativeButton("ЗАРЕГИСТРИРОВАТЬСЯ", (dialog, which) -> {
                    // Переходим на экран регистрации
                    NavController navController = Navigation.findNavController(rootView);
                    navController.navigate(R.id.action_cart_to_register);
                })
                .setNeutralButton("ОТМЕНА", null)
                .show();
    }

    private void updateQuantity(CartItem cartItem, int newQuantity) {
        if (mainActivity == null) return;

        List<CartItem> items = mainActivity.getCartItems();
        for (CartItem item : items) {
            if (item.getProductId() == cartItem.getProductId()) {
                item.setQuantity(newQuantity);
                break;
            }
        }
        updateCart();
    }

    private void removeItem(CartItem cartItem) {
        if (mainActivity == null) return;

        List<CartItem> items = mainActivity.getCartItems();
        items.removeIf(item -> item.getProductId() == cartItem.getProductId());
        Toast.makeText(getContext(), "Товар удален из корзины", Toast.LENGTH_SHORT).show();
        updateCart();
    }

    public void updateCart() {
        if (mainActivity == null) return;

        List<CartItem> cartItems = mainActivity.getCartItems();
        List<Product> allProducts = mainActivity.getAllProducts();

        if (cartItems.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            cartSummary.setVisibility(View.GONE);
            textEmpty.setVisibility(View.VISIBLE);
            buttonCheckout.setEnabled(false);
            return;
        }

        recyclerView.setVisibility(View.VISIBLE);
        cartSummary.setVisibility(View.VISIBLE);
        textEmpty.setVisibility(View.GONE);

        cartAdapter.setCartItems(cartItems, allProducts);

        int totalItems = 0;
        double totalPrice = 0;

        for (CartItem item : cartItems) {
            Product product = getProductById(item.getProductId(), allProducts);
            if (product != null) {
                totalItems += item.getQuantity();
                totalPrice += product.getPrice() * item.getQuantity();
            }
        }

        textTotalItems.setText("Товаров: " + totalItems);
        textTotalPrice.setText(df.format(totalPrice) + " ₽");
        buttonCheckout.setEnabled(true);
    }

    private Product getProductById(long productId, List<Product> products) {
        for (Product product : products) {
            if (product.getId() == productId) {
                return product;
            }
        }
        return null;
    }
}