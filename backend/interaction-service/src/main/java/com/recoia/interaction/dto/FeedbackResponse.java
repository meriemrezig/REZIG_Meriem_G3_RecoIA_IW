package com.recoia.interaction.dto;

import java.time.Instant;

public record FeedbackResponse(Long formationId, boolean liked, Instant updatedAt) {
}
