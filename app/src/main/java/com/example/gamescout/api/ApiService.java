package com.example.gamescout.api;

import com.example.gamescout.model.Game;
import com.example.gamescout.model.GameDetails;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {
    @GET("games")
    Call<List<Game>> getGames();

    @GET("games")
    Call<List<Game>> getGamesByCategory(@Query("category") String category);

    @GET("games")
    Call<List<Game>> getGamesByPlatform(@Query("platform") String platform);

    @GET("game")
    Call<GameDetails> getGameDetails(@Query("id") int id);
}
