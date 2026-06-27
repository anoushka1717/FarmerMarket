package com.example.farmermarket;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                checkRoleAndRedirect(user.getUid());
            } else {
                startActivity(new Intent(SplashActivity.this, RoleSelectionActivity.class));
                finish();
            }
        }, 2000);
    }

    private void checkRoleAndRedirect(String uid) {
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            if ("Admin".equals(user.getRole())) {
                                startActivity(new Intent(SplashActivity.this, AdminDashboardActivity.class));
                            } else {
                                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                            }
                            finish();
                        }
                    } else {
                        // User exists in Auth but not in Firestore? Go to selection.
                        startActivity(new Intent(SplashActivity.this, RoleSelectionActivity.class));
                        finish();
                    }
                }).addOnFailureListener(e -> {
                    startActivity(new Intent(SplashActivity.this, RoleSelectionActivity.class));
                    finish();
                });
    }
}
