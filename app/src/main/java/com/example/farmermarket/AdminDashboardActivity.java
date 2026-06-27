package com.example.farmermarket;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityAdminDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.adminLogoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, RoleSelectionActivity.class));
            finish();
        });

        // Simple placeholders for admin features
        binding.viewUsersBtn.setOnClickListener(v -> {});
        binding.viewAllProductsBtn.setOnClickListener(v -> {});
        binding.viewAllOrdersBtn.setOnClickListener(v -> {});
    }
}
