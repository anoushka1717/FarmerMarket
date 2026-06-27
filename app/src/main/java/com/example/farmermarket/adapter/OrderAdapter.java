package com.example.farmermarket.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmermarket.databinding.ItemOrderBinding;
import com.example.farmermarket.model.Order;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private OnOrderClickListener clickListener;
    private OnOrderLongClickListener longClickListener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public interface OnOrderLongClickListener {
        void onOrderLongClick(Order order);
    }

    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    public void setOnOrderClickListener(OnOrderClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setOnOrderLongClickListener(OnOrderLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderBinding binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.binding.orderProductName.setText(order.getProductName());
        holder.binding.orderPrice.setText("₹" + order.getTotalPrice());
        holder.binding.orderStatus.setText(order.getStatus());

        // Color status based on value
        if ("Accepted".equals(order.getStatus()) || "Delivered".equals(order.getStatus())) {
            holder.binding.orderStatus.setTextColor(holder.itemView.getContext().getResources().getColor(com.example.farmermarket.R.color.primary_green));
        } else if ("Rejected".equals(order.getStatus())) {
            holder.binding.orderStatus.setTextColor(holder.itemView.getContext().getResources().getColor(com.example.farmermarket.R.color.error_red));
        } else {
            holder.binding.orderStatus.setTextColor(holder.itemView.getContext().getResources().getColor(com.example.farmermarket.R.color.accent_green));
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onOrderClick(order);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onOrderLongClick(order);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        ItemOrderBinding binding;

        public OrderViewHolder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
