package com.recoia.catalog.repository;

import com.recoia.catalog.entity.Formation;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FormationRepository
        extends JpaRepository<Formation, Long>, JpaSpecificationExecutor<Formation> {

    @Override
    @EntityGraph(attributePaths = "category")
    Page<Formation> findAll(Specification<Formation> specification, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Optional<Formation> findByIdAndActiveTrue(Long id);

    @EntityGraph(attributePaths = "category")
    List<Formation> findByActiveTrueOrderById();

    @EntityGraph(attributePaths = "category")
    List<Formation> findByIdIn(Collection<Long> ids);

    @EntityGraph(attributePaths = "category")
    List<Formation> findTop6ByActiveTrueOrderByCreatedAtDescIdDesc();

    boolean existsByTitleIgnoreCaseAndActiveTrue(String title);

    long countByActiveTrue();
}
