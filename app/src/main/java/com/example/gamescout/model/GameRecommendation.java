package com.example.gamescout.model;

public class GameRecommendation {
    private final Game game;
    private final int score;

    public GameRecommendation(Game game, int score) {
        this.game = game;
        this.score = score;
    }

    public Game getGame() {
        return game;
    }

    public int getScore() {
        return score;
    }
}
