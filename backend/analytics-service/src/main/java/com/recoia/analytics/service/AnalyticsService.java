package com.recoia.analytics.service;

import com.recoia.analytics.client.PlatformDataClient;
import com.recoia.analytics.dto.CategoryStat;
import com.recoia.analytics.dto.FormationStat;
import com.recoia.analytics.dto.PlatformStats;
import com.recoia.analytics.dto.SnapshotResponse;
import com.recoia.analytics.entity.StatsSnapshot;
import com.recoia.analytics.mapper.SnapshotMapper;
import com.recoia.analytics.repository.StatsSnapshotRepository;
import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.grpc.common.FormationCount;
import com.recoia.grpc.interaction.InteractionStatsResponse;
import com.recoia.grpc.recommendation.RecommendationStatsResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsService.class);

    private final PlatformDataClient platform;
    private final StatsSnapshotRepository snapshots;
    private final SnapshotMapper mapper;

    public PlatformStats platformStats() {
        InteractionStatsResponse interactions = platform.interactionStats(1);
        RecommendationStatsResponse recommendations = platform.recommendationStats(1);
        long accepted = interactions.getAcceptedCount();
        long rejected = interactions.getRejectedCount();
        double rate = accepted + rejected == 0 ? 0 : (double) accepted / (accepted + rejected);
        return new PlatformStats(
                platform.countStudents(),
                platform.countFormations(),
                interactions.getTotalConsultations(),
                interactions.getTotalFavorites(),
                interactions.getTotalRatings(),
                interactions.getAverageRating(),
                recommendations.getTotalRecommendations(),
                recommendations.getAverageScore(),
                accepted,
                rejected,
                rate);
    }

    public long totalStudents() {
        return platform.countStudents();
    }

    public long totalFormations() {
        return platform.countFormations();
    }

    public List<FormationStat> topViewed(int limit) {
        return withTitles(platform.interactionStats(limit).getMostViewedList(), limit);
    }

    public List<FormationStat> topRecommended(int limit) {
        return withTitles(platform.recommendationStats(limit).getMostRecommendedList(), limit);
    }

    public List<FormationStat> accepted(int limit) {
        return withTitles(platform.interactionStats(limit).getMostAcceptedList(), limit);
    }

    public List<FormationStat> rejected(int limit) {
        return withTitles(platform.interactionStats(limit).getMostRejectedList(), limit);
    }

    /** Répartition du catalogue et de l'audience par catégorie. */
    public List<CategoryStat> categories() {
        List<FormationMessage> formations = platform.activeFormations();
        Map<Long, Long> views = platform.interactionStats(200).getMostViewedList().stream()
                .collect(Collectors.toMap(FormationCount::getFormationId, FormationCount::getCount));
        return formations.stream()
                .collect(Collectors.groupingBy(FormationMessage::getCategory))
                .entrySet().stream()
                .map(group -> new CategoryStat(group.getKey(), group.getValue().size(),
                        group.getValue().stream().mapToLong(f -> views.getOrDefault(f.getId(), 0L)).sum()))
                .sorted(Comparator.comparingLong(CategoryStat::consultations).reversed()
                        .thenComparing(CategoryStat::category))
                .toList();
    }

    public List<SnapshotResponse> history(int days) {
        Instant since = Instant.now().minus(Duration.ofDays(Math.clamp(days, 1, 365)));
        return snapshots.findByCapturedAtAfterOrderByCapturedAt(since).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public SnapshotResponse captureSnapshot() {
        PlatformStats stats = platformStats();
        StatsSnapshot snapshot = new StatsSnapshot();
        snapshot.setTotalStudents(stats.totalStudents());
        snapshot.setTotalFormations(stats.totalFormations());
        snapshot.setTotalConsultations(stats.totalConsultations());
        snapshot.setTotalFavorites(stats.totalFavorites());
        snapshot.setTotalRatings(stats.totalRatings());
        snapshot.setAverageRating(stats.averageRating());
        snapshot.setAcceptedRecommendations(stats.acceptedRecommendations());
        snapshot.setRejectedRecommendations(stats.rejectedRecommendations());
        return mapper.toResponse(snapshots.save(snapshot));
    }

    @Scheduled(cron = "${recoia.analytics.snapshot-cron}")
    void scheduledSnapshot() {
        try {
            captureSnapshot();
        } catch (RuntimeException e) {
            log.warn("Capture planifiée impossible : {}", e.getMessage());
        }
    }

    private List<FormationStat> withTitles(List<FormationCount> counts, int limit) {
        List<FormationCount> top = counts.stream().limit(Math.clamp(limit, 1, 50)).toList();
        if (top.isEmpty()) {
            return List.of();
        }
        Map<Long, FormationMessage> formations = platform
                .formationsByIds(top.stream().map(FormationCount::getFormationId).toList()).stream()
                .collect(Collectors.toMap(FormationMessage::getId, Function.identity()));
        return top.stream()
                .map(count -> {
                    FormationMessage f = formations.get(count.getFormationId());
                    return new FormationStat(count.getFormationId(),
                            f == null ? "Formation supprimée" : f.getTitle(),
                            f == null ? "" : f.getCategory(),
                            count.getCount());
                })
                .toList();
    }
}
