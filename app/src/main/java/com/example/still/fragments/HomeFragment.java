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
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.still.MainActivity;
import com.example.still.R;
import com.example.still.adapters.HitProductAdapter;
import com.example.still.adapters.ProductAdapter;
import com.example.still.interfaces.CartListener;
import com.example.still.models.Product;
import com.example.still.repository.ProductRepository;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private EditText searchInput;
    private ImageButton searchButton;
    private LinearLayout categoriesContainer;
    private LinearLayout hitsContainer;
    private TextView textSeeAll;

    private ProductAdapter productAdapter;
    private HitProductAdapter hitProductAdapter;
    private ProductRepository repository;
    private CartListener cartListener;

    private List<Product> allProducts = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initViews(view);
        setupRecyclerView();
        setupHitAdapter();
        setupSearch();
        setupDefaultCategories();

        loadProducts();

        return view;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof CartListener) {
            cartListener = (CartListener) context;
        }
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_products);
        progressBar = view.findViewById(R.id.progress_bar);
        searchInput = view.findViewById(R.id.search_input);
        searchButton = view.findViewById(R.id.search_button);
        categoriesContainer = view.findViewById(R.id.categories_container);
        hitsContainer = view.findViewById(R.id.hits_container);
        textSeeAll = view.findViewById(R.id.text_see_all);

        repository = new ProductRepository();

        textSeeAll.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Все товары", Toast.LENGTH_SHORT).show();
            productAdapter.setProducts(allProducts);
        });
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(
                product -> {
                    Toast.makeText(getContext(), "Выбран: " + product.getName(), Toast.LENGTH_SHORT).show();
                },
                product -> {
                    if (cartListener != null) {
                        cartListener.onAddToCart(product);
                    } else {
                        Toast.makeText(getContext(), "Ошибка: корзина не найдена", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(productAdapter);
    }

    private void setupHitAdapter() {
        hitProductAdapter = new HitProductAdapter(product -> {
            Toast.makeText(getContext(), "Хит: " + product.getName(), Toast.LENGTH_SHORT).show();
        });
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
                    productAdapter.setProducts(allProducts);
                    return;
                }

                runnable = () -> {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> performLocalSearch(query));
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
        performLocalSearch(query);
    }

    private void performLocalSearch(String query) {
        if (allProducts.isEmpty()) {
            Toast.makeText(getContext(), "Сначала загрузите товары", Toast.LENGTH_SHORT).show();
            return;
        }

        String searchQuery = query.toLowerCase();
        List<Product> results = new ArrayList<>();

        for (Product product : allProducts) {
            if (product.getName().toLowerCase().contains(searchQuery)) {
                results.add(product);
            }
        }

        if (results.isEmpty()) {
            Toast.makeText(getContext(), "Товары не найдены", Toast.LENGTH_SHORT).show();
            productAdapter.setProducts(new ArrayList<>());
        } else {
            Toast.makeText(getContext(), "Найдено: " + results.size() + " товаров", Toast.LENGTH_SHORT).show();
            productAdapter.setProducts(results);
        }
    }

    private void filterByCategory(String categoryName) {
        if (allProducts.isEmpty()) {
            Toast.makeText(getContext(), "Сначала загрузите товары", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Product> filtered = new ArrayList<>();
        for (Product product : allProducts) {
            if (categoryName.contains("Смартфоны") && product.getCategoryId() == 1) {
                filtered.add(product);
            } else if (categoryName.contains("Ноутбуки") && product.getCategoryId() == 2) {
                filtered.add(product);
            } else if (categoryName.contains("Наушники") && product.getCategoryId() == 3) {
                filtered.add(product);
            } else if (categoryName.contains("Планшеты") && product.getCategoryId() == 4) {
                filtered.add(product);
            } else if (categoryName.contains("Аксессуары") && product.getCategoryId() == 5) {
                filtered.add(product);
            }
        }

        if (filtered.isEmpty()) {
            Toast.makeText(getContext(), "Нет товаров в категории " + categoryName, Toast.LENGTH_SHORT).show();
            productAdapter.setProducts(allProducts);
        } else {
            Toast.makeText(getContext(), "Категория: " + categoryName + " (" + filtered.size() + " товаров)", Toast.LENGTH_SHORT).show();
            productAdapter.setProducts(filtered);
        }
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
                            productAdapter.setProducts(products);

                            List<Product> hits = products.size() > 5 ? products.subList(0, 5) : products;
                            hitProductAdapter.setProducts(hits);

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

    private void setupDefaultCategories() {
        categoriesContainer.removeAllViews();

        String[] defaultCategories = {"📱 Смартфоны", "💻 Ноутбуки", "🎧 Наушники", "📱 Планшеты", "🔌 Аксессуары"};
        int[] categoryColors = {
                R.color.blue_category,
                R.color.green_category,
                R.color.orange_category,
                R.color.purple_category,
                R.color.red_category
        };

        for (int i = 0; i < defaultCategories.length; i++) {
            View view = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_category, categoriesContainer, false);
            TextView text = view.findViewById(R.id.text_category);
            text.setText(defaultCategories[i]);

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                text.setBackgroundColor(getContext().getColor(categoryColors[i]));
            } else {
                text.setBackgroundColor(getResources().getColor(categoryColors[i]));
            }

            final String category = defaultCategories[i];
            view.setOnClickListener(v -> {
                String cleanCategory = category.replaceAll("[^а-яА-Яa-zA-Z]", "");
                filterByCategory(cleanCategory);
            });

            categoriesContainer.addView(view);
        }
    }

    private void showTestData() {
        List<Product> testProducts = new ArrayList<>();
        testProducts.add(new Product(1, "iPhone 15 Pro", "Флагманский смартфон", 99999.0, null, 4.9, 2100, "https://via.placeholder.com/200", true, 1));
        testProducts.add(new Product(2, "Samsung Galaxy S24", "Флагман с AI", 89999.0, 99999.0, 4.8, 1250, "https://via.placeholder.com/200", true, 1));
        testProducts.add(new Product(3, "Xiaomi 14 Ultra", "Камера Leica", 79999.0, 89999.0, 4.7, 850, "https://via.placeholder.com/200", true, 1));
        testProducts.add(new Product(4, "MacBook Pro 16\"", "Для профессионалов", 199999.0, 219999.0, 4.9, 3400, "https://via.placeholder.com/200", true, 2));
        testProducts.add(new Product(5, "Sony WH-1000XM5", "Наушники с шумоподавлением", 29999.0, 34999.0, 4.8, 1800, "https://via.placeholder.com/200", true, 3));

        allProducts = testProducts;
        productAdapter.setProducts(testProducts);
        hitProductAdapter.setProducts(testProducts);
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        }
    }

    private void showError(String message) {
        if (getView() != null) {
            Snackbar.make(getView(), message, Snackbar.LENGTH_LONG)
                    .setAction("ПОВТОРИТЬ", v -> loadProducts())
                    .show();
        }
    }
}