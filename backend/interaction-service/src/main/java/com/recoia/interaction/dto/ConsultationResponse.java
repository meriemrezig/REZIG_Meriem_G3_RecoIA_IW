package com.recoia.interaction.dto;

import java.time.Instant;

public record ConsultationResponse(Long formationId, Instant viewedAt) {
}
