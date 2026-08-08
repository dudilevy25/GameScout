package com.example.gamescout.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.gamescout.databinding.ItemRecommendationBinding;
import com.example.gamescout.model.Game;
import com.example.gamescout.model.GameRecommendation;
import java.util.ArrayList;
import java.util.List;

public class RecommendationAdapter extends RecyclerView.Adapter<RecommendationAdapter.RecommendationViewHolder> {

    private final List<GameRecommendation> recommendations = new ArrayList<>();
    private final OnRecommendationClickListener listener;

    public interface OnRecommendationClickListener {
        void onGameClick(Game game);
    }

    public RecommendationAdapter(OnRecommendationClickListener listener) {
        this.listener = listener;
    }

    public void setRecommendations(List<GameRecommendation> recommendations) {
        this.recommendations.clear();
        this.recommendations.addAll(recommendations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecommendationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecommendationBinding binding = ItemRecommendationBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new RecommendationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecommendationViewHolder holder, int position) {
        holder.bind(recommendations.get(position));
    }

    @Override
    public int getItemCount() {
        return recommendations.size();
    }

    class RecommendationViewHolder extends RecyclerView.ViewHolder {
        private final ItemRecommendationBinding binding;

        public RecommendationViewHolder(ItemRecommendationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(GameRecommendation recommendation) {
            Game game = recommendation.getGame();
            binding.gameTitle.setText(game.getTitle());
            binding.gameGenre.setText("Genre: " + game.getGenre());
            binding.gamePlatform.setText("Platform: " + game.getPlatform());
            binding.gameReleaseDate.setText("Released: " + game.getRelease_date());
            binding.matchPercentage.setText(recommendation.getScore() + "% Match");

            Glide.with(binding.gameThumbnail.getContext())
                    .load(game.getThumbnail())
                    .into(binding.gameThumbnail);

            binding.getRoot().setOnClickListener(v -> listener.onGameClick(game));
        }
    }
}
