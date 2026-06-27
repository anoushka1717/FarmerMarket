package com.example.farmermarket.fragments;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.farmermarket.adapter.OrderAdapter;
import com.example.farmermarket.databinding.FragmentOrdersBinding;
import com.example.farmermarket.model.Order;
import com.example.farmermarket.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding binding;
    private List<Order> orderList;
    private OrderAdapter adapter;
    private String userRole = "Buyer";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orderList = new ArrayList<>();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderAdapter(orderList);
        binding.recyclerView.setAdapter(adapter);

        adapter.setOnOrderClickListener(order -> {
            if ("Farmer".equals(userRole)) {
                Intent intent = new Intent(getContext(), com.example.farmermarket.OrderDetailActivity.class);
                intent.putExtra("orderId", order.getOrderId());
                startActivity(intent);
            } else {
                showUserDetails(order, order.getFarmerId(), "Farmer Details", order.getDeliveryDate());
            }
        });

        fetchUserRoleAndOrders();
    }

    private void showUserDetails(Order order, String userId, String title, String deliveryDate) {
        FirebaseFirestore.getInstance().collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    User user = documentSnapshot.toObject(User.class);
                    if (user != null) {
                        StringBuilder details = new StringBuilder();
                        details.append("Name: ").append(user.getName()).append("\n");
                        details.append("Email: ").append(user.getEmail()).append("\n");
                        details.append("Phone: ").append(user.getPhone() != null ? user.getPhone() : "Not provided").append("\n");
                        details.append("Address: ").append(user.getAddress() != null ? user.getAddress() : "Not provided");
                        
                        details.append("\n\nOrder Info:");
                        details.append("\nQuantity: ").append(order.getQuantity());
                        details.append("\nPayment: ").append(order.getPaymentMethod());

                        if (deliveryDate != null && !deliveryDate.isEmpty()) {
                            details.append("\nExpected Delivery Date: ").append(deliveryDate);
                        }

                        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                                .setTitle(title)
                                .setMessage(details.toString())
                                .setPositiveButton("OK", null)
                                .show();
                    } else {
                        android.widget.Toast.makeText(getContext(), "User details not found", android.widget.Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    android.widget.Toast.makeText(getContext(), "Error: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchUserRoleAndOrders() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    User user = documentSnapshot.toObject(User.class);
                    if (user != null) {
                        userRole = user.getRole();
                        fetchOrders(user);
                    }
                });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetchOrders(User user) {
        String field = "Farmer".equals(user.getRole()) ? "farmerId" : "buyerId";
        
        FirebaseFirestore.getInstance().collection("orders")
                .whereEqualTo(field, user.getUserId())
                .get().addOnSuccessListener(queryDocumentSnapshots -> {
            orderList.clear();
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Order order = document.toObject(Order.class);
                orderList.add(order);
            }
            // Sort manually if index isn't created yet
            orderList.sort((o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
            adapter.notifyDataSetChanged();
            
            if (orderList.isEmpty()) {
                android.util.Log.d("OrdersFragment", "No orders found for " + field + ": " + user.getUserId());
            }
        }).addOnFailureListener(e -> {
            android.util.Log.e("OrdersFragment", "Error fetching orders: " + e.getMessage());
        });
    }
}
