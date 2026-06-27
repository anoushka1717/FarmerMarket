package com.example.farmermarket;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityAdminLoginBinding;
import com.example.farmermarket.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminLoginActivity extends AppCompatActivity {

    private ActivityAdminLoginBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        binding.adminLoginBtn.setOnClickListener(v -> loginAdmin());
        binding.goToUserLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, RoleSelectionActivity.class));
            finish();
        });
    }

    private void loginAdmin() {
        String email = binding.emailInput.getText().toString().trim();
        String password = binding.passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        
        // Log the attempt
        android.util.Log.d("AdminLogin", "Attempting login for: " + email);

        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                android.util.Log.d("AdminLogin", "Auth successful, verifying role...");
                verifyAdminRole(mAuth.getCurrentUser().getUid());
            } else {
                binding.progressBar.setVisibility(View.GONE);
                String error = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                android.util.Log.e("AdminLogin", "Auth failed: " + error);
                
                // If it shows "Incorrect", it's likely this line:
                Toast.makeText(this, "Login Failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void verifyAdminRole(String uid) {
        String email = binding.emailInput.getText().toString().trim();
        
        // Check ONLY the 'admin' collection based on your screenshot
        db.collection("admin")
            .whereEqualTo("email", email)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                binding.progressBar.setVisibility(View.GONE);
                if (!queryDocumentSnapshots.isEmpty()) {
                    android.util.Log.d("AdminLogin", "Admin record found in Firestore.");
                    startActivity(new Intent(AdminLoginActivity.this, AdminDashboardActivity.class));
                    finish();
                } else {
                    android.util.Log.e("AdminLogin", "No document found in 'admin' collection for email: " + email);
                    mAuth.signOut();
                    Toast.makeText(this, "Access Denied: You are not registered as an Admin in the database", Toast.LENGTH_LONG).show();
                }
            })
            .addOnFailureListener(e -> {
                binding.progressBar.setVisibility(View.GONE);
                android.util.Log.e("AdminLogin", "Firestore query failed: " + e.getMessage());
                Toast.makeText(this, "Verification Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
