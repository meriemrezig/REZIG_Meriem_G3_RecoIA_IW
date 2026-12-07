package com.recoia.recommendation.dto;

import java.time.Instant;
import java.util.List;

public record RecommendationListResponse(Instant generatedAt, boolean profileComplete,
                                         List<RecommendationResponse> items) {
}
