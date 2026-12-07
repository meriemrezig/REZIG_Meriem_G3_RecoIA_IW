package com.recoia.catalog.dto;

import java.util.List;

/** Données publiques de la page d'accueil. */
public record HighlightsResponse(long totalFormations, List<CategoryResponse> categories,
                                 List<FormationResponse> latest) {
}
