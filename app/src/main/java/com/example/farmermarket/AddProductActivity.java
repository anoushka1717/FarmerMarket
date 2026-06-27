package com.example.farmermarket;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.farmermarket.databinding.ActivityAddProductBinding;
import com.example.farmermarket.model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class AddProductActivity extends AppCompatActivity {

    private ActivityAddProductBinding binding;
    private Uri imageUri;
    private FirebaseStorage storage;
    private FirebaseFirestore db;
    private boolean isEditing = false;
    private String productIdToEdit;
    private String existingImageUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Explicitly using the standard bucket name for the free plan
        storage = FirebaseStorage.getInstance("gs://farmer-market-58c4e.appspot.com");
        db = FirebaseFirestore.getInstance();

        isEditing = getIntent().getBooleanExtra("isEditing", false);
        if (isEditing) {
            productIdToEdit = getIntent().getStringExtra("productId");
            binding.uploadBtn.setText("Update Product");
            fetchProductData();
        }

        binding.productImage.setOnClickListener(v -> selectImage());
        binding.uploadBtn.setOnClickListener(v -> uploadProduct());
    }

    private void fetchProductData() {
        db.collection("products").document(productIdToEdit).get()
                .addOnSuccessListener(documentSnapshot -> {
                    Product product = documentSnapshot.toObject(Product.class);
                    if (product != null) {
                        binding.nameInput.setText(product.getName());
                        binding.descInput.setText(product.getDescription());
                        binding.priceInput.setText(String.valueOf(product.getPrice()));
                        binding.quantityInput.setText(product.getQuantity());
                        binding.locationInput.setText(product.getLocation());
                        existingImageUrl = product.getImageUrl();
                        if (existingImageUrl != null && !existingImageUrl.isEmpty()) {
                            com.bumptech.glide.Glide.with(this).load(existingImageUrl).into(binding.productImage);
                        }
                    }
                });
    }

    private void selectImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            binding.productImage.setImageURI(imageUri);
        }
    }

    private void uploadProduct() {
        String name = binding.nameInput.getText().toString().trim();
        String desc = binding.descInput.getText().toString().trim();
        String priceStr = binding.priceInput.getText().toString().trim();
        String quantity = binding.quantityInput.getText().toString().trim();
        String location = binding.locationInput.getText().toString().trim();

        if (name.isEmpty() || desc.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        binding.progressBar.setVisibility(View.VISIBLE);

        if (imageUri != null) {
            // Upload with new image
            StorageReference ref = storage.getReference().child("product_images/" + UUID.randomUUID().toString());
            ref.putFile(imageUri).addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> {
                String imageUrl = uri.toString();
                saveToFirestore(name, desc, price, quantity, location, imageUrl);
            })).addOnFailureListener(e -> {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        } else {
            // Use existing image or empty
            saveToFirestore(name, desc, price, quantity, location, isEditing ? existingImageUrl : "");
        }
    }

    private void saveToFirestore(String name, String desc, double price, String quantity, String location, String imageUrl) {
        String productId = isEditing ? productIdToEdit : db.collection("products").document().getId();
        String farmerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Product product = new Product();
        product.setProductId(productId);
        product.setName(name);
        product.setDescription(desc);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setLocation(location);
        product.setImageUrl(imageUrl);
        product.setFarmerId(farmerId);

        db.collection("products").document(productId).set(product).addOnSuccessListener(aVoid -> {
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(this, isEditing ? "Product Updated" : "Product Added", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Firestore error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
