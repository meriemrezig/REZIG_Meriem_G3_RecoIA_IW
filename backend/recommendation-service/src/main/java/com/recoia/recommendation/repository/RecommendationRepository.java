package com.recoia.recommendation.repository;

import com.recoia.recommendation.dto.RecommendedCount;
import com.recoia.recommendation.entity.Recommendation;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    List<Recommendation> findByUserId(Long userId);

    List<Recommendation> findByUserIdOrderByLastRecommendedAtDescRankPositionAsc(Long userId);

    @Query("select coalesce(avg(r.score), 0.0) from Recommendation r")
    double averageScore();

    @Query("""
            select new com.recoia.recommendation.dto.RecommendedCount(r.formationId, count(r))
            from Recommendation r group by r.formationId order by count(r) desc, r.formationId
            """)
    List<RecommendedCount> mostRecommended(Pageable pageable);
}
