package com.example.still.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.example.still.R;
import com.example.still.models.CartItem;
import com.example.still.models.Product;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private List<CartItem> cartItems = new ArrayList<>();
    private List<Product> products = new ArrayList<>();
    private OnCartActionListener listener;
    private DecimalFormat df = new DecimalFormat("#,###");

    public interface OnCartActionListener {
        void onIncrease(CartItem cartItem);
        void onDecrease(CartItem cartItem);
        void onDelete(CartItem cartItem);
    }

    public CartAdapter(OnCartActionListener listener) {
        this.listener = listener;
    }

    public void setCartItems(List<CartItem> cartItems, List<Product> products) {
        this.cartItems = cartItems;
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);
        Product product = getProductById(cartItem.getProductId());

        if (product != null) {
            holder.textName.setText(product.getName());
            holder.textPrice.setText(df.format(product.getPrice()) + " ₽");
            holder.textQuantity.setText(String.valueOf(cartItem.getQuantity()));

            double total = product.getPrice() * cartItem.getQuantity();
            holder.textTotal.setText(df.format(total) + " ₽");

            // Загрузка изображения с улучшенной обработкой
            loadImage(holder.itemView.getContext(), product.getImageUrl(), holder.imageProduct);

            // Кнопки управления
            holder.buttonIncrease.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onIncrease(cartItem);
                }
            });

            holder.buttonDecrease.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDecrease(cartItem);
                }
            });

            holder.buttonDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(cartItem);
                }
            });
        }
    }

    private void loadImage(Context context, String imageUrl, ImageView imageView) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            RequestOptions options = new RequestOptions()
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .transform(new RoundedCorners(8));

            Glide.with(context)
                    .load(imageUrl)
                    .apply(options)
                    .into(imageView);
        } else {
            imageView.setImageResource(R.drawable.ic_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    private Product getProductById(long productId) {
        for (Product product : products) {
            if (product.getId() == productId) {
                return product;
            }
        }
        return null;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageProduct;
        TextView textName;
        TextView textPrice;
        TextView textQuantity;
        TextView textTotal;
        ImageButton buttonIncrease;
        ImageButton buttonDecrease;
        ImageButton buttonDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageProduct = itemView.findViewById(R.id.image_cart_product);
            textName = itemView.findViewById(R.id.text_cart_name);
            textPrice = itemView.findViewById(R.id.text_cart_price);
            textQuantity = itemView.findViewById(R.id.text_cart_quantity);
            textTotal = itemView.findViewById(R.id.text_cart_total);
            buttonIncrease = itemView.findViewById(R.id.button_quantity_increase);
            buttonDecrease = itemView.findViewById(R.id.button_quantity_decrease);
            buttonDelete = itemView.findViewById(R.id.button_delete);
        }
    }
}