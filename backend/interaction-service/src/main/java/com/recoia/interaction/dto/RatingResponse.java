package com.recoia.interaction.dto;

import java.time.Instant;

public record RatingResponse(Long formationId, int score, String comment, Instant updatedAt) {
}
