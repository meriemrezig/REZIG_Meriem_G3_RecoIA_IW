package com.recoia.recommendation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Dernier état connu d'une formation recommandée à un étudiant. */
@Entity
@Table(name = "recommendations", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "formation_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long formationId;

    @Column(nullable = false)
    private double score;

    @Column(nullable = false)
    private double cosineSimilarity;

    @Embedded
    private ScoreDetails details;

    @Column(length = 300)
    private String matchedTerms;

    @Column(nullable = false, length = 600)
    private String explanation;

    @Column(nullable = false)
    private int rankPosition;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private int timesRecommended;

    @Column(nullable = false)
    private Instant firstRecommendedAt;

    @Column(nullable = false)
    private Instant lastRecommendedAt;

    public Recommendation(Long userId, Long formationId, Instant now) {
        this.userId = userId;
        this.formationId = formationId;
        this.timesRecommended = 1;
        this.firstRecommendedAt = now;
    }

    public void update(double newScore, double cosine, ScoreDetails newDetails, String terms, String text,
                       int rank, Instant now) {
        this.score = newScore;
        this.cosineSimilarity = cosine;
        this.details = newDetails;
        this.matchedTerms = terms;
        this.explanation = text.length() > 600 ? text.substring(0, 600) : text;
        this.rankPosition = rank;
        this.active = true;
        this.lastRecommendedAt = now;
    }

    public void deactivate() {
        this.active = false;
    }

    /** La formation revient dans la liste après en être sortie. */
    public void countReturn() {
        this.timesRecommended++;
    }
}
