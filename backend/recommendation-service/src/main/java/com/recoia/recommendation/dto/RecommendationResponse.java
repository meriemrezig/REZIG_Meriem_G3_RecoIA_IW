package com.recoia.recommendation.dto;

import java.util.List;

/**
 * @param score    pertinence entre 0 et 1
 * @param feedback « true » si l'étudiant a répondu « Me convient », « null » sans réponse
 */
public record RecommendationResponse(
        int rank,
        FormationSummary formation,
        double score,
        double cosineSimilarity,
        ScoreDetailsResponse details,
        List<String> matchedTerms,
        String explanation,
        Boolean feedback,
        boolean favorite) {
}
