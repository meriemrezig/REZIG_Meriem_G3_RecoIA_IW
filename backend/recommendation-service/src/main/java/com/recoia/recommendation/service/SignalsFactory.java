package com.recoia.recommendation.service;

import com.recoia.grpc.catalog.FormationMessage;
import com.recoia.grpc.common.FormationCount;
import com.recoia.grpc.interaction.FeedbackMessage;
import com.recoia.grpc.interaction.FormationRating;
import com.recoia.grpc.interaction.RatingMessage;
import com.recoia.grpc.interaction.UserInteractionsResponse;
import com.recoia.grpc.user.StudentProfileMessage;
import com.recoia.recommendation.engine.FormationDocument;
import com.recoia.recommendation.engine.QualitySignal;
import com.recoia.recommendation.engine.StudentSignals;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Traduit les messages gRPC en objets du moteur (qui ignore tout de gRPC). */
final class SignalsFactory {

    private SignalsFactory() {
    }

    static List<FormationDocument> documents(List<FormationMessage> formations) {
        return formations.stream()
                .map(f -> new FormationDocument(f.getId(), f.getTitle(), f.getDescription(), f.getCategory(),
                        f.getKeywordsList(), f.getLevel(), f.getModality(), f.getDurationHours()))
                .toList();
    }

    static StudentSignals signals(StudentProfileMessage profile, UserInteractionsResponse history) {
        return new StudentSignals(
                profile.getSkillsList(),
                profile.getInterestsList(),
                profile.getPreferredCategoriesList(),
                profile.getFieldOfStudy(),
                profile.getAcademicBackground(),
                profile.getGoal(),
                emptyToNull(profile.getLevel()),
                emptyToNull(profile.getPreferredModality()),
                profile.getMaxDurationHours() > 0 ? profile.getMaxDurationHours() : null,
                history.getConsultationsList().stream().collect(Collectors.toMap(
                        FormationCount::getFormationId, c -> (int) c.getCount())),
                new HashSet<>(history.getFavoriteIdsList()),
                history.getRatingsList().stream().collect(Collectors.toMap(
                        RatingMessage::getFormationId, RatingMessage::getScore)),
                history.getFeedbacksList().stream().collect(Collectors.toMap(
                        FeedbackMessage::getFormationId, FeedbackMessage::getLiked)));
    }

    static Map<Long, QualitySignal> quality(List<FormationRating> ratings) {
        return ratings.stream().collect(Collectors.toMap(FormationRating::getFormationId,
                r -> new QualitySignal(r.getAverage(), r.getCount())));
    }

    private static String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }
}
