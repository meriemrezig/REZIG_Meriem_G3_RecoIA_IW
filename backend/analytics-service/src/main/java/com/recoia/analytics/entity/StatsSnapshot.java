package com.recoia.analytics.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Photographie des indicateurs à un instant donné, pour suivre leur évolution. */
@Entity
@Table(name = "stats_snapshots")
@Getter
@Setter
@NoArgsConstructor
public class StatsSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant capturedAt = Instant.now();

    private long totalStudents;
    private long totalFormations;
    private long totalConsultations;
    private long totalFavorites;
    private long totalRatings;
    private double averageRating;
    private long acceptedRecommendations;
    private long rejectedRecommendations;
}
