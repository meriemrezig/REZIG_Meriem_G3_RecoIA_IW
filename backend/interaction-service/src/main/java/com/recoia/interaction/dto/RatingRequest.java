package com.recoia.interaction.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RatingRequest(
        @NotNull(message = "La note est obligatoire") @Min(1) @Max(5) Integer score,
        @Size(max = 500) String comment) {
}
