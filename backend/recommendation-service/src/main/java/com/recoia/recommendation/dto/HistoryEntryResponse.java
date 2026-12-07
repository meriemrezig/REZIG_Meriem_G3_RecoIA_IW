package com.recoia.recommendation.dto;

import java.time.Instant;

public record HistoryEntryResponse(
        long formationId,
        String title,
        double score,
        boolean current,
        int timesRecommended,
        Instant firstRecommendedAt,
        Instant lastRecommendedAt) {
}
