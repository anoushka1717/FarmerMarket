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

import com.example.farmermarket.AddProductActivity;
import com.example.farmermarket.adapter.ProductAdapter;
import com.example.farmermarket.databinding.FragmentFarmerDashboardBinding;
import com.example.farmermarket.model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FarmerDashboardFragment extends Fragment {

    private FragmentFarmerDashboardBinding binding;
    private List<Product> productList;
    private ProductAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFarmerDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        productList = new ArrayList<>();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ProductAdapter(productList, product -> {
            // Handle product click - Navigate to details
        });

        adapter.setOnProductLongClickListener(product -> {
            showOptionsDialog(product);
        });

        binding.recyclerView.setAdapter(adapter);
        
        binding.addProductFab.setOnClickListener(v -> startActivity(new Intent(getContext(), AddProductActivity.class)));

        fetchFarmerProducts();
    }

    private void showOptionsDialog(com.example.farmermarket.model.Product product) {
        String[] options = {"Edit", "Delete"};
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Product Options")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        editProduct(product);
                    } else if (which == 1) {
                        deleteProduct(product);
                    }
                })
                .show();
    }

    private void editProduct(com.example.farmermarket.model.Product product) {
        Intent intent = new Intent(getContext(), AddProductActivity.class);
        intent.putExtra("productId", product.getProductId());
        intent.putExtra("isEditing", true);
        startActivity(intent);
    }

    private void deleteProduct(com.example.farmermarket.model.Product product) {
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    FirebaseFirestore.getInstance().collection("products")
                            .document(product.getProductId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                android.widget.Toast.makeText(getContext(), "Product Deleted", android.widget.Toast.LENGTH_SHORT).show();
                                fetchFarmerProducts();
                            })
                            .addOnFailureListener(e -> {
                                android.widget.Toast.makeText(getContext(), "Error: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("No", null)
                .show();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetchFarmerProducts() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("products")
                .whereEqualTo("farmerId", uid)
                .get().addOnSuccessListener(queryDocumentSnapshots -> {
            productList.clear();
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                Product product = document.toObject(Product.class);
                productList.add(product);
            }
            adapter.notifyDataSetChanged();
        });
    }
}
