package com.example.gamescout.util;

import com.example.gamescout.model.Game;
import com.example.gamescout.model.GameRecommendation;

import java.util.ArrayList;
import java.util.List;

public class RecommendationEngine {

    public static List<GameRecommendation> recommend(List<Game> allGames, String prefGenre, String prefPlatform, int prefYear) {
        List<GameRecommendation> recommendations = new ArrayList<>();

        for (Game game : allGames) {
            int score = 0;

            // Genre match: +50
            if (prefGenre != null && !prefGenre.equalsIgnoreCase("Any")) {
                if (game.getGenre() != null && game.getGenre().equalsIgnoreCase(prefGenre)) {
                    score += 50;
                }
            }

            // Platform match: +30
            if (prefPlatform != null && !prefPlatform.equalsIgnoreCase("Any")) {
                if (game.getPlatform() != null && game.getPlatform().toLowerCase().contains(prefPlatform.toLowerCase())) {
                    score += 30;
                }
            }

            // Year match
            int gameYear = parseYear(game.getRelease_date());
            if (gameYear != -1 && prefYear > 0) {
                int diff = Math.abs(gameYear - prefYear);
                if (diff == 0) {
                    score += 20;
                } else if (diff <= 2) {
                    score += 15;
                } else if (diff <= 5) {
                    score += 10;
                }
            }

            recommendations.add(new GameRecommendation(game, score));
        }

        // Sort by score descending
        recommendations.sort((r1, r2) -> Integer.compare(r2.getScore(), r1.getScore()));

        return recommendations;
    }

    private static int parseYear(String releaseDate) {
        if (releaseDate == null || releaseDate.isEmpty()) {
            return -1;
        }
        try {
            // Robust parsing: "2022-10-04" or just "2022"
            String[] parts = releaseDate.split("-");
            if (parts.length > 0) {
                return Integer.parseInt(parts[0]);
            }
        } catch (NumberFormatException e) {
            // Fallback: try to find a 4-digit number
            for (int i = 0; i <= releaseDate.length() - 4; i++) {
                String sub = releaseDate.substring(i, i + 4);
                try {
                    return Integer.parseInt(sub);
                } catch (NumberFormatException ignored) {}
            }
        }
        return -1;
    }
}
