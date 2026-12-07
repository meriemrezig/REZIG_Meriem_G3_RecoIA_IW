package com.recoia.interaction.repository;

import com.recoia.interaction.dto.FormationCountView;
import com.recoia.interaction.entity.Consultation;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    boolean existsByUserIdAndFormationIdAndViewedAtAfter(Long userId, Long formationId, Instant after);

    List<Consultation> findTop20ByUserIdOrderByViewedAtDesc(Long userId);

    @Query("""
            select new com.recoia.interaction.dto.FormationCountView(c.formationId, count(c))
            from Consultation c where c.userId = :userId group by c.formationId
            """)
    List<FormationCountView> countByFormationForUser(@Param("userId") Long userId);

    @Query("""
            select new com.recoia.interaction.dto.FormationCountView(c.formationId, count(c))
            from Consultation c group by c.formationId order by count(c) desc, c.formationId
            """)
    List<FormationCountView> mostViewed(Pageable pageable);
}
