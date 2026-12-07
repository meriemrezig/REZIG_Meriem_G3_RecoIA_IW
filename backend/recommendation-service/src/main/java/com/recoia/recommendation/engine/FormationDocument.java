package com.recoia.recommendation.engine;

import java.util.List;

/** Formation telle que vue par le moteur : uniquement les données utiles au calcul. */
public record FormationDocument(
        long id,
        String title,
        String description,
        String category,
        List<String> keywords,
        String level,
        String modality,
        int durationHours) {
}
