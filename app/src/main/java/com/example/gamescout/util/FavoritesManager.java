package com.example.gamescout.util;

import android.util.Log;

import com.example.gamescout.model.Game;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FavoritesManager {
    private static final String TAG = "FavoritesManager";
    private final FirebaseFirestore db;
    private final String userId;

    public interface OnCompleteListener {
        void onComplete(boolean success, String message);
    }

    public interface OnFavoriteCheckedListener {
        void onChecked(boolean isFavorite);
    }

    public interface OnFavoritesLoadedListener {
        void onLoaded(List<Game> favorites);
    }

    public FavoritesManager() {
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getUid();
    }

    // Keep constructor with Context for compatibility if needed, but it won't be used
    @Deprecated
    public FavoritesManager(android.content.Context context) {
        this();
    }

    public void addFavorite(Game game, OnCompleteListener listener) {
        if (userId == null) {
            if (listener != null) listener.onComplete(false, "User not logged in");
            return;
        }

        Map<String, Object> favorite = new HashMap<>();
        favorite.put("gameId", game.getId());
        favorite.put("title", game.getTitle());
        favorite.put("thumbnail", game.getThumbnail());
        favorite.put("genre", game.getGenre());
        favorite.put("platform", game.getPlatform());
        favorite.put("releaseDate", game.getRelease_date());
        favorite.put("addedAt", System.currentTimeMillis());

        db.collection("users").document(userId).collection("favorites")
                .document(String.valueOf(game.getId()))
                .set(favorite)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Game added to favorites: " + game.getTitle());
                    if (listener != null) listener.onComplete(true, "Added to favorites");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding favorite", e);
                    if (listener != null) listener.onComplete(false, e.getMessage());
                });
    }

    public void removeFavorite(int gameId, OnCompleteListener listener) {
        if (userId == null) {
            if (listener != null) listener.onComplete(false, "User not logged in");
            return;
        }

        db.collection("users").document(userId).collection("favorites")
                .document(String.valueOf(gameId))
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Game removed from favorites: " + gameId);
                    if (listener != null) listener.onComplete(true, "Removed from favorites");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error removing favorite", e);
                    if (listener != null) listener.onComplete(false, e.getMessage());
                });
    }

    public void isFavorite(int gameId, OnFavoriteCheckedListener listener) {
        if (userId == null) {
            if (listener != null) listener.onChecked(false);
            return;
        }

        db.collection("users").document(userId).collection("favorites")
                .document(String.valueOf(gameId))
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (listener != null) listener.onChecked(documentSnapshot.exists());
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onChecked(false);
                });
    }

    public void getFavorites(OnFavoritesLoadedListener listener) {
        if (userId == null) {
            if (listener != null) listener.onLoaded(new ArrayList<>());
            return;
        }

        db.collection("users").document(userId).collection("favorites")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Game> favorites = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Game game = new Game();
                        Long gameIdLong = document.getLong("gameId");
                        if (gameIdLong != null) {
                            game.setId(gameIdLong.intValue());
                        }
                        game.setTitle(document.getString("title"));
                        game.setThumbnail(document.getString("thumbnail"));
                        game.setGenre(document.getString("genre"));
                        game.setPlatform(document.getString("platform"));
                        game.setRelease_date(document.getString("releaseDate"));
                        favorites.add(game);
                    }
                    if (listener != null) listener.onLoaded(favorites);
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onLoaded(new ArrayList<>());
                });
    }
}
