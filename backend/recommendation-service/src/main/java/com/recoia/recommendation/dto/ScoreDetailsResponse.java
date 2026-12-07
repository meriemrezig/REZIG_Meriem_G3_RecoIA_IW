package com.recoia.recommendation.dto;

public record ScoreDetailsResponse(
        double contentScore,
        double favoriteBonus,
        double ratingBonus,
        double likedBonus,
        double preferenceBonus,
        double qualityBonus,
        double rejectionPenalty,
        double seenPenalty) {
}
