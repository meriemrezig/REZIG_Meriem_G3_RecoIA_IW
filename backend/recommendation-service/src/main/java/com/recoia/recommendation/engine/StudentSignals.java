package com.recoia.recommendation.engine;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tout ce que le moteur sait d'un étudiant : profil déclaré (texte et préférences)
 * et interactions observées.
 *
 * @param consultations nombre de consultations par identifiant de formation
 * @param ratings       note (1 à 5) par identifiant de formation
 * @param feedbacks     true = « Me convient », false = « Ne me convient pas »
 */
public record StudentSignals(
        List<String> skills,
        List<String> interests,
        List<String> preferredCategories,
        String fieldOfStudy,
        String background,
        String goal,
        String level,
        String preferredModality,
        Integer maxDurationHours,
        Map<Long, Integer> consultations,
        Set<Long> favorites,
        Map<Long, Integer> ratings,
        Map<Long, Boolean> feedbacks) {
}
