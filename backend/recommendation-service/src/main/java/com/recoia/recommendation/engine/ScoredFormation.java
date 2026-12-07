package com.recoia.recommendation.engine;

import java.util.List;

/** Résultat du moteur pour une formation : score final entre 0 et 1 et explication. */
public record ScoredFormation(
        long formationId,
        double score,
        double cosineSimilarity,
        ScoreBreakdown breakdown,
        List<String> matchedTerms,
        String explanation) {
}
