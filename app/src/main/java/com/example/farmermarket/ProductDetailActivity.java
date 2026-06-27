package com.example.farmermarket;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.farmermarket.databinding.ActivityProductDetailBinding;
import com.example.farmermarket.model.Order;
import com.example.farmermarket.model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProductDetailActivity extends AppCompatActivity {

    private ActivityProductDetailBinding binding;
    private String productId;
    private Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        productId = getIntent().getStringExtra("productId");
        if (productId != null) {
            fetchProductDetails();
        }

        binding.buyNowBtn.setOnClickListener(v -> placeOrder());
    }

    private void fetchProductDetails() {
        FirebaseFirestore.getInstance().collection("products").document(productId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    product = documentSnapshot.toObject(Product.class);
                    if (product != null) {
                        displayProduct();
                    }
                });
    }

    private void displayProduct() {
        binding.productName.setText(product.getName());
        binding.productPrice.setText("₹" + product.getPrice());
        binding.productQuantity.setText("Available: " + product.getQuantity());
        binding.productLocation.setText("Location: " + product.getLocation());
        binding.productDesc.setText(product.getDescription());

        Glide.with(this).load(product.getImageUrl()).into(binding.productImage);
    }

    private void placeOrder() {
        if (product == null) return;

        String quantityStr = binding.quantityInput.getText().toString().trim();
        if (quantityStr.isEmpty()) {
            Toast.makeText(this, "Please enter quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = Integer.parseInt(quantityStr);
        if (quantity <= 0) {
            Toast.makeText(this, "Quantity must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        android.content.Intent intent = new android.content.Intent(this, CheckoutActivity.class);
        intent.putExtra("productId", product.getProductId());
        intent.putExtra("productName", product.getName());
        intent.putExtra("farmerId", product.getFarmerId());
        intent.putExtra("price", product.getPrice());
        intent.putExtra("quantity", quantity);
        startActivity(intent);
    }
}
