package com.recoia.interaction.repository;

import com.recoia.interaction.dto.FormationRatingView;
import com.recoia.interaction.entity.Rating;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByUserId(Long userId);

    Optional<Rating> findByUserIdAndFormationId(Long userId, Long formationId);

    @Query("""
            select new com.recoia.interaction.dto.FormationRatingView(r.formationId, avg(r.score), count(r))
            from Rating r group by r.formationId
            """)
    List<FormationRatingView> averagesByFormation();

    @Query("""
            select new com.recoia.interaction.dto.FormationRatingView(r.formationId, avg(r.score), count(r))
            from Rating r where r.formationId = :formationId group by r.formationId
            """)
    Optional<FormationRatingView> averageOf(@Param("formationId") Long formationId);

    @Query("select coalesce(avg(r.score), 0.0) from Rating r")
    double overallAverage();
}
