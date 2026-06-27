package com.example.farmermarket;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityRoleSelectionBinding;

public class RoleSelectionActivity extends AppCompatActivity {

    private ActivityRoleSelectionBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoleSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.buyerCard.setOnClickListener(v -> {
            startActivity(new Intent(this, BuyerLoginActivity.class));
        });

        binding.farmerCard.setOnClickListener(v -> {
            startActivity(new Intent(this, FarmerLoginActivity.class));
        });

        binding.adminPortalLink.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminLoginActivity.class));
        });
    }
}
