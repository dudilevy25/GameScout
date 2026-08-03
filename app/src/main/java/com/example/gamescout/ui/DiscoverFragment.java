package com.example.gamescout.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gamescout.R;
import com.example.gamescout.adapter.RecommendationAdapter;
import com.example.gamescout.api.RetrofitClient;
import com.example.gamescout.databinding.FragmentDiscoverBinding;
import com.example.gamescout.model.Game;
import com.example.gamescout.model.GameRecommendation;
import com.example.gamescout.util.RecommendationEngine;
import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DiscoverFragment extends Fragment implements RecommendationAdapter.OnRecommendationClickListener {

    private FragmentDiscoverBinding binding;
    private List<Game> allGames = new ArrayList<>();
    private RecommendationAdapter adapter;
    private List<GameRecommendation> lastRecommendations = new ArrayList<>();
    private String topGenre = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDiscoverBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        loadGames();
        loadFavoritesAndPersonalize();

        binding.btnFindGames.setOnClickListener(v -> performRecommendation());
        binding.btnSurpriseMe.setOnClickListener(v -> surpriseMe());
    }

    private void setupRecyclerView() {
        adapter = new RecommendationAdapter(this);
        binding.recommendationsRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recommendationsRecycler.setAdapter(adapter);
    }

    private void loadGames() {
        RetrofitClient.getApiService().getGames().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Game>> call, Response<List<Game>> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    allGames = response.body();
                    if (topGenre != null && lastRecommendations.isEmpty()) {
                        showPersonalizedRecommendations();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Game>> call, Throwable t) {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Failed to load games", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadFavoritesAndPersonalize() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseFirestore.getInstance().collection("users").document(uid).collection("favorites").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (isAdded() && !queryDocumentSnapshots.isEmpty()) {
                        HashMap<String, Integer> genreMap = new HashMap<>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Game game = doc.toObject(Game.class);
                            if (game.getGenre() != null) {
                                genreMap.put(game.getGenre(), genreMap.getOrDefault(game.getGenre(), 0) + 1);
                            }
                        }

                        int max = 0;
                        for (Map.Entry<String, Integer> entry : genreMap.entrySet()) {
                            if (entry.getValue() > max) {
                                max = entry.getValue();
                                topGenre = entry.getKey();
                            }
                        }

                        if (!allGames.isEmpty()) {
                            showPersonalizedRecommendations();
                        }
                    }
                });
    }

    private void showPersonalizedRecommendations() {
        if (topGenre == null || allGames.isEmpty()) return;

        binding.personalizedTitle.setVisibility(View.VISIBLE);
        binding.personalizedMessage.setVisibility(View.VISIBLE);
        binding.personalizedMessage.setText(getString(R.string.personalized_message, topGenre));

        lastRecommendations = RecommendationEngine.recommend(allGames, topGenre, "Any", -1);
        adapter.setRecommendations(lastRecommendations);
        binding.resultsTitle.setVisibility(View.VISIBLE);
    }

    private void performRecommendation() {
        if (allGames.isEmpty()) {
            Toast.makeText(getContext(), "Games still loading...", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.personalizedTitle.setVisibility(View.GONE);
        binding.personalizedMessage.setVisibility(View.GONE);

        String genre = "Any";
        int checkedGenreId = binding.genreChipGroup.getCheckedChipId();
        if (checkedGenreId != View.NO_ID) {
            Chip chip = binding.genreChipGroup.findViewById(checkedGenreId);
            genre = chip.getText().toString();
        }

        String platform = "Any";
        int checkedPlatformId = binding.platformChipGroup.getCheckedChipId();
        if (checkedPlatformId != View.NO_ID) {
            Chip chip = binding.platformChipGroup.findViewById(checkedPlatformId);
            platform = chip.getText().toString();
        }

        int year = -1;
        if (binding.yearInput.getText() != null) {
            String yearStr = binding.yearInput.getText().toString();
            if (!yearStr.isEmpty()) {
                try {
                    year = Integer.parseInt(yearStr);
                } catch (NumberFormatException ignored) {}
            }
        }

        lastRecommendations = RecommendationEngine.recommend(allGames, genre, platform, year);
        adapter.setRecommendations(lastRecommendations);
        binding.resultsTitle.setVisibility(View.VISIBLE);
    }

    private void surpriseMe() {
        if (lastRecommendations.isEmpty()) {
            // If no recommendations yet, pick from all games
            if (allGames.isEmpty()) {
                Toast.makeText(getContext(), "No games available", Toast.LENGTH_SHORT).show();
                return;
            }
            int randomIndex = new Random().nextInt(allGames.size());
            openGameDetails(allGames.get(randomIndex));
        } else {
            // Pick from top 10 or all if less than 10
            int limit = Math.min(10, lastRecommendations.size());
            int randomIndex = new Random().nextInt(limit);
            openGameDetails(lastRecommendations.get(randomIndex).getGame());
        }
    }

    @Override
    public void onGameClick(Game game) {
        openGameDetails(game);
    }

    private void openGameDetails(Game game) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, GameDetailsFragment.newInstance(game.getId()))
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
