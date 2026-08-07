package com.example.gamescout.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.gamescout.R;
import com.example.gamescout.adapter.GameAdapter;
import com.example.gamescout.databinding.FragmentFavoritesBinding;
import com.example.gamescout.model.Game;
import com.example.gamescout.util.FavoritesManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoritesFragment extends Fragment implements GameAdapter.OnGameClickListener {

    private FragmentFavoritesBinding binding;
    private FavoritesManager favoritesManager;
    private List<Game> favoriteGames = new ArrayList<>();
    private GameAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        favoritesManager = new FavoritesManager();
        setupRecyclerView();
        loadFavorites();
    }

    private void setupRecyclerView() {
        adapter = new GameAdapter(favoriteGames, this);
        binding.favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.favoritesRecyclerView.setAdapter(adapter);
    }

    private void loadFavorites() {
        favoritesManager.getFavorites(favorites -> {
            if (isAdded() && binding != null) {
                favoriteGames.clear();
                favoriteGames.addAll(favorites);
                
                Set<Integer> favoriteIds = new HashSet<>();
                for (Game game : favorites) {
                    favoriteIds.add(game.getId());
                }
                adapter.setFavoriteIds(favoriteIds);

                if (favoriteGames.isEmpty()) {
                    binding.emptyFavoritesText.setVisibility(View.VISIBLE);
                    binding.favoritesRecyclerView.setVisibility(View.GONE);
                } else {
                    binding.emptyFavoritesText.setVisibility(View.GONE);
                    binding.favoritesRecyclerView.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    @Override
    public void onGameClick(Game game) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, GameDetailsFragment.newInstance(game.getId()))
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onFavoriteClick(Game game) {
        favoritesManager.removeFavorite(game.getId(), (success, message) -> {
            if (success && isAdded() && binding != null) {
                loadFavorites();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
