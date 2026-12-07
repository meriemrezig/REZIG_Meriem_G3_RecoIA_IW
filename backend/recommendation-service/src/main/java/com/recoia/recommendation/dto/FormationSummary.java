package com.recoia.recommendation.dto;

public record FormationSummary(
        long id,
        String title,
        String description,
        String categoryName,
        String level,
        String modality,
        int durationHours,
        String provider,
        String imageUrl) {
}
