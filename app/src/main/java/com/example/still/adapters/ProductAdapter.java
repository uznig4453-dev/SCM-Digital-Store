package com.example.still.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.example.still.R;
import com.example.still.models.Product;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<Product> products = new ArrayList<>();
    private OnProductClickListener listener;
    private OnAddToCartListener addToCartListener;
    private DecimalFormat df = new DecimalFormat("#,###");

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    public ProductAdapter(OnProductClickListener listener, OnAddToCartListener addToCartListener) {
        this.listener = listener;
        this.addToCartListener = addToCartListener;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);

        holder.textName.setText(product.getName());
        holder.textPrice.setText(df.format(product.getPrice()) + " ₽");

        if (product.getOldPrice() != null && product.getOldPrice() > 0) {
            holder.textOldPrice.setVisibility(View.VISIBLE);
            holder.textOldPrice.setText(df.format(product.getOldPrice()) + " ₽");
            holder.textOldPrice.setPaintFlags(holder.textOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.textOldPrice.setVisibility(View.GONE);
        }

        holder.ratingBar.setRating((float) product.getRating());
        holder.textReviews.setText("(" + product.getReviewsCount() + ")");

        if (!product.isInStock()) {
            holder.textStock.setVisibility(View.VISIBLE);
            holder.buttonAddToCart.setVisibility(View.GONE);
        } else {
            holder.textStock.setVisibility(View.GONE);
            holder.buttonAddToCart.setVisibility(View.VISIBLE);
        }

        // Загрузка изображения
        loadImage(holder.itemView.getContext(), product.getImageUrl(), holder.imageProduct);

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });

        holder.buttonAddToCart.setOnClickListener(v -> {
            if (addToCartListener != null) {
                addToCartListener.onAddToCart(product);
            }
        });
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
        return products.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView imageProduct;
        TextView textName;
        TextView textPrice;
        TextView textOldPrice;
        RatingBar ratingBar;
        TextView textReviews;
        TextView textStock;
        TextView buttonAddToCart;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_view);
            imageProduct = itemView.findViewById(R.id.image_product);
            textName = itemView.findViewById(R.id.text_product_name);
            textPrice = itemView.findViewById(R.id.text_product_price);
            textOldPrice = itemView.findViewById(R.id.text_old_price);
            ratingBar = itemView.findViewById(R.id.rating_bar);
            textReviews = itemView.findViewById(R.id.text_reviews);
            textStock = itemView.findViewById(R.id.text_stock);
            buttonAddToCart = itemView.findViewById(R.id.button_add_to_cart);
        }
    }
}