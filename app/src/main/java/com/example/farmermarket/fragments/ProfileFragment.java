package com.example.farmermarket.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.farmermarket.RoleSelectionActivity;
import com.example.farmermarket.databinding.FragmentProfileBinding;
import com.example.farmermarket.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private FirebaseFirestore db;
    private String uid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        fetchUserProfile();

        binding.updateBtn.setOnClickListener(v -> updateProfile());
        binding.logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(getContext(), RoleSelectionActivity.class));
            getActivity().finish();
        });
    }

    private void fetchUserProfile() {
        db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            User user = documentSnapshot.toObject(User.class);
            if (user != null) {
                binding.userName.setText(user.getName());
                binding.userEmail.setText(user.getEmail());
                binding.phoneInput.setText(user.getPhone());
                binding.addressInput.setText(user.getAddress());
            }
        });
    }

    private void updateProfile() {
        String phone = binding.phoneInput.getText().toString();
        String address = binding.addressInput.getText().toString();

        Map<String, Object> updates = new HashMap<>();
        updates.put("phone", phone);
        updates.put("address", address);

        db.collection("users").document(uid).update(updates).addOnSuccessListener(aVoid -> {
            Toast.makeText(getContext(), "Profile Updated", Toast.LENGTH_SHORT).show();
        });
    }
}
