package com.recoia.analytics.dto;

/** @param acceptanceRate part des retours « Me convient », entre 0 et 1 */
public record PlatformStats(
        long totalStudents,
        long totalFormations,
        long totalConsultations,
        long totalFavorites,
        long totalRatings,
        double averageRating,
        long totalRecommendations,
        double averageRecommendationScore,
        long acceptedRecommendations,
        long rejectedRecommendations,
        double acceptanceRate) {
}
