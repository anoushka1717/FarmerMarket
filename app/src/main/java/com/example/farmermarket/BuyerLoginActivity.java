package com.example.farmermarket;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityBuyerLoginBinding;
import com.example.farmermarket.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class BuyerLoginActivity extends AppCompatActivity {

    private ActivityBuyerLoginBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBuyerLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        binding.loginBtn.setOnClickListener(v -> loginBuyer());
        binding.goToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, BuyerRegisterActivity.class));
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

    private void loginBuyer() {
        String email = binding.emailInput.getText().toString().trim();
        String password = binding.passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                verifyBuyerRole(mAuth.getCurrentUser().getUid());
            } else {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void verifyBuyerRole(String uid) {
        db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            binding.progressBar.setVisibility(View.GONE);
            if (documentSnapshot.exists()) {
                User user = documentSnapshot.toObject(User.class);
                if (user != null && "Buyer".equals(user.getRole())) {
                    startActivity(new Intent(BuyerLoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    mAuth.signOut();
                    Toast.makeText(this, "Access Denied: Not a Buyer account", Toast.LENGTH_LONG).show();
                }
            } else {
                mAuth.signOut();
                Toast.makeText(this, "User profile not found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
