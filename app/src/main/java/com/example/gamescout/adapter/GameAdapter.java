package com.example.gamescout.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.gamescout.R;
import com.example.gamescout.databinding.ItemGameBinding;
import com.example.gamescout.model.Game;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private final List<Game> games;
    private final OnGameClickListener listener;
    private Set<Integer> favoriteIds = new HashSet<>();

    public interface OnGameClickListener {
        void onGameClick(Game game);
        void onFavoriteClick(Game game);
    }

    public GameAdapter(List<Game> games, OnGameClickListener listener) {
        this.games = games;
        this.listener = listener;
    }

    public void setFavoriteIds(Set<Integer> favoriteIds) {
        this.favoriteIds = favoriteIds;
        notifyDataSetChanged();
    }

    public void updateList(List<Game> newList) {
        games.clear();
        games.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGameBinding binding = ItemGameBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new GameViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        holder.bind(games.get(position));
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    class GameViewHolder extends RecyclerView.ViewHolder {
        private final ItemGameBinding binding;

        public GameViewHolder(ItemGameBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Game game) {
            binding.gameTitle.setText(game.getTitle());
            binding.gameGenre.setText("Genre: " + game.getGenre());
            binding.gamePlatform.setText("Platform: " + game.getPlatform());
            binding.gameReleaseDate.setText("Released: " + game.getRelease_date());

            Glide.with(binding.gameThumbnail.getContext())
                    .load(game.getThumbnail())
                    .into(binding.gameThumbnail);

            if (favoriteIds.contains(game.getId())) {
                binding.favoriteIcon.setImageResource(R.drawable.ic_favorite);
            } else {
                binding.favoriteIcon.setImageResource(R.drawable.ic_favorite_border);
            }

            binding.getRoot().setOnClickListener(v -> listener.onGameClick(game));
            binding.favoriteIcon.setOnClickListener(v -> listener.onFavoriteClick(game));
        }
    }
}
