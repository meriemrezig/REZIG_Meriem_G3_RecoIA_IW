package com.recoia.analytics.dto;

public record SnapshotResponse(
        String capturedAt,
        long totalStudents,
        long totalFormations,
        long totalConsultations,
        long totalFavorites,
        long totalRatings,
        double averageRating,
        long acceptedRecommendations,
        long rejectedRecommendations) {
}
