package com.example.still.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.still.R;
import com.example.still.models.Product;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class HitProductAdapter extends RecyclerView.Adapter<HitProductAdapter.ViewHolder> {

    private List<Product> products = new ArrayList<>();
    private OnHitClickListener listener;
    private DecimalFormat df = new DecimalFormat("#.##");

    public interface OnHitClickListener {
        void onHitClick(Product product);
    }

    public HitProductAdapter(OnHitClickListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hit_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.textName.setText(product.getName());
        holder.textPrice.setText(df.format(product.getPrice()) + " ₽");

        Glide.with(holder.itemView.getContext())
                .load(product.getImageUrl())
                .placeholder(R.drawable.ic_placeholder)
                .into(holder.imageProduct);

        holder.itemView.setOnClickListener(v -> listener.onHitClick(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageProduct;
        TextView textName;
        TextView textPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageProduct = itemView.findViewById(R.id.image_hit_product);
            textName = itemView.findViewById(R.id.text_hit_name);
            textPrice = itemView.findViewById(R.id.text_hit_price);
        }
    }
}