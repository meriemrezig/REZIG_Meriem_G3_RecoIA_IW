package com.recoia.recommendation.entity;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Composantes du score, conservées pour justifier chaque recommandation. */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ScoreDetails {

    private double contentScore;
    private double favoriteBonus;
    private double ratingBonus;
    private double likedBonus;
    private double preferenceBonus;
    private double qualityBonus;
    private double rejectionPenalty;
    private double seenPenalty;
}
