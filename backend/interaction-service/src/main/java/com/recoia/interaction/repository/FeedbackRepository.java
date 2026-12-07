package com.recoia.interaction.repository;

import com.recoia.interaction.dto.FormationCountView;
import com.recoia.interaction.entity.Feedback;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByUserId(Long userId);

    Optional<Feedback> findByUserIdAndFormationId(Long userId, Long formationId);

    long countByLiked(boolean liked);

    @Query("""
            select new com.recoia.interaction.dto.FormationCountView(f.formationId, count(f))
            from Feedback f where f.liked = :liked group by f.formationId order by count(f) desc, f.formationId
            """)
    List<FormationCountView> mostAnswered(@Param("liked") boolean liked, Pageable pageable);
}
