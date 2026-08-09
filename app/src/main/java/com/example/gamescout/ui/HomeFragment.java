package com.example.gamescout.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gamescout.R;
import com.example.gamescout.adapter.GameAdapter;
import com.example.gamescout.api.RetrofitClient;
import com.example.gamescout.databinding.FragmentHomeBinding;
import com.example.gamescout.model.Game;
import com.example.gamescout.util.FavoritesManager;
import com.example.gamescout.util.RecommendationEngine;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements GameAdapter.OnGameClickListener {

    private static final String TAG = "HomeFragment";
    private FragmentHomeBinding binding;
    private List<Game> allGames = new ArrayList<>();
    private List<Game> displayedGames = new ArrayList<>();
    private GameAdapter adapter;
    private FavoritesManager favoritesManager;

    private String currentQuery = "";
    private String selectedGenre = "all";
    private String selectedPlatform = "all";
    private String selectedYear = "";
    private String favoriteGenre = "all";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        favoritesManager = new FavoritesManager();
        setupRecyclerView();
        loadGames();

        binding.retryButton.setOnClickListener(v -> loadGames());

        binding.surpriseMeButton.setOnClickListener(v -> surpriseMe());

        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.filterButton.setOnClickListener(v -> showFilterBottomSheet());
    }

    private void showFilterBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.layout_filter_bottom_sheet, null);
        bottomSheetDialog.setContentView(view);

        ChipGroup genreChipGroup = view.findViewById(R.id.genre_chip_group_bs);
        ChipGroup platformChipGroup = view.findViewById(R.id.platform_chip_group_bs);
        android.widget.EditText yearEditText = view.findViewById(R.id.year_edit_text_bs);
        android.widget.Button applyButton = view.findViewById(R.id.apply_filters_button);

        // Pre-select current genre
        if (selectedGenre.equalsIgnoreCase("shooter")) {
            genreChipGroup.check(R.id.chip_shooter_bs);
        } else if (selectedGenre.equalsIgnoreCase("mmorpg")) {
            genreChipGroup.check(R.id.chip_mmorpg_bs);
        } else if (selectedGenre.equalsIgnoreCase("strategy")) {
            genreChipGroup.check(R.id.chip_strategy_bs);
        } else if (selectedGenre.equalsIgnoreCase("racing")) {
            genreChipGroup.check(R.id.chip_racing_bs);
        } else if (selectedGenre.equalsIgnoreCase("sports")) {
            genreChipGroup.check(R.id.chip_sports_bs);
        } else {
            genreChipGroup.check(R.id.chip_all_bs);
        }

        if (selectedPlatform.equalsIgnoreCase("pc")) {
            platformChipGroup.check(R.id.chip_pc_bs);
        } else if (selectedPlatform.equalsIgnoreCase("browser")) {
            platformChipGroup.check(R.id.chip_browser_bs);
        } else {
            platformChipGroup.check(R.id.chip_platform_all_bs);
        }
        yearEditText.setText(selectedYear);

        applyButton.setOnClickListener(v -> {
            // Get genre
            int checkedGenreId = genreChipGroup.getCheckedChipId();
            if (checkedGenreId == R.id.chip_shooter_bs) {
                selectedGenre = "shooter";
            } else if (checkedGenreId == R.id.chip_mmorpg_bs) {
                selectedGenre = "mmorpg";
            } else if (checkedGenreId == R.id.chip_strategy_bs) {
                selectedGenre = "strategy";
            } else if (checkedGenreId == R.id.chip_racing_bs) {
                selectedGenre = "racing";
            } else if (checkedGenreId == R.id.chip_sports_bs) {
                selectedGenre = "sports";
            } else {
                selectedGenre = "all";
            }

            // Get platform
            int checkedPlatformId = platformChipGroup.getCheckedChipId();
            if (checkedPlatformId == R.id.chip_pc_bs) {
                selectedPlatform = "pc";
            } else if (checkedPlatformId == R.id.chip_browser_bs) {
                selectedPlatform = "browser";
            } else {
                selectedPlatform = "all";
            }

            selectedYear = yearEditText.getText().toString();
            
            Log.d(TAG, "Applied filters: Genre=" + selectedGenre + ", Platform=" + selectedPlatform + ", Year=" + selectedYear);
            applyFilters();
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.show();
    }

    private void setupRecyclerView() {
        adapter = new GameAdapter(displayedGames, this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void loadGames() {
        showLoading();
        RetrofitClient.getApiService().getGames().enqueue(new Callback<List<Game>>() {
            @Override
            public void onResponse(Call<List<Game>> call, Response<List<Game>> response) {
                if (isAdded() && binding != null) {
                    if (response.isSuccessful() && response.body() != null) {
                        allGames = response.body();
                        Log.d(TAG, "Successfully loaded " + allGames.size() + " games from API");
                        loadFavoritesAndApplyFilters();
                        showContent();
                    } else {
                        Log.e(TAG, "Failed to load games: " + response.code());
                        showError();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Game>> call, Throwable t) {
                if (isAdded() && binding != null) {
                    Log.e(TAG, "Error fetching games", t);
                    showError();
                }
            }
        });
    }

    private void loadFavoritesAndApplyFilters() {
        favoritesManager.getFavorites(favorites -> {
            if (isAdded() && binding != null) {
                Set<Integer> favoriteIds = new HashSet<>();
                HashMap<String, Integer> genreCount = new HashMap<>();

                for (Game game : favorites) {
                    favoriteIds.add(game.getId());
                    if (game.getGenre() != null) {
                        genreCount.put(game.getGenre(), genreCount.getOrDefault(game.getGenre(), 0) + 1);
                    }
                }

                // Determine the most favorite genre
                String topGenre = "all";
                int max = 0;
                for (Map.Entry<String, Integer> entry : genreCount.entrySet()) {
                    if (entry.getValue() > max) {
                        max = entry.getValue();
                        topGenre = entry.getKey();
                    }
                }
                favoriteGenre = topGenre;
                Log.d(TAG, "Detected favorite genre for recommendations: " + favoriteGenre);

                if (adapter != null) {
                    adapter.setFavoriteIds(favoriteIds);
                }
                applyFilters();
            }
        });
    }

    private void surpriseMe() {
        if (allGames.isEmpty()) {
            Toast.makeText(getContext(), "Games still loading...", Toast.LENGTH_SHORT).show();
            return;
        }

        List<RecommendationEngine.ScoredGame> recommendations;
        
        // If filters are active, pick from displayed games
        if (!selectedGenre.equalsIgnoreCase("all") || !selectedPlatform.equalsIgnoreCase("all") || !currentQuery.isEmpty()) {
            if (displayedGames.isEmpty()) {
                Toast.makeText(getContext(), "No games match your current filters", Toast.LENGTH_SHORT).show();
                return;
            }
            int randomIndex = new Random().nextInt(displayedGames.size());
            openGameDetails(displayedGames.get(randomIndex));
        } else {
            // Use smart recommendations based on user history
            recommendations = RecommendationEngine.recommend(allGames, favoriteGenre, "all");
            
            // Pick a random game from the top 10 results to keep it surprising
            int limit = Math.min(10, recommendations.size());
            if (limit > 0) {
                int randomIndex = new Random().nextInt(limit);
                openGameDetails(recommendations.get(randomIndex).getGame());
                Log.d(TAG, "Surprise Me: Recommended a " + favoriteGenre + " game");
            } else {
                // Fallback to absolute random if no recommendations
                int randomIndex = new Random().nextInt(allGames.size());
                openGameDetails(allGames.get(randomIndex));
            }
        }
    }

    private void applyFilters() {
        String query = currentQuery.toLowerCase();
        
        List<Game> filtered = new ArrayList<>();
        for (Game g : allGames) {
            boolean matchesQuery = g.getTitle().toLowerCase().contains(query);
            boolean matchesGenre = selectedGenre.equalsIgnoreCase("all") || 
                                   g.getGenre().equalsIgnoreCase(selectedGenre);
            boolean matchesPlatform = selectedPlatform.equalsIgnoreCase("all") || 
                                      g.getPlatform().toLowerCase().contains(selectedPlatform.toLowerCase());
            boolean matchesYear = selectedYear.isEmpty() || 
                                  (g.getRelease_date() != null && g.getRelease_date().contains(selectedYear));
            
            if (matchesQuery && matchesGenre && matchesPlatform && matchesYear) {
                filtered.add(g);
            }
        }
        
        displayedGames.clear();
        displayedGames.addAll(filtered);
        if (adapter != null) {
            adapter.updateList(filtered);
        }
    }

    private void showLoading() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.recyclerView.setVisibility(View.GONE);
        binding.errorTextView.setVisibility(View.GONE);
        binding.retryButton.setVisibility(View.GONE);
    }

    private void showContent() {
        binding.progressBar.setVisibility(View.GONE);
        binding.recyclerView.setVisibility(View.VISIBLE);
        binding.errorTextView.setVisibility(View.GONE);
        binding.retryButton.setVisibility(View.GONE);
    }

    private void showError() {
        binding.progressBar.setVisibility(View.GONE);
        binding.recyclerView.setVisibility(View.GONE);
        binding.errorTextView.setVisibility(View.VISIBLE);
        binding.retryButton.setVisibility(View.VISIBLE);
    }

    @Override
    public void onGameClick(Game game) {
        openGameDetails(game);
    }

    @Override
    public void onFavoriteClick(Game game) {
        favoritesManager.isFavorite(game.getId(), isFavorite -> {
            if (isFavorite) {
                favoritesManager.removeFavorite(game.getId(), (success, message) -> {
                    if (success && isAdded() && binding != null) {
                        Toast.makeText(getContext(), "Removed from favorites", Toast.LENGTH_SHORT).show();
                        loadFavoritesAndApplyFilters();
                    }
                });
            } else {
                favoritesManager.addFavorite(game, (success, message) -> {
                    if (success && isAdded() && binding != null) {
                        Toast.makeText(getContext(), "Added to favorites", Toast.LENGTH_SHORT).show();
                        loadFavoritesAndApplyFilters();
                    }
                });
            }
        });
    }

    private void openGameDetails(Game game) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, GameDetailsFragment.newInstance(game.getId()))
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) {
            loadFavoritesAndApplyFilters();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
