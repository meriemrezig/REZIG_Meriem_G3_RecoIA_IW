package com.recoia.recommendation.engine;

import java.util.Map;

/** Similarité cosinus entre deux vecteurs creux : cos(a, b) = a·b / (‖a‖ × ‖b‖). */
public final class CosineSimilarity {

    private CosineSimilarity() {
    }

    public static double between(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        // On parcourt le plus petit vecteur : seuls les termes communs comptent dans le produit scalaire.
        Map<String, Double> small = a.size() <= b.size() ? a : b;
        Map<String, Double> large = small == a ? b : a;
        double dot = 0;
        for (Map.Entry<String, Double> entry : small.entrySet()) {
            dot += entry.getValue() * large.getOrDefault(entry.getKey(), 0.0);
        }
        double norms = norm(a) * norm(b);
        return norms == 0 ? 0.0 : Math.min(1.0, dot / norms);
    }

    private static double norm(Map<String, Double> vector) {
        return Math.sqrt(vector.values().stream().mapToDouble(v -> v * v).sum());
    }
}
