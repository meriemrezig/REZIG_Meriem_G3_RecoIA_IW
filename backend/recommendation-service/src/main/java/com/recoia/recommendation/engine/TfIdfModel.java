package com.recoia.recommendation.engine;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Modèle TF-IDF appris sur le catalogue.
 *
 * <pre>
 *   tf(t, d)  = 1 + ln(nombre d'occurrences de t dans d)
 *   idf(t)    = ln((1 + N) / (1 + df(t))) + 1
 *   poids     = tf × idf, puis vecteur normalisé (norme euclidienne = 1)
 * </pre>
 *
 * Un vecteur est une table « terme → poids » (représentation creuse).
 */
public class TfIdfModel {

    private final Map<String, Double> idf = new HashMap<>();

    public TfIdfModel(Collection<List<String>> documents) {
        Map<String, Integer> documentFrequency = new HashMap<>();
        for (List<String> terms : documents) {
            for (String term : new HashSet<>(terms)) {
                documentFrequency.merge(term, 1, Integer::sum);
            }
        }
        int total = documents.size();
        documentFrequency.forEach((term, df) ->
                idf.put(term, Math.log((1.0 + total) / (1.0 + df)) + 1.0));
    }

    /** Vectorise une liste de termes. Les termes inconnus du catalogue sont ignorés. */
    public Map<String, Double> vectorize(List<String> terms) {
        Map<String, Integer> counts = new HashMap<>();
        for (String term : terms) {
            if (idf.containsKey(term)) {
                counts.merge(term, 1, Integer::sum);
            }
        }
        Map<String, Double> vector = new HashMap<>();
        counts.forEach((term, count) -> vector.put(term, (1.0 + Math.log(count)) * idf.get(term)));
        return normalize(vector);
    }

    public double idf(String term) {
        return idf.getOrDefault(term, 0.0);
    }

    private static Map<String, Double> normalize(Map<String, Double> vector) {
        double norm = Math.sqrt(vector.values().stream().mapToDouble(v -> v * v).sum());
        if (norm == 0) {
            return vector;
        }
        vector.replaceAll((term, value) -> value / norm);
        return vector;
    }
}
