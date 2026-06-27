package com.example.farmermarket;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityRegisterBinding;
import com.example.farmermarket.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        String preSelectedRole = getIntent().getStringExtra("role");
        if (preSelectedRole != null) {
            // If we came from a specific portal, we can lock the spinner or hide it
            // For now, let's just pre-select it in the spinner
            if ("Buyer".equals(preSelectedRole)) {
                binding.roleSpinner.setSelection(0); // Assuming Buyer is index 0
            } else if ("Farmer".equals(preSelectedRole)) {
                binding.roleSpinner.setSelection(1); // Assuming Farmer is index 1
            }
        }

        binding.registerBtn.setOnClickListener(v -> registerUser());
        binding.goToLogin.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = binding.nameInput.getText().toString().trim();
        String email = binding.emailInput.getText().toString().trim();
        String password = binding.passwordInput.getText().toString().trim();
        String role = binding.roleSpinner.getSelectedItem().toString();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String uid = mAuth.getCurrentUser().getUid();
                User user = new User(uid, name, email, role);
                saveUserToFirestore(user);
            } else {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUserToFirestore(User user) {
        db.collection("users").document(user.getUserId()).set(user).addOnSuccessListener(aVoid -> {
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(RegisterActivity.this, MainActivity.class)); // Placeholder
            finish();
        }).addOnFailureListener(e -> {
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
