package com.example.farmermarket;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityOrderDetailBinding;
import com.example.farmermarket.model.Order;
import com.example.farmermarket.model.User;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;

public class OrderDetailActivity extends AppCompatActivity {

    private ActivityOrderDetailBinding binding;
    private String orderId;
    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getStringExtra("orderId");
        if (orderId != null) {
            fetchOrderDetails();
        }

        binding.acceptBtn.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Accept Order")
                    .setMessage("Are you sure you want to accept this order?")
                    .setPositiveButton("Yes", (dialog, which) -> showDatePicker())
                    .setNegativeButton("No", null)
                    .show();
        });

        binding.rejectBtn.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Reject Order")
                    .setMessage("Are you sure you want to reject this order?")
                    .setPositiveButton("Yes", (dialog, which) -> updateStatus("Rejected", null))
                    .setNegativeButton("No", null)
                    .show();
        });

        binding.deliveredBtn.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Mark as Delivered")
                    .setMessage("Are you sure this order has been delivered?")
                    .setPositiveButton("Yes", (dialog, which) -> updateStatus("Delivered", currentOrder.getDeliveryDate()))
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void fetchOrderDetails() {
        FirebaseFirestore.getInstance().collection("orders").document(orderId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    currentOrder = documentSnapshot.toObject(Order.class);
                    if (currentOrder != null) {
                        displayOrderInfo();
                        fetchBuyerDetails(currentOrder.getBuyerId());
                    }
                });
    }

    private void displayOrderInfo() {
        binding.productName.setText(currentOrder.getProductName());
        binding.orderPrice.setText("₹" + currentOrder.getTotalPrice());
        
        if ("Pending".equals(currentOrder.getStatus())) {
            binding.actionButtons.setVisibility(View.VISIBLE);
            binding.deliveredBtn.setVisibility(View.GONE);
            binding.deliveryDateDisplay.setVisibility(View.GONE);
        } else if ("Accepted".equals(currentOrder.getStatus())) {
            binding.actionButtons.setVisibility(View.GONE);
            binding.deliveredBtn.setVisibility(View.VISIBLE);
            binding.deliveryDateDisplay.setVisibility(View.VISIBLE);
            String statusText = "Status: Accepted";
            if (currentOrder.getDeliveryDate() != null) {
                statusText += "\nExpected Delivery: " + currentOrder.getDeliveryDate();
            }
            binding.deliveryDateDisplay.setText(statusText);
        } else {
            binding.actionButtons.setVisibility(View.GONE);
            binding.deliveredBtn.setVisibility(View.GONE);
            binding.deliveryDateDisplay.setVisibility(View.VISIBLE);
            String statusText = "Status: " + currentOrder.getStatus();
            if (currentOrder.getDeliveryDate() != null) {
                statusText += "\nDelivery Date: " + currentOrder.getDeliveryDate();
            }
            binding.deliveryDateDisplay.setText(statusText);
        }
    }

    private void fetchBuyerDetails(String buyerId) {
        FirebaseFirestore.getInstance().collection("users").document(buyerId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    User user = documentSnapshot.toObject(User.class);
                    if (user != null) {
                        String details = "Name: " + user.getName() + "\n" +
                                "Email: " + user.getEmail() + "\n" +
                                "Phone: " + (user.getPhone() != null ? user.getPhone() : "Not provided") + "\n" +
                                "Address: " + (user.getAddress() != null ? user.getAddress() : "Not provided") + "\n\n" +
                                "Order Info:\n" +
                                "Quantity: " + currentOrder.getQuantity() + "\n" +
                                "Payment Method: " + currentOrder.getPaymentMethod();
                        binding.buyerDetails.setText(details);
                    }
                });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = dayOfMonth + "/" + (month + 1) + "/" + year;
            updateStatus("Accepted", date);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.setTitle("Select Delivery Date");
        datePickerDialog.show();
    }

    private void updateStatus(String status, String deliveryDate) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("orders").document(orderId)
                .update("status", status, "deliveryDate", deliveryDate)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Order " + status, Toast.LENGTH_SHORT).show();
                    sendNotificationToBuyer(currentOrder.getBuyerId(), status);
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void sendNotificationToBuyer(String buyerId, String status) {
        FirebaseFirestore.getInstance().collection("users").document(buyerId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String token = documentSnapshot.getString("fcmToken");
                        if (token != null && !token.isEmpty()) {
                            String message = "Your order for " + currentOrder.getProductName() + " has been " + status.toLowerCase();
                            FcmNotificationsSender sender = new FcmNotificationsSender(token,
                                    "Order Update",
                                    message,
                                    getApplicationContext());
                            sender.SendNotifications();
                        }
                    }
                });
    }
}
