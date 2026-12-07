package com.recoia.interaction.service;

import com.recoia.interaction.client.CatalogClient;
import com.recoia.interaction.dto.FeedbackResponse;
import com.recoia.interaction.dto.MyInteractionsResponse;
import com.recoia.interaction.dto.RatingResponse;
import com.recoia.interaction.dto.RatingSummaryResponse;
import com.recoia.interaction.entity.Consultation;
import com.recoia.interaction.entity.Favorite;
import com.recoia.interaction.entity.Feedback;
import com.recoia.interaction.entity.Rating;
import com.recoia.interaction.exception.ApiException;
import com.recoia.interaction.mapper.InteractionMapper;
import com.recoia.interaction.repository.ConsultationRepository;
import com.recoia.interaction.repository.FavoriteRepository;
import com.recoia.interaction.repository.FeedbackRepository;
import com.recoia.interaction.repository.RatingRepository;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InteractionService {

    /** Un rechargement de page ne doit pas compter comme une nouvelle consultation. */
    private static final Duration SAME_VISIT = Duration.ofMinutes(1);

    private final ConsultationRepository consultations;
    private final RatingRepository ratings;
    private final FavoriteRepository favorites;
    private final FeedbackRepository feedbacks;
    private final CatalogClient catalog;
    private final InteractionMapper mapper;

    public void recordConsultation(long userId, long formationId) {
        requireFormation(formationId);
        Instant limit = Instant.now().minus(SAME_VISIT);
        if (!consultations.existsByUserIdAndFormationIdAndViewedAtAfter(userId, formationId, limit)) {
            consultations.save(new Consultation(userId, formationId));
        }
    }

    public RatingResponse rate(long userId, long formationId, int score, String comment) {
        requireFormation(formationId);
        Rating rating = ratings.findByUserIdAndFormationId(userId, formationId)
                .orElseGet(() -> new Rating(userId, formationId));
        rating.rate(score, comment);
        return mapper.toResponse(ratings.save(rating));
    }

    public void deleteRating(long userId, long formationId) {
        ratings.findByUserIdAndFormationId(userId, formationId).ifPresent(ratings::delete);
    }

    /** Idempotent : ajouter deux fois le même favori est sans effet. */
    public void addFavorite(long userId, long formationId) {
        requireFormation(formationId);
        if (favorites.findByUserIdAndFormationId(userId, formationId).isEmpty()) {
            favorites.save(new Favorite(userId, formationId));
        }
    }

    public void removeFavorite(long userId, long formationId) {
        favorites.findByUserIdAndFormationId(userId, formationId).ifPresent(favorites::delete);
    }

    public FeedbackResponse giveFeedback(long userId, long formationId, boolean liked) {
        requireFormation(formationId);
        Feedback feedback = feedbacks.findByUserIdAndFormationId(userId, formationId)
                .orElseGet(() -> new Feedback(userId, formationId));
        feedback.answer(liked);
        return mapper.toResponse(feedbacks.save(feedback));
    }

    public void deleteFeedback(long userId, long formationId) {
        feedbacks.findByUserIdAndFormationId(userId, formationId).ifPresent(feedbacks::delete);
    }

    @Transactional(readOnly = true)
    public MyInteractionsResponse myInteractions(long userId) {
        return new MyInteractionsResponse(
                favorites.findByUserIdOrderByCreatedAtDesc(userId).stream().map(Favorite::getFormationId).toList(),
                ratings.findByUserId(userId).stream().map(mapper::toResponse).toList(),
                feedbacks.findByUserId(userId).stream().map(mapper::toResponse).toList(),
                consultations.findTop20ByUserIdOrderByViewedAtDesc(userId).stream().map(mapper::toResponse).toList());
    }

    @Transactional(readOnly = true)
    public RatingSummaryResponse ratingSummary(long formationId) {
        return ratings.averageOf(formationId)
                .map(view -> new RatingSummaryResponse(formationId, view.average(), view.count()))
                .orElseGet(() -> new RatingSummaryResponse(formationId, 0, 0));
    }

    private void requireFormation(long formationId) {
        if (!catalog.isActiveFormation(formationId)) {
            throw ApiException.notFound("Formation introuvable");
        }
    }
}
