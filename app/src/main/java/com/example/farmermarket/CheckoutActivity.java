package com.example.farmermarket;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityCheckoutBinding;
import com.example.farmermarket.model.Order;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class CheckoutActivity extends AppCompatActivity {

    private ActivityCheckoutBinding binding;
    private String productId, productName, farmerId;
    private double unitPrice, totalAmount;
    private int quantity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        productId = getIntent().getStringExtra("productId");
        productName = getIntent().getStringExtra("productName");
        farmerId = getIntent().getStringExtra("farmerId");
        unitPrice = getIntent().getDoubleExtra("price", 0.0);
        quantity = getIntent().getIntExtra("quantity", 1);

        totalAmount = unitPrice * quantity;
        binding.totalAmountValue.setText("₹" + totalAmount);

        binding.paymentRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            binding.placeOrderBtn.setVisibility(View.VISIBLE);
        });

        binding.placeOrderBtn.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {
        int selectedId = binding.paymentRadioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) return;

        RadioButton selectedRb = findViewById(selectedId);
        String paymentMethod = selectedRb.getText().toString();

        String buyerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String orderId = FirebaseFirestore.getInstance().collection("orders").document().getId();

        Order order = new Order();
        order.setOrderId(orderId);
        order.setProductId(productId);
        order.setProductName(productName);
        order.setBuyerId(buyerId);
        order.setFarmerId(farmerId);
        order.setTotalPrice(totalAmount);
        order.setQuantity(quantity);
        order.setPaymentMethod(paymentMethod);
        order.setStatus("Pending");
        order.setTimestamp(System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("orders").document(orderId).set(order)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Order Placed Successfully", Toast.LENGTH_SHORT).show();
                    sendNotificationToFarmer(farmerId, productName);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to place order: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void sendNotificationToFarmer(String farmerId, String productName) {
        FirebaseFirestore.getInstance().collection("users").document(farmerId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String token = documentSnapshot.getString("fcmToken");
                        if (token != null && !token.isEmpty()) {
                            FcmNotificationsSender sender = new FcmNotificationsSender(token,
                                    "New Order Received!",
                                    "Someone ordered " + productName,
                                    getApplicationContext());
                            sender.SendNotifications();
                        }
                    }
                });
    }
}
