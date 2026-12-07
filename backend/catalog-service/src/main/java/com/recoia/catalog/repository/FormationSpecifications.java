package com.recoia.catalog.repository;

import com.recoia.catalog.dto.FormationFilter;
import com.recoia.catalog.entity.Formation;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/** Construit la requête de recherche à partir des seuls filtres renseignés. */
public final class FormationSpecifications {

    private FormationSpecifications() {
    }

    public static Specification<Formation> matching(FormationFilter filter) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(builder.isTrue(root.get("active")));

            if (filter.search() != null && !filter.search().isBlank()) {
                String pattern = "%" + filter.search().trim().toLowerCase(Locale.ROOT) + "%";
                Join<Formation, String> keywords = root.join("keywords", JoinType.LEFT);
                query.distinct(true);   // la jointure peut dupliquer les lignes
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("title")), pattern),
                        builder.like(builder.lower(root.get("description")), pattern),
                        builder.like(builder.lower(root.get("provider")), pattern),
                        builder.like(builder.lower(keywords), pattern)));
            }
            if (filter.categoryId() != null) {
                predicates.add(builder.equal(root.get("category").get("id"), filter.categoryId()));
            }
            if (filter.level() != null) {
                predicates.add(builder.equal(root.get("level"), filter.level()));
            }
            if (filter.modality() != null) {
                predicates.add(builder.equal(root.get("modality"), filter.modality()));
            }
            if (filter.maxDuration() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("durationHours"), filter.maxDuration()));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
