package com.recoia.interaction.dto;

import java.util.List;

/** Tout l'historique utile à l'interface d'un étudiant, en un seul appel. */
public record MyInteractionsResponse(
        List<Long> favoriteIds,
        List<RatingResponse> ratings,
        List<FeedbackResponse> feedbacks,
        List<ConsultationResponse> recentConsultations) {
}
