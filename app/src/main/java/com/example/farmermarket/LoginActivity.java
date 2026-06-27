package com.example.farmermarket;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityLoginBinding;
import com.example.farmermarket.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        binding.loginBtn.setOnClickListener(v -> loginUser());
        binding.goToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RoleSelectionActivity.class));
            finish();
        });
        binding.goToAdminLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
        });
        binding.forgotPassword.setOnClickListener(v -> {
            String email = binding.emailInput.getText().toString();
            if (email.isEmpty()) {
                Toast.makeText(this, "Enter email to reset password", Toast.LENGTH_SHORT).show();
                return;
            }
            mAuth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Reset email sent", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void loginUser() {
        String email = binding.emailInput.getText().toString().trim();
        String password = binding.passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                checkUserRole(mAuth.getCurrentUser().getUid());
            } else {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkUserRole(String uid) {
        android.util.Log.d("LoginActivity", "Checking role for UID: " + uid);
        db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            binding.progressBar.setVisibility(View.GONE);
            if (documentSnapshot.exists()) {
                User user = documentSnapshot.toObject(User.class);
                if (user != null && user.getRole() != null) {
                    android.util.Log.d("LoginActivity", "User role found: " + user.getRole());
                    Intent intent;
                    if ("Farmer".equals(user.getRole()) || "Buyer".equals(user.getRole())) {
                        intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else if ("Admin".equals(user.getRole())) {
                        mAuth.signOut();
                        Toast.makeText(this, "Please use Admin Portal for Admin login", Toast.LENGTH_LONG).show();
                    } else {
                        intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }
                } else {
                    android.util.Log.e("LoginActivity", "User object or role is null");
                    Toast.makeText(this, "User data error: Role missing", Toast.LENGTH_SHORT).show();
                }
            } else {
                android.util.Log.e("LoginActivity", "Document does not exist in 'users' collection for UID: " + uid);
                Toast.makeText(this, "User profile not found. Please register again.", Toast.LENGTH_LONG).show();
            }
        }).addOnFailureListener(e -> {
            binding.progressBar.setVisibility(View.GONE);
            android.util.Log.e("LoginActivity", "Firestore Error: " + e.getMessage(), e);
            Toast.makeText(this, "Access Denied: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
}
