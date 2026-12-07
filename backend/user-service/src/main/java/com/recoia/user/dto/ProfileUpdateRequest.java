package com.recoia.user.dto;

import com.recoia.user.entity.Level;
import com.recoia.user.entity.Modality;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record ProfileUpdateRequest(
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 80) String firstName,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 80) String lastName,
        Level level,
        @Size(max = 160) String fieldOfStudy,
        @Size(max = 1000) String academicBackground,
        @Size(max = 500) String goal,
        Modality preferredModality,
        @Min(1) @Max(2000) Integer maxDurationHours,
        @Size(max = 20, message = "20 éléments maximum") Set<@NotBlank @Size(max = 80) String> skills,
        @Size(max = 20, message = "20 éléments maximum") Set<@NotBlank @Size(max = 80) String> interests,
        @Size(max = 10, message = "10 éléments maximum") Set<@NotBlank @Size(max = 100) String> preferredCategories) {
}
