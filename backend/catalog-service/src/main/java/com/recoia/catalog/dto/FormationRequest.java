package com.recoia.catalog.dto;

import com.recoia.catalog.entity.Level;
import com.recoia.catalog.entity.Modality;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record FormationRequest(
        @NotBlank(message = "Le titre est obligatoire") @Size(max = 200) String title,
        @NotBlank(message = "La description est obligatoire") @Size(max = 4000) String description,
        @NotNull(message = "La catégorie est obligatoire") Long categoryId,
        @NotNull(message = "Le niveau est obligatoire") Level level,
        @NotNull(message = "La modalité est obligatoire") Modality modality,
        @NotNull(message = "La durée est obligatoire") @Min(1) @Max(2000) Integer durationHours,
        @NotBlank(message = "L'établissement est obligatoire") @Size(max = 160) String provider,
        @NotBlank(message = "La langue est obligatoire") @Size(max = 40) String language,

        @Size(max = 500) @Pattern(regexp = FormationRequest.URL, message = "Adresse invalide") String imageUrl,
        @Size(max = 500) @Pattern(regexp = FormationRequest.URL, message = "Adresse invalide") String videoUrl,

        @Size(max = 20, message = "20 mots-clés maximum") Set<@NotBlank @Size(max = 80) String> keywords) {

    /** Vide, chemin interne commençant par « / » ou adresse http(s). */
    public static final String URL = "^$|^(/[^/].*|https?://.+)$";
}
