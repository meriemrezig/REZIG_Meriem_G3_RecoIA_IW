package com.recoia.interaction.dto;

import jakarta.validation.constraints.NotNull;

public record FeedbackRequest(@NotNull(message = "La réponse est obligatoire") Boolean liked) {
}
