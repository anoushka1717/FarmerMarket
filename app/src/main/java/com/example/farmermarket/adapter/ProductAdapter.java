package com.example.farmermarket.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.farmermarket.databinding.ItemProductBinding;
import com.example.farmermarket.model.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private OnProductClickListener clickListener;
    private OnProductLongClickListener longClickListener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public interface OnProductLongClickListener {
        void onProductLongClick(Product product);
    }

    public ProductAdapter(List<Product> productList, OnProductClickListener clickListener) {
        this.productList = productList;
        this.clickListener = clickListener;
    }

    public void setOnProductLongClickListener(OnProductLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.binding.productName.setText(product.getName());
        holder.binding.productPrice.setText("₹" + product.getPrice());
        holder.binding.productLocation.setText(product.getLocation());

        Glide.with(holder.itemView.getContext())
                .load(product.getImageUrl())
                .into(holder.binding.productImage);

        holder.itemView.setOnClickListener(v -> clickListener.onProductClick(product));
        
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onProductLongClick(product);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ItemProductBinding binding;

        public ProductViewHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
