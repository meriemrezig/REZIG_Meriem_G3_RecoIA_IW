package com.recoia.recommendation.mapper;

import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.recommendation.dto.FormationSummary;
import com.recoia.recommendation.dto.HistoryEntryResponse;
import com.recoia.recommendation.dto.ScoreDetailsResponse;
import com.recoia.recommendation.engine.ScoreBreakdown;
import com.recoia.recommendation.entity.Recommendation;
import com.recoia.recommendation.entity.ScoreDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RecommendationMapper {

    @Mapping(target = "contentScore", source = "content")
    ScoreDetailsResponse toResponse(ScoreBreakdown breakdown);

    @Mapping(target = "formationId", source = "recommendation.formationId")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "current", source = "recommendation.active")
    HistoryEntryResponse toHistory(Recommendation recommendation, String title);

    default ScoreDetails toDetails(ScoreBreakdown b) {
        return new ScoreDetails(b.content(), b.favoriteBonus(), b.ratingBonus(), b.likedBonus(),
                b.preferenceBonus(), b.qualityBonus(), b.rejectionPenalty(), b.seenPenalty());
    }

    /** Les classes protobuf ne suivent pas les conventions JavaBean : conversion écrite à la main. */
    default FormationSummary toSummary(FormationMessage f) {
        return new FormationSummary(f.getId(), f.getTitle(), f.getDescription(), f.getCategory(), f.getLevel(),
                f.getModality(), f.getDurationHours(), f.getProvider(),
                f.getImageUrl().isEmpty() ? null : f.getImageUrl());
    }
}
