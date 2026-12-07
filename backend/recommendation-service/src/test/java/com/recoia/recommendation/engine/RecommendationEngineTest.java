package com.recoia.recommendation.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RecommendationEngineTest {

    private final RecommendationEngine engine = new RecommendationEngine();

    private final List<FormationDocument> catalog = List.of(
            formation(1, "Python pour la Data Science", "Analyser des données avec Python et Pandas",
                    "Data Science", "Python", "Pandas"),
            formation(2, "Machine Learning avec Python", "Régression et classification avec Scikit-learn",
                    "Data Science", "Python", "machine learning"),
            formation(3, "API REST avec Spring Boot", "Développer des API en Java",
                    "Développement Web", "Java", "Spring Boot", "API"),
            formation(4, "Angular professionnel", "Interfaces web avec Angular et TypeScript",
                    "Développement Web", "Angular", "TypeScript"),
            formation(5, "Sécurité des réseaux", "Pare-feu, VPN et cybersécurité",
                    "Cybersécurité", "réseaux", "cybersécurité"),
            formation(6, "Microservices Java", "Architecture microservices avec Spring Cloud en Java",
                    "Développement Web", "Java", "microservices"));

    private static FormationDocument formation(long id, String title, String description, String category,
                                               String... keywords) {
        return new FormationDocument(id, title, description, category, List.of(keywords),
                "INTERMEDIAIRE", "EN_LIGNE", 20);
    }

    private static StudentSignals student(List<String> skills, Set<Long> favorites, Map<Long, Integer> ratings,
                                          Map<Long, Boolean> feedbacks, Map<Long, Integer> consultations) {
        return new StudentSignals(skills, List.of(), List.of(), null, null, null, null, null, null,
                consultations, favorites, ratings, feedbacks);
    }

    private static StudentSignals withSkills(String... skills) {
        return student(List.of(skills), Set.of(), Map.of(), Map.of(), Map.of());
    }

    private List<Long> ids(StudentSignals student) {
        return engine.recommend(catalog, student, Map.of(), 10).stream()
                .map(ScoredFormation::formationId).toList();
    }

    private double scoreOf(StudentSignals student, long id) {
        return engine.recommend(catalog, student, Map.of(), 10).stream()
                .filter(s -> s.formationId() == id).mapToDouble(ScoredFormation::score)
                .findFirst().orElse(0);
    }

    @Test
    void differentProfilesGetDifferentRecommendations() {
        List<Long> data = ids(withSkills("Python", "Machine Learning"));
        List<Long> web = ids(withSkills("Java", "Spring Boot"));

        assertEquals(2L, data.get(0));
        assertEquals(3L, web.get(0));
        assertNotEquals(data, web);
    }

    @Test
    void scoresAreSortedAndBetweenZeroAndOne() {
        List<ScoredFormation> results = engine.recommend(catalog, withSkills("Python", "Java"), Map.of(), 10);

        assertFalse(results.isEmpty());
        for (int i = 0; i < results.size(); i++) {
            assertTrue(results.get(i).score() >= 0 && results.get(i).score() <= 1);
            if (i > 0) {
                assertTrue(results.get(i - 1).score() >= results.get(i).score());
            }
        }
    }

    @Test
    void limitIsRespected() {
        assertEquals(1, engine.recommend(catalog, withSkills("Java"), Map.of(), 1).size());
    }

    @Test
    void dislikedFormationIsRemovedAndSimilarOnesArePenalized() {
        StudentSignals before = withSkills("Java");
        StudentSignals after = student(List.of("Java"), Set.of(), Map.of(), Map.of(3L, false), Map.of());

        assertFalse(ids(after).contains(3L));
        assertTrue(scoreOf(after, 6) < scoreOf(before, 6), "la formation proche doit baisser");
    }

    @Test
    void badRatingExcludesTheFormation() {
        StudentSignals student = student(List.of("Java"), Set.of(), Map.of(3L, 1), Map.of(), Map.of());

        assertFalse(ids(student).contains(3L));
    }

    @Test
    void favoriteBoostsSimilarFormations() {
        StudentSignals before = withSkills("Java");
        StudentSignals after = student(List.of("Java"), Set.of(1L), Map.of(), Map.of(), Map.of());

        assertTrue(scoreOf(after, 2) > scoreOf(before, 2));
    }

    @Test
    void goodRatingBoostsSimilarFormations() {
        StudentSignals before = withSkills("Java");
        StudentSignals after = student(List.of("Java"), Set.of(), Map.of(1L, 5), Map.of(), Map.of());

        assertTrue(scoreOf(after, 2) > scoreOf(before, 2));
    }

    @Test
    void likedFeedbackBoostsSimilarFormations() {
        StudentSignals before = withSkills("Java");
        StudentSignals after = student(List.of("Java"), Set.of(), Map.of(), Map.of(4L, true), Map.of());

        assertTrue(scoreOf(after, 3) >= scoreOf(before, 3));
        assertTrue(scoreOf(after, 6) >= scoreOf(before, 6));
    }

    @Test
    void consultedFormationIsDemoted() {
        StudentSignals before = withSkills("Java", "Spring Boot");
        StudentSignals after = student(List.of("Java", "Spring Boot"), Set.of(), Map.of(), Map.of(),
                Map.of(3L, 3));

        assertTrue(scoreOf(after, 3) < scoreOf(before, 3));
    }

    @Test
    void communityRatingGivesASmallBonus() {
        double without = scoreOf(withSkills("Java"), 3);
        double with = engine.recommend(catalog, withSkills("Java"), Map.of(3L, new QualitySignal(5.0, 4)), 10)
                .stream().filter(s -> s.formationId() == 3).findFirst().orElseThrow().score();

        assertTrue(with > without);
    }

    @Test
    void preferencesAloneStillProduceSuggestions() {
        StudentSignals empty = new StudentSignals(List.of(), List.of(), List.of(), null, null, null,
                "INTERMEDIAIRE", "EN_LIGNE", 30, Map.of(), Set.of(), Map.of(), Map.of());

        assertFalse(engine.recommend(catalog, empty, Map.of(), 3).isEmpty());
    }

    @Test
    void explanationListsMatchedTerms() {
        ScoredFormation top = engine.recommend(catalog, withSkills("Python"), Map.of(), 1).get(0);

        assertTrue(top.matchedTerms().contains("python"));
        assertTrue(top.explanation().contains("python"));
    }

    @Test
    void similarFormationsExcludeTheReference() {
        List<Long> similar = engine.similarTo(catalog, 3, 3).stream().map(ScoredFormation::formationId).toList();

        assertFalse(similar.contains(3L));
        assertEquals(6L, similar.get(0));
    }

    @Test
    void emptyCatalogGivesNoResult() {
        assertTrue(engine.recommend(List.of(), withSkills("Java"), Map.of(), 5).isEmpty());
    }
}
