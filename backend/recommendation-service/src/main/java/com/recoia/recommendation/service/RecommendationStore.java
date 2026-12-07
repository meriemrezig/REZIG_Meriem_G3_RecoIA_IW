package com.recoia.recommendation.service;

import com.recoia.recommendation.engine.ScoredFormation;
import com.recoia.recommendation.entity.Recommendation;
import com.recoia.recommendation.mapper.RecommendationMapper;
import com.recoia.recommendation.repository.RecommendationRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Persistance des listes calculées (transaction courte, après les appels gRPC). */
@Service
@RequiredArgsConstructor
public class RecommendationStore {

    private final RecommendationRepository repository;
    private final RecommendationMapper mapper;

    @Transactional
    public void replaceCurrentList(long userId, List<ScoredFormation> results) {
        Map<Long, Recommendation> existing = repository.findByUserId(userId).stream()
                .collect(Collectors.toMap(Recommendation::getFormationId, Function.identity()));
        Instant now = Instant.now();
        var previouslyActive = existing.values().stream()
                .filter(Recommendation::isActive).map(Recommendation::getFormationId)
                .collect(Collectors.toSet());
        existing.values().forEach(Recommendation::deactivate);

        int rank = 1;
        for (ScoredFormation result : results) {
            Recommendation recommendation = existing.get(result.formationId());
            if (recommendation == null) {
                recommendation = new Recommendation(userId, result.formationId(), now);
            } else if (!previouslyActive.contains(result.formationId())) {
                recommendation.countReturn();
            }
            recommendation.update(result.score(), result.cosineSimilarity(),
                    mapper.toDetails(result.breakdown()), String.join(", ", result.matchedTerms()),
                    result.explanation(), rank++, now);
            repository.save(recommendation);
        }
    }
}
