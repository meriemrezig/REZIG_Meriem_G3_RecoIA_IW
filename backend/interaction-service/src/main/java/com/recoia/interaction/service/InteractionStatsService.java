package com.recoia.interaction.service;

import com.recoia.grpc.common.FormationCount;
import com.recoia.grpc.interaction.FeedbackMessage;
import com.recoia.grpc.interaction.FormationRating;
import com.recoia.grpc.interaction.FormationRatingsResponse;
import com.recoia.grpc.interaction.InteractionStatsResponse;
import com.recoia.grpc.interaction.RatingMessage;
import com.recoia.grpc.interaction.UserInteractionsResponse;
import com.recoia.interaction.dto.FormationCountView;
import com.recoia.interaction.entity.Favorite;
import com.recoia.interaction.repository.ConsultationRepository;
import com.recoia.interaction.repository.FavoriteRepository;
import com.recoia.interaction.repository.FeedbackRepository;
import com.recoia.interaction.repository.RatingRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Agrégats destinés aux autres microservices (réponses gRPC). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InteractionStatsService {

    private final ConsultationRepository consultations;
    private final RatingRepository ratings;
    private final FavoriteRepository favorites;
    private final FeedbackRepository feedbacks;

    public UserInteractionsResponse userInteractions(long userId) {
        UserInteractionsResponse.Builder response = UserInteractionsResponse.newBuilder()
                .addAllConsultations(toMessages(consultations.countByFormationForUser(userId)))
                .addAllFavoriteIds(favorites.findByUserIdOrderByCreatedAtDesc(userId).stream()
                        .map(Favorite::getFormationId).toList());
        ratings.findByUserId(userId).forEach(r -> response.addRatings(RatingMessage.newBuilder()
                .setFormationId(r.getFormationId()).setScore(r.getScore())));
        feedbacks.findByUserId(userId).forEach(f -> response.addFeedbacks(FeedbackMessage.newBuilder()
                .setFormationId(f.getFormationId()).setLiked(f.isLiked())));
        return response.build();
    }

    public FormationRatingsResponse formationRatings() {
        FormationRatingsResponse.Builder response = FormationRatingsResponse.newBuilder();
        ratings.averagesByFormation().forEach(view -> response.addRatings(FormationRating.newBuilder()
                .setFormationId(view.formationId()).setAverage(view.average()).setCount(view.count())));
        return response.build();
    }

    public InteractionStatsResponse globalStats(int limit) {
        Pageable top = PageRequest.of(0, Math.clamp(limit, 1, 200));
        return InteractionStatsResponse.newBuilder()
                .setTotalConsultations(consultations.count())
                .setTotalFavorites(favorites.count())
                .setTotalRatings(ratings.count())
                .setAverageRating(ratings.overallAverage())
                .setAcceptedCount(feedbacks.countByLiked(true))
                .setRejectedCount(feedbacks.countByLiked(false))
                .addAllMostViewed(toMessages(consultations.mostViewed(top)))
                .addAllMostAccepted(toMessages(feedbacks.mostAnswered(true, top)))
                .addAllMostRejected(toMessages(feedbacks.mostAnswered(false, top)))
                .build();
    }

    private static List<FormationCount> toMessages(List<FormationCountView> views) {
        return views.stream()
                .map(v -> FormationCount.newBuilder().setFormationId(v.formationId()).setCount(v.count()).build())
                .toList();
    }
}
