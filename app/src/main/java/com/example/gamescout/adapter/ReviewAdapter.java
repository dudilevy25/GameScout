package com.example.gamescout.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gamescout.databinding.ItemReviewBinding;
import com.example.gamescout.model.Review;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final List<Review> reviewList;
    private final String currentUserId;
    private final OnReviewClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public interface OnReviewClickListener {
        void onEditClick(Review review);
        void onDeleteClick(Review review);
    }

    public ReviewAdapter(List<Review> reviewList, String currentUserId, OnReviewClickListener listener) {
        this.reviewList = reviewList;
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReviewBinding binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ReviewViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);
        holder.bind(review);
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    class ReviewViewHolder extends RecyclerView.ViewHolder {
        private final ItemReviewBinding binding;

        public ReviewViewHolder(ItemReviewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Review review) {
            binding.tvUsername.setText(review.getUsername());
            binding.rbRating.setRating(review.getRating());
            binding.tvComment.setText(review.getComment());
            binding.tvDate.setText(dateFormat.format(new Date(review.getCreatedAt())));

            if (currentUserId != null && currentUserId.equals(review.getUserId())) {
                binding.layoutActions.setVisibility(View.VISIBLE);
                binding.btnEdit.setOnClickListener(v -> listener.onEditClick(review));
                binding.btnDelete.setOnClickListener(v -> listener.onDeleteClick(review));
            } else {
                binding.layoutActions.setVisibility(View.GONE);
            }
        }
    }
}
