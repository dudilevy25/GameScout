package com.example.gamescout.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.gamescout.R;
import com.example.gamescout.adapter.ReviewAdapter;
import com.example.gamescout.api.RetrofitClient;
import com.example.gamescout.databinding.FragmentGameDetailsBinding;
import com.example.gamescout.model.Game;
import com.example.gamescout.model.GameDetails;
import com.example.gamescout.model.Review;
import com.example.gamescout.util.FavoritesManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GameDetailsFragment extends Fragment implements ReviewAdapter.OnReviewClickListener {

    private static final String TAG = "GameDetailsFragment";
    private static final String ARG_GAME_ID = "gameId";
    private int gameId;
    private FragmentGameDetailsBinding binding;
    private FavoritesManager favoritesManager;
    private GameDetails currentGameDetails;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList;
    private Review userReview;
    private String currentUsername = "Anonymous";

    public static GameDetailsFragment newInstance(int gameId) {
        GameDetailsFragment fragment = new GameDetailsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_GAME_ID, gameId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            gameId = getArguments().getInt(ARG_GAME_ID);
        }
        favoritesManager = new FavoritesManager();
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        reviewList = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGameDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupReviewsRecyclerView();
        updateFavoriteButtonState();
        loadGameDetails();
        fetchReviews();
        fetchCurrentUsername();

        binding.btnWriteReview.setOnClickListener(v -> showReviewDialog(userReview));
        
        binding.detailsShareButton.setOnClickListener(v -> shareGame());
        
        binding.detailsFavoriteButton.setOnClickListener(v -> {
            if (currentGameDetails == null) return;
            
            favoritesManager.isFavorite(gameId, isFavorite -> {
                if (isFavorite) {
                    favoritesManager.removeFavorite(gameId, (success, message) -> {
                        if (success && isAdded() && binding != null) {
                            Toast.makeText(getContext(), "Removed from favorites", Toast.LENGTH_SHORT).show();
                            updateFavoriteButtonState();
                        }
                    });
                } else {
                    Game game = new Game();
                    game.setId(currentGameDetails.getId());
                    game.setTitle(currentGameDetails.getTitle());
                    game.setThumbnail(currentGameDetails.getThumbnail());
                    game.setGenre(currentGameDetails.getGenre());
                    game.setPlatform(currentGameDetails.getPlatform());
                    game.setRelease_date(currentGameDetails.getRelease_date());
                    
                    favoritesManager.addFavorite(game, (success, message) -> {
                        if (success && isAdded() && binding != null) {
                            Toast.makeText(getContext(), "Added to favorites", Toast.LENGTH_SHORT).show();
                            updateFavoriteButtonState();
                        }
                    });
                }
            });
        });
    }

    private void updateFavoriteButtonState() {
        favoritesManager.isFavorite(gameId, isFavorite -> {
            if (isAdded() && binding != null) {
                if (isFavorite) {
                    binding.detailsFavoriteButton.setImageResource(R.drawable.ic_favorite);
                } else {
                    binding.detailsFavoriteButton.setImageResource(R.drawable.ic_favorite_border);
                }
            }
        });
    }

    private void loadGameDetails() {
        binding.detailsProgressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().getGameDetails(gameId).enqueue(new Callback<GameDetails>() {
            @Override
            public void onResponse(@NonNull Call<GameDetails> call, @NonNull Response<GameDetails> response) {
                if (isAdded() && binding != null) {
                    binding.detailsProgressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null) {
                        currentGameDetails = response.body();
                        Log.d(TAG, "Loaded details for game: " + currentGameDetails.getTitle());
                        bindData(currentGameDetails);
                    } else {
                        Log.e(TAG, "Failed to load game details: " + response.code());
                        Toast.makeText(getContext(), "Failed to load details", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<GameDetails> call, @NonNull Throwable t) {
                if (isAdded() && binding != null) {
                    binding.detailsProgressBar.setVisibility(View.GONE);
                    Log.e(TAG, "Error fetching game details", t);
                    Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void bindData(GameDetails details) {
        binding.detailsTitle.setText(details.getTitle());
        binding.detailsGenre.setText(details.getGenre());
        binding.detailsPlatform.setText(details.getPlatform());
        binding.detailsStatus.setText(details.getStatus());
        binding.detailsDeveloper.setText(details.getDeveloper());
        binding.detailsPublisher.setText(details.getPublisher());
        binding.detailsReleaseDate.setText(details.getRelease_date());
        binding.detailsDescription.setText(details.getDescription());

        Glide.with(this)
                .load(details.getThumbnail())
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.detailsImage);

        binding.visitGameButton.setOnClickListener(v -> {
            if (details.getGame_url() != null && !details.getGame_url().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(details.getGame_url()));
                startActivity(intent);
            }
        });
    }

    private void shareGame() {
        if (currentGameDetails == null) return;

        String shareText = getString(R.string.share_game_template,
                currentGameDetails.getTitle(),
                currentGameDetails.getGenre(),
                currentGameDetails.getPlatform(),
                currentGameDetails.getGame_url());

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, currentGameDetails.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_game_chooser)));
        Log.d(TAG, "Shared game: " + currentGameDetails.getTitle());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void fetchCurrentUsername() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            currentUsername = documentSnapshot.getString("username");
                        }
                    });
        }
    }

    private void setupReviewsRecyclerView() {
        FirebaseUser user = auth.getCurrentUser();
        String userId = user != null ? user.getUid() : null;
        reviewAdapter = new ReviewAdapter(reviewList, userId, this);
        binding.reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.reviewsRecyclerView.setAdapter(reviewAdapter);
    }

    private void fetchReviews() {
        db.collection("reviews")
                .whereEqualTo("gameId", gameId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    reviewList.clear();
                    userReview = null;
                    float totalRating = 0;
                    FirebaseUser currentUser = auth.getCurrentUser();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Review review = document.toObject(Review.class);
                        review.setReviewId(document.getId());
                        reviewList.add(review);
                        totalRating += review.getRating();

                        if (currentUser != null && review.getUserId().equals(currentUser.getUid())) {
                            userReview = review;
                        }
                    }

                    reviewAdapter.notifyDataSetChanged();
                    updateReviewButton();
                    updateCommunityRating(totalRating, reviewList.size());
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Error fetching reviews: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateReviewButton() {
        if (isAdded() && binding != null) {
            if (userReview != null) {
                binding.btnWriteReview.setText(R.string.edit_review);
            } else {
                binding.btnWriteReview.setText(R.string.write_review);
            }
        }
    }

    private void updateCommunityRating(float totalRating, int count) {
        if (isAdded() && binding != null) {
            if (count > 0) {
                float avg = totalRating / count;
                String ratingStr = String.format(java.util.Locale.getDefault(), "%.1f ★ (%d reviews)", avg, count);
                binding.tvCommunityRating.setText(getString(R.string.community_rating, ratingStr));
            } else {
                binding.tvCommunityRating.setText(R.string.no_reviews);
            }
        }
    }

    private void showReviewDialog(Review existingReview) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "Please login to write a review", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_review, null);
        RatingBar rbRating = dialogView.findViewById(R.id.rb_dialog_rating);
        EditText etComment = dialogView.findViewById(R.id.et_dialog_comment);

        if (existingReview != null) {
            rbRating.setRating(existingReview.getRating());
            etComment.setText(existingReview.getComment());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existingReview == null ? R.string.write_review : R.string.edit_review)
                .setView(dialogView)
                .setPositiveButton(R.string.submit_review, (dialog, which) -> {
                    float rating = rbRating.getRating();
                    String comment = etComment.getText().toString().trim();

                    if (rating == 0) {
                        Toast.makeText(getContext(), "Please select a rating", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    submitReview(existingReview, rating, comment);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void submitReview(Review existingReview, float rating, String comment) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        Review review = existingReview != null ? existingReview : new Review();
        review.setGameId(gameId);
        review.setUserId(user.getUid());
        review.setUsername(currentUsername);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(System.currentTimeMillis());

        if (existingReview != null) {
            db.collection("reviews").document(existingReview.getReviewId())
                    .set(review)
                    .addOnSuccessListener(aVoid -> {
                        if (isAdded()) {
                            Toast.makeText(getContext(), "Review updated", Toast.LENGTH_SHORT).show();
                            fetchReviews();
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (isAdded()) {
                            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            db.collection("reviews")
                    .add(review)
                    .addOnSuccessListener(documentReference -> {
                        if (isAdded()) {
                            Toast.makeText(getContext(), "Review submitted", Toast.LENGTH_SHORT).show();
                            fetchReviews();
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (isAdded()) {
                            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    @Override
    public void onEditClick(Review review) {
        showReviewDialog(review);
    }

    @Override
    public void onDeleteClick(Review review) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_review_title)
                .setMessage(R.string.delete_review_confirm)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    db.collection("reviews").document(review.getReviewId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                if (isAdded()) {
                                    Toast.makeText(getContext(), "Review deleted", Toast.LENGTH_SHORT).show();
                                    fetchReviews();
                                }
                            })
                            .addOnFailureListener(e -> {
                                if (isAdded()) {
                                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
