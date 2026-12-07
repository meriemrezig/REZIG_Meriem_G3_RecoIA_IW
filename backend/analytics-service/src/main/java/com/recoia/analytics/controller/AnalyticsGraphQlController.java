package com.recoia.analytics.controller;

import com.recoia.analytics.dto.CategoryStat;
import com.recoia.analytics.dto.FormationStat;
import com.recoia.analytics.dto.PlatformStats;
import com.recoia.analytics.dto.SnapshotResponse;
import com.recoia.analytics.service.AnalyticsService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

/** Résolveurs GraphQL : le nom de chaque méthode correspond à un champ du schéma. */
@Controller
@RequiredArgsConstructor
public class AnalyticsGraphQlController {

    private final AnalyticsService service;

    @QueryMapping
    public PlatformStats platformStats() {
        return service.platformStats();
    }

    @QueryMapping
    public long totalStudents() {
        return service.totalStudents();
    }

    @QueryMapping
    public long totalFormations() {
        return service.totalFormations();
    }

    @QueryMapping
    public List<FormationStat> topViewedFormations(@Argument int limit) {
        return service.topViewed(limit);
    }

    @QueryMapping
    public List<FormationStat> topRecommendedFormations(@Argument int limit) {
        return service.topRecommended(limit);
    }

    @QueryMapping
    public List<FormationStat> acceptedRecommendations(@Argument int limit) {
        return service.accepted(limit);
    }

    @QueryMapping
    public List<FormationStat> rejectedRecommendations(@Argument int limit) {
        return service.rejected(limit);
    }

    @QueryMapping
    public List<CategoryStat> categoryStats() {
        return service.categories();
    }

    @QueryMapping
    public List<SnapshotResponse> statsHistory(@Argument int days) {
        return service.history(days);
    }

    @MutationMapping
    public SnapshotResponse captureSnapshot() {
        return service.captureSnapshot();
    }
}
