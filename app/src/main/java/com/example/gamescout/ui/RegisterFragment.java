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

import com.example.gamescout.R;
import com.example.gamescout.databinding.FragmentRegisterBinding;
import com.example.gamescout.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterFragment extends Fragment {

    private static final String TAG = "RegisterFragment";
    private FragmentRegisterBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        binding.btnRegister.setOnClickListener(v -> registerUser());

        binding.tvLogin.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new LoginFragment())
                    .commit();
        });
    }

    private void registerUser() {
        if (binding.etUsername.getText() == null || binding.etEmail.getText() == null || binding.etPassword.getText() == null) return;

        String username = binding.etUsername.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(getContext(), getString(R.string.empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnRegister.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnRegister.setText("");

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            Log.d(TAG, "Auth user created: " + email);
                            saveUserToFirestore(firebaseUser.getUid(), username, email);
                        } else {
                            handleFailure(getString(R.string.register_failed));
                        }
                    } else {
                        Log.e(TAG, "Auth creation failed", task.getException());
                        handleFailure(task.getException() != null ? task.getException().getMessage() : getString(R.string.register_failed));
                    }
                });
    }

    private void saveUserToFirestore(String uid, String username, String email) {
        User user = new User(uid, username, email, System.currentTimeMillis());

        db.collection("users").document(uid)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    if (isAdded()) {
                        Log.d(TAG, "User profile saved to Firestore: " + username);
                        Toast.makeText(getContext(), getString(R.string.register_success), Toast.LENGTH_SHORT).show();
                        navigateToHome();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save user profile", e);
                    handleFailure(e.getMessage());
                });
    }

    private void handleFailure(String message) {
        if (isAdded()) {
            binding.btnRegister.setEnabled(true);
            binding.progressBar.setVisibility(View.GONE);
            binding.btnRegister.setText(R.string.register_button);
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToHome() {
        if (getActivity() instanceof com.example.gamescout.MainActivity) {
            ((com.example.gamescout.MainActivity) getActivity()).loadFragment(new HomeFragment());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
