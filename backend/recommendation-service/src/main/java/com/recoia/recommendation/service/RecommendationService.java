package com.recoia.recommendation.service;

import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.grpc.interaction.UserInteractionsResponse;
import com.recoia.grpc.user.StudentProfileMessage;
import com.recoia.recommendation.client.RemoteDataClient;
import com.recoia.recommendation.dto.HistoryEntryResponse;
import com.recoia.recommendation.dto.RecommendationListResponse;
import com.recoia.recommendation.dto.RecommendationResponse;
import com.recoia.recommendation.dto.RefreshReport;
import com.recoia.recommendation.engine.RecommendationEngine;
import com.recoia.recommendation.engine.ScoredFormation;
import com.recoia.recommendation.entity.Recommendation;
import com.recoia.recommendation.mapper.RecommendationMapper;
import com.recoia.recommendation.repository.RecommendationRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Orchestration : collecte les données par gRPC, exécute le moteur, enregistre le résultat.
 * La liste est recalculée à chaque demande : un feedback est donc pris en compte immédiatement.
 */
@Service
@RequiredArgsConstructor
public class RecommendationService {

    /** Taille de la liste calculée et enregistrée pour chaque étudiant. */
    public static final int LIST_SIZE = 12;

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);

    private final RemoteDataClient remote;
    private final RecommendationEngine engine;
    private final RecommendationStore store;
    private final RecommendationRepository repository;
    private final RecommendationMapper mapper;

    /** Évite que deux requêtes simultanées d'un même étudiant écrivent en même temps. */
    private final Map<Long, Object> locks = new ConcurrentHashMap<>();

    public RecommendationListResponse recommend(long userId, int limit) {
        StudentProfileMessage profile = remote.studentProfile(userId);
        List<FormationMessage> catalog = remote.activeFormations();
        UserInteractionsResponse history = remote.interactionsOf(userId);

        List<ScoredFormation> results = engine.recommend(
                SignalsFactory.documents(catalog),
                SignalsFactory.signals(profile, history),
                SignalsFactory.quality(remote.formationRatings()),
                LIST_SIZE);

        synchronized (locks.computeIfAbsent(userId, id -> new Object())) {
            store.replaceCurrentList(userId, results);
        }

        Map<Long, FormationMessage> byId = index(catalog);
        Map<Long, Boolean> feedbacks = history.getFeedbacksList().stream()
                .collect(Collectors.toMap(f -> f.getFormationId(), f -> f.getLiked()));
        List<RecommendationResponse> items = new java.util.ArrayList<>();
        for (ScoredFormation result : results.stream().limit(Math.clamp(limit, 1, LIST_SIZE)).toList()) {
            long id = result.formationId();
            items.add(new RecommendationResponse(items.size() + 1, mapper.toSummary(byId.get(id)),
                    result.score(), result.cosineSimilarity(), mapper.toResponse(result.breakdown()),
                    result.matchedTerms(), result.explanation(), feedbacks.get(id),
                    history.getFavoriteIdsList().contains(id)));
        }
        boolean profileComplete = profile.getSkillsCount() + profile.getInterestsCount() > 0;
        return new RecommendationListResponse(Instant.now(), profileComplete, items);
    }

    public List<RecommendationResponse> similar(long formationId, int limit) {
        List<FormationMessage> catalog = remote.activeFormations();
        Map<Long, FormationMessage> byId = index(catalog);
        List<RecommendationResponse> items = new java.util.ArrayList<>();
        for (ScoredFormation result : engine.similarTo(SignalsFactory.documents(catalog), formationId,
                Math.clamp(limit, 1, LIST_SIZE))) {
            items.add(new RecommendationResponse(items.size() + 1,
                    mapper.toSummary(byId.get(result.formationId())), result.score(),
                    result.cosineSimilarity(), mapper.toResponse(result.breakdown()), result.matchedTerms(),
                    result.explanation(), null, false));
        }
        return items;
    }

    public List<HistoryEntryResponse> history(long userId) {
        List<Recommendation> stored =
                repository.findByUserIdOrderByLastRecommendedAtDescRankPositionAsc(userId);
        if (stored.isEmpty()) {
            return List.of();
        }
        Map<Long, FormationMessage> byId = index(remote.formationsByIds(
                stored.stream().map(Recommendation::getFormationId).toList()));
        return stored.stream()
                .map(r -> {
                    FormationMessage formation = byId.get(r.getFormationId());
                    return mapper.toHistory(r, formation == null ? "Formation supprimée" : formation.getTitle());
                })
                .toList();
    }

    /** Recalcul pour tous les étudiants (déclenché par l'administrateur). */
    public RefreshReport refreshAll() {
        List<Long> students = remote.studentIds();
        int total = 0;
        int failures = 0;
        for (Long studentId : students) {
            try {
                total += recommend(studentId, LIST_SIZE).items().size();
            } catch (RuntimeException e) {
                failures++;
                log.warn("Recalcul impossible pour l'étudiant {} : {}", studentId, e.getMessage());
            }
        }
        return new RefreshReport(students.size(), total, failures);
    }

    private static Map<Long, FormationMessage> index(List<FormationMessage> formations) {
        return formations.stream().collect(Collectors.toMap(FormationMessage::getId, Function.identity()));
    }
}
