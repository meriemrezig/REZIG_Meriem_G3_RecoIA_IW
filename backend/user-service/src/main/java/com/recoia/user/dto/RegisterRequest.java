package com.recoia.user.dto;

import com.recoia.user.entity.Level;
import com.recoia.user.entity.Modality;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** Inscription d'un étudiant. Le rôle n'est volontairement pas choisi par le client. */
public record RegisterRequest(
        @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") @Size(max = 160)
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 72, message = "Entre 8 et 72 caractères")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).*$", message = "Au moins une lettre et un chiffre")
        String password,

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
