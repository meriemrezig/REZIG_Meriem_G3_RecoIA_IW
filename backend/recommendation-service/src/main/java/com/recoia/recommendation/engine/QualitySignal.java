package com.recoia.recommendation.engine;

/** Note moyenne attribuée à une formation par l'ensemble des étudiants. */
public record QualitySignal(double averageRating, long ratingCount) {
}
