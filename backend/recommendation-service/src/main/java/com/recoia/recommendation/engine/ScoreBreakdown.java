package com.recoia.recommendation.engine;

/**
 * Détail du score, pour pouvoir expliquer chaque recommandation.
 * Les pénalités sont stockées en valeurs positives puis soustraites.
 */
public record ScoreBreakdown(
        double content,
        double favoriteBonus,
        double ratingBonus,
        double likedBonus,
        double preferenceBonus,
        double qualityBonus,
        double rejectionPenalty,
        double seenPenalty) {

    public double total() {
        double sum = content + favoriteBonus + ratingBonus + likedBonus + preferenceBonus + qualityBonus
                - rejectionPenalty - seenPenalty;
        return Math.max(0.0, Math.min(1.0, sum));
    }
}
