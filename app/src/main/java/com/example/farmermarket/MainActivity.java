package com.example.farmermarket;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.farmermarket.databinding.ActivityMainBinding;
import com.example.farmermarket.fragments.FarmerDashboardFragment;
import com.example.farmermarket.fragments.HomeFragment;
import com.example.farmermarket.fragments.OrdersFragment;
import com.example.farmermarket.fragments.ProfileFragment;
import com.example.farmermarket.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private String userRole = "Buyer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        requestNotificationPermission();
        fetchUserRole();
        updateFCMToken();

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (id == R.id.nav_dashboard) {
                selectedFragment = new FarmerDashboardFragment();
            } else if (id == R.id.nav_orders) {
                selectedFragment = new OrdersFragment();
            } else if (id == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void fetchUserRole() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            setupNavigation();
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            userRole = user.getRole();
                        }
                    }
                    setupNavigation();
                })
                .addOnFailureListener(e -> {
                    setupNavigation();
                });
    }

    private void updateFCMToken() {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        String token = task.getResult();
                        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
                            FirebaseFirestore.getInstance().collection("users").document(uid)
                                    .update("fcmToken", token);
                        }
                    }
                });
    }

    private void setupNavigation() {
        if ("Farmer".equals(userRole)) {
            binding.bottomNavigation.getMenu().clear();
            binding.bottomNavigation.inflateMenu(R.menu.farmer_menu);
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new FarmerDashboardFragment()).commit();
        } else {
            binding.bottomNavigation.getMenu().clear();
            binding.bottomNavigation.inflateMenu(R.menu.buyer_menu);
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HomeFragment()).commit();
        }
    }
}
