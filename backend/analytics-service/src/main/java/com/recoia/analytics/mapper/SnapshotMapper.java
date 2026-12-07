package com.recoia.analytics.mapper;

import com.recoia.analytics.dto.SnapshotResponse;
import com.recoia.analytics.entity.StatsSnapshot;
import java.time.Instant;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SnapshotMapper {

    SnapshotResponse toResponse(StatsSnapshot snapshot);

    /** GraphQL transporte les dates sous forme de texte ISO 8601. */
    default String toIsoText(Instant instant) {
        return instant == null ? null : instant.toString();
    }
}
