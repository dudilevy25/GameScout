package com.example.gamescout.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.gamescout.MainActivity;
import com.example.gamescout.R;
import com.example.gamescout.databinding.FragmentProfileBinding;
import com.example.gamescout.model.Game;
import com.example.gamescout.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";
    private FragmentProfileBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadUserProfile();
        loadUserStats();

        binding.logoutButton.setOnClickListener(v -> logout());
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (isAdded() && documentSnapshot.exists()) {
                            User user = documentSnapshot.toObject(User.class);
                            if (user != null) {
                                Log.d(TAG, "Loaded profile for: " + user.getUsername());
                                binding.usernameText.setText(user.getUsername());
                                binding.emailText.setText(user.getEmail());
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (isAdded()) {
                            Log.e(TAG, "Error loading profile", e);
                            Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void loadUserStats() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        String uid = currentUser.getUid();

        // Fetch Favorites Count and Most Frequent Genre
        db.collection("users").document(uid).collection("favorites").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (isAdded()) {
                        int count = queryDocumentSnapshots.size();
                        binding.favoritesCount.setText(String.valueOf(count));

                        HashMap<String, Integer> genreMap = new HashMap<>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Game game = doc.toObject(Game.class);
                            if (game.getGenre() != null) {
                                genreMap.put(game.getGenre(), genreMap.getOrDefault(game.getGenre(), 0) + 1);
                            }
                        }

                        String topGenre = getString(R.string.none);
                        int max = 0;
                        for (Map.Entry<String, Integer> entry : genreMap.entrySet()) {
                            if (entry.getValue() > max) {
                                max = entry.getValue();
                                topGenre = entry.getKey();
                            }
                        }
                        binding.topGenreText.setText(topGenre);
                    }
                });

        // Fetch Reviews Count
        db.collection("reviews").whereEqualTo("userId", uid).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (isAdded()) {
                        binding.reviewsCount.setText(String.valueOf(queryDocumentSnapshots.size()));
                    }
                });
    }

    private void logout() {
        mAuth.signOut();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showLogin();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
