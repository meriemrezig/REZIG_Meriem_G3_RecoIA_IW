package com.recoia.recommendation.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TfIdfModelTest {

    private final TfIdfModel model = new TfIdfModel(List.of(
            List.of("python", "data"),
            List.of("python", "web"),
            List.of("python", "java")));

    @Test
    void rareTermsWeighMoreThanCommonOnes() {
        assertTrue(model.idf("java") > model.idf("python"));
    }

    @Test
    void vectorsAreNormalized() {
        Map<String, Double> vector = model.vectorize(List.of("python", "java", "java"));

        double norm = Math.sqrt(vector.values().stream().mapToDouble(v -> v * v).sum());
        assertEquals(1.0, norm, 1e-9);
    }

    @Test
    void unknownTermsAreIgnored() {
        assertTrue(model.vectorize(List.of("cobol")).isEmpty());
    }

    @Test
    void cosineOfIdenticalVectorsIsOneAndDisjointIsZero() {
        Map<String, Double> java = model.vectorize(List.of("java"));
        Map<String, Double> web = model.vectorize(List.of("web"));

        assertEquals(1.0, CosineSimilarity.between(java, java), 1e-9);
        assertEquals(0.0, CosineSimilarity.between(java, web), 1e-9);
        assertEquals(0.0, CosineSimilarity.between(java, Map.of()), 1e-9);
    }
}
