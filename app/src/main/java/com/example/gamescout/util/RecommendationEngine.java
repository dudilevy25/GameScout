package com.example.gamescout.util;

import com.example.gamescout.model.Game;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to provide smart game recommendations based on user preferences.
 */
public class RecommendationEngine {

    public static class ScoredGame {
        private final Game game;
        private final int score;

        public ScoredGame(Game game, int score) {
            this.game = game;
            this.score = score;
        }

        public Game getGame() { return game; }
        public int getScore() { return score; }
    }

    /**
     * Recommends games from a list based on preferred genre and platform.
     * 
     * @param allGames The list of games to score.
     * @param prefGenre The preferred genre (e.g., "Shooter").
     * @param prefPlatform The preferred platform (e.g., "PC").
     * @return A sorted list of ScoredGame objects, highest score first.
     */
    public static List<ScoredGame> recommend(List<Game> allGames, String prefGenre, String prefPlatform) {
        List<ScoredGame> recommendations = new ArrayList<>();

        for (Game game : allGames) {
            int score = 0;

            // Genre match: +50
            if (prefGenre != null && !prefGenre.equalsIgnoreCase("all")) {
                if (game.getGenre() != null && game.getGenre().equalsIgnoreCase(prefGenre)) {
                    score += 50;
                }
            }

            // Platform match: +30
            if (prefPlatform != null && !prefPlatform.equalsIgnoreCase("all")) {
                if (game.getPlatform() != null && game.getPlatform().toLowerCase().contains(prefPlatform.toLowerCase())) {
                    score += 30;
                }
            }

            recommendations.add(new ScoredGame(game, score));
        }

        // Sort by score descending
        recommendations.sort((r1, r2) -> Integer.compare(r2.getScore(), r1.getScore()));

        return recommendations;
    }
}
