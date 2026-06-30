package com.example.still.fragments;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.still.R;
import com.example.still.adapters.ProductAdapter;
import com.example.still.interfaces.CartListener;
import com.example.still.models.Product;
import com.example.still.repository.ProductRepository;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SearchFragment extends Fragment {

    private EditText searchInput;
    private ImageButton searchButton;
    private ImageButton filterButton;
    private ImageButton clearButton;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textResults;
    private TextView textNoResults;

    private ProductAdapter productAdapter;
    private ProductRepository repository;
    private CartListener cartListener; // Добавлен слушатель

    private List<Product> allProducts = new ArrayList<>();
    private List<Product> filteredProducts = new ArrayList<>();

    // Фильтры
    private String currentQuery = "";
    private double maxPrice = 1000000;
    private boolean filterInStock = false;
    private boolean filterOnSale = false;
    private String sortBy = "popular";

    private DecimalFormat df = new DecimalFormat("#,###");

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        initViews(view);
        setupRecyclerView();
        setupSearch();
        loadProducts();

        return view;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        // Получаем слушатель из Activity
        if (context instanceof CartListener) {
            cartListener = (CartListener) context;
        }
    }

    private void initViews(View view) {
        searchInput = view.findViewById(R.id.search_input);
        searchButton = view.findViewById(R.id.search_button);
        filterButton = view.findViewById(R.id.filter_button);
        clearButton = view.findViewById(R.id.clear_button);
        recyclerView = view.findViewById(R.id.recycler_products);
        progressBar = view.findViewById(R.id.progress_bar);
        textResults = view.findViewById(R.id.text_results);
        textNoResults = view.findViewById(R.id.text_no_results);

        repository = new ProductRepository();

        clearButton.setOnClickListener(v -> {
            searchInput.setText("");
            currentQuery = "";
            filteredProducts.clear();
            applyFilters();
        });

        filterButton.setOnClickListener(v -> showFilterDialog());
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(
                product -> {
                    // Клик по карточке товара
                    Toast.makeText(getContext(), "Выбран: " + product.getName(), Toast.LENGTH_SHORT).show();
                },
                product -> {
                    // Добавление в корзину через CartListener
                    if (cartListener != null) {
                        cartListener.onAddToCart(product);
                        Toast.makeText(getContext(), "Товар добавлен в корзину: " + product.getName(), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Ошибка: корзина не найдена", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(productAdapter);
    }

    private void setupSearch() {
        searchButton.setOnClickListener(v -> performSearch());

        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            private android.os.Handler handler = new android.os.Handler();
            private Runnable runnable;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (runnable != null) {
                    handler.removeCallbacks(runnable);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    currentQuery = "";
                    filteredProducts.clear();
                    applyFilters();
                    return;
                }

                runnable = () -> {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            currentQuery = query;
                            performLocalSearch(query);
                        });
                    }
                };
                handler.postDelayed(runnable, 300);
            }
        });
    }

    private void performSearch() {
        String query = searchInput.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(getContext(), "Введите запрос для поиска", Toast.LENGTH_SHORT).show();
            return;
        }
        currentQuery = query;
        performLocalSearch(query);
    }

    private void performLocalSearch(String query) {
        if (allProducts.isEmpty()) {
            showError("Сначала загрузите товары");
            return;
        }

        String searchQuery = query.toLowerCase(Locale.getDefault());
        filteredProducts.clear();

        for (Product product : allProducts) {
            if (product.getName().toLowerCase(Locale.getDefault()).contains(searchQuery)) {
                filteredProducts.add(product);
                continue;
            }

            if (product.getDescription() != null &&
                    product.getDescription().toLowerCase(Locale.getDefault()).contains(searchQuery)) {
                filteredProducts.add(product);
            }
        }

        applyFilters();
    }

    private void applyFilters() {
        List<Product> results = new ArrayList<>(filteredProducts);

        if (filteredProducts.isEmpty() && !currentQuery.isEmpty()) {
            showNoResults();
            return;
        }

        if (filteredProducts.isEmpty() && currentQuery.isEmpty()) {
            results = new ArrayList<>(allProducts);
        }

        if (maxPrice < 1000000) {
            results.removeIf(p -> p.getPrice() > maxPrice);
        }

        if (filterInStock) {
            results.removeIf(p -> !p.isInStock());
        }

        if (filterOnSale) {
            results.removeIf(p -> p.getOldPrice() == null);
        }

        switch (sortBy) {
            case "price_asc":
                results.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
                break;
            case "price_desc":
                results.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                break;
            case "rating":
                results.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));
                break;
            default:
                break;
        }

        showResults(results);
    }

    private void showResults(List<Product> results) {
        if (results.isEmpty()) {
            showNoResults();
            return;
        }

        recyclerView.setVisibility(View.VISIBLE);
        textNoResults.setVisibility(View.GONE);
        textResults.setText("Найдено: " + results.size() + " товаров");
        productAdapter.setProducts(results);
    }

    private void showNoResults() {
        recyclerView.setVisibility(View.GONE);
        textNoResults.setVisibility(View.VISIBLE);
        textResults.setText("0 товаров найдено");
    }

    private void showFilterDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_filters, null);
        dialog.setContentView(dialogView);

        SeekBar priceSeekBar = dialogView.findViewById(R.id.price_seekbar);
        TextView textPriceMin = dialogView.findViewById(R.id.text_price_min);
        TextView textPriceMax = dialogView.findViewById(R.id.text_price_max);
        CheckBox checkInStock = dialogView.findViewById(R.id.check_in_stock);
        CheckBox checkOnSale = dialogView.findViewById(R.id.check_on_sale);
        RadioGroup sortGroup = dialogView.findViewById(R.id.sort_group);
        Button buttonApply = dialogView.findViewById(R.id.button_apply);
        Button buttonReset = dialogView.findViewById(R.id.button_reset);

        int progressValue = (int) (maxPrice / 1000);
        priceSeekBar.setProgress(progressValue);
        textPriceMin.setText("0 ₽");
        textPriceMax.setText(df.format(maxPrice) + " ₽");
        checkInStock.setChecked(filterInStock);
        checkOnSale.setChecked(filterOnSale);

        switch (sortBy) {
            case "price_asc":
                sortGroup.check(R.id.radio_price_asc);
                break;
            case "price_desc":
                sortGroup.check(R.id.radio_price_desc);
                break;
            case "rating":
                sortGroup.check(R.id.radio_rating);
                break;
            default:
                sortGroup.check(R.id.radio_popular);
                break;
        }

        priceSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                double price = progress * 1000;
                textPriceMax.setText(df.format(price) + " ₽");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        buttonApply.setOnClickListener(v -> {
            maxPrice = priceSeekBar.getProgress() * 1000;
            filterInStock = checkInStock.isChecked();
            filterOnSale = checkOnSale.isChecked();

            int checkedId = sortGroup.getCheckedRadioButtonId();
            if (checkedId == R.id.radio_price_asc) {
                sortBy = "price_asc";
            } else if (checkedId == R.id.radio_price_desc) {
                sortBy = "price_desc";
            } else if (checkedId == R.id.radio_rating) {
                sortBy = "rating";
            } else {
                sortBy = "popular";
            }

            applyFilters();
            dialog.dismiss();
            Toast.makeText(getContext(), "Фильтры применены", Toast.LENGTH_SHORT).show();
        });

        buttonReset.setOnClickListener(v -> {
            maxPrice = 1000000;
            filterInStock = false;
            filterOnSale = false;
            sortBy = "popular";

            applyFilters();
            dialog.dismiss();
            Toast.makeText(getContext(), "Фильтры сброшены", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void loadProducts() {
        if (!isNetworkAvailable()) {
            showError("Нет подключения к интернету");
            showTestData();
            return;
        }

        showLoading(true);

        repository.getProducts(
                products -> {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            showLoading(false);
                            allProducts = products;
                            filteredProducts = products;
                            applyFilters();
                            Toast.makeText(getContext(), "Загружено: " + products.size() + " товаров", Toast.LENGTH_SHORT).show();
                        });
                    }
                },
                error -> {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            showLoading(false);
                            showError("Ошибка загрузки: " + error);
                            showTestData();
                        });
                    }
                }
        );
    }

    private void showTestData() {
        List<Product> testProducts = new ArrayList<>();
        testProducts.add(new Product(1, "iPhone 15 Pro", "Флагманский смартфон с камерой 48MP", 99999.0, null, 4.9, 2100, "https://via.placeholder.com/200", true, 1));
        testProducts.add(new Product(2, "Samsung Galaxy S24", "Флагман с AI и улучшенной камерой", 89999.0, 99999.0, 4.8, 1250, "https://via.placeholder.com/200", true, 1));
        testProducts.add(new Product(3, "Xiaomi 14 Ultra", "Камера Leica и быстрая зарядка", 79999.0, 89999.0, 4.7, 850, "https://via.placeholder.com/200", true, 1));
        testProducts.add(new Product(4, "MacBook Pro 16\"", "Мощный ноутбук для профессионалов", 199999.0, 219999.0, 4.9, 3400, "https://via.placeholder.com/200", true, 2));
        testProducts.add(new Product(5, "Sony WH-1000XM5", "Наушники с лучшим шумоподавлением", 29999.0, 34999.0, 4.8, 1800, "https://via.placeholder.com/200", true, 3));

        allProducts = testProducts;
        filteredProducts = testProducts;
        applyFilters();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showError(String message) {
        if (getView() != null) {
            Snackbar.make(getView(), message, Snackbar.LENGTH_LONG)
                    .setAction("ПОВТОРИТЬ", v -> loadProducts())
                    .show();
        }
    }
}