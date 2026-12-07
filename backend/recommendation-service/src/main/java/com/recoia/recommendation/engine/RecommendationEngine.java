package com.recoia.recommendation.engine;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Moteur de recommandation basé sur le contenu (Content-Based Filtering).
 *
 * <ol>
 *   <li>Chaque formation devient un document (titre, mots-clés, catégorie, description).</li>
 *   <li>Un modèle TF-IDF est appris sur le catalogue et vectorise formations et profil.</li>
 *   <li>La similarité cosinus mesure la proximité profil ↔ formation.</li>
 *   <li>Les interactions ajustent le score (bonus et pénalités).</li>
 * </ol>
 *
 * La classe est volontairement en Java pur (aucune dépendance Spring) pour être testable seule.
 */
public class RecommendationEngine {

    /** Répétitions = importance d'un champ dans le vecteur. */
    private static final int TITLE_BOOST = 3;
    private static final int KEYWORD_BOOST = 3;
    private static final int CATEGORY_BOOST = 2;
    private static final int SKILL_BOOST = 3;
    private static final int INTEREST_BOOST = 3;
    private static final int PREFERRED_CATEGORY_BOOST = 2;

    private final TextPreprocessor preprocessor = new TextPreprocessor();
    private final EngineWeights weights;

    public RecommendationEngine() {
        this(EngineWeights.defaults());
    }

    public RecommendationEngine(EngineWeights weights) {
        this.weights = weights;
    }

    /**
     * Classe les formations pour un étudiant.
     * Les formations rejetées (« Ne me convient pas » ou note ≤ 2) ne sont plus proposées.
     */
    public List<ScoredFormation> recommend(List<FormationDocument> catalog,
                                           StudentSignals student,
                                           Map<Long, QualitySignal> quality,
                                           int limit) {
        if (catalog.isEmpty() || limit <= 0) {
            return List.of();
        }
        Index index = index(catalog);
        Map<String, Double> profile = index.model().vectorize(profileTerms(student));

        return catalog.stream()
                .filter(f -> !isRejected(f.id(), student))
                .map(f -> score(f, profile, student, quality.get(f.id()), index))
                .filter(s -> s.score() > 0)
                .sorted(Comparator.comparingDouble(ScoredFormation::score).reversed()
                        .thenComparingLong(ScoredFormation::formationId))
                .limit(limit)
                .toList();
    }

    /** Formations les plus proches d'une formation donnée (page de détails). */
    public List<ScoredFormation> similarTo(List<FormationDocument> catalog, long formationId, int limit) {
        Index index = index(catalog);
        Map<String, Double> reference = index.vectors().get(formationId);
        if (reference == null) {
            return List.of();
        }
        return catalog.stream()
                .filter(f -> f.id() != formationId)
                .map(f -> {
                    double similarity = CosineSimilarity.between(reference, index.vectors().get(f.id()));
                    ScoreBreakdown breakdown = new ScoreBreakdown(similarity, 0, 0, 0, 0, 0, 0, 0);
                    List<String> terms = matchedTerms(reference, index.vectors().get(f.id()), index.surfaces());
                    return new ScoredFormation(f.id(), similarity, similarity, breakdown, terms,
                            "Contenu proche de la formation consultée");
                })
                .filter(s -> s.score() > 0)
                .sorted(Comparator.comparingDouble(ScoredFormation::score).reversed())
                .limit(limit)
                .toList();
    }

    private static boolean isRejected(long formationId, StudentSignals student) {
        Integer stars = student.ratings().get(formationId);
        return Boolean.FALSE.equals(student.feedbacks().get(formationId)) || (stars != null && stars <= 2);
    }

    // ------------------------------------------------------------------ indexation

    private record Index(TfIdfModel model,
                         Map<Long, Map<String, Double>> vectors,
                         Map<String, String> surfaces) {
    }

    private Index index(List<FormationDocument> catalog) {
        Map<String, String> surfaces = new HashMap<>();
        Map<Long, List<String>> documents = new LinkedHashMap<>();
        for (FormationDocument formation : catalog) {
            List<String> terms = new ArrayList<>();
            addTerms(terms, formation.title(), TITLE_BOOST, surfaces);
            formation.keywords().forEach(k -> addTerms(terms, k, KEYWORD_BOOST, surfaces));
            addTerms(terms, formation.category(), CATEGORY_BOOST, surfaces);
            addTerms(terms, formation.description(), 1, surfaces);
            documents.put(formation.id(), terms);
        }
        TfIdfModel model = new TfIdfModel(documents.values());
        Map<Long, Map<String, Double>> vectors = new HashMap<>();
        documents.forEach((id, terms) -> vectors.put(id, model.vectorize(terms)));
        return new Index(model, vectors, surfaces);
    }

    private List<String> profileTerms(StudentSignals student) {
        List<String> terms = new ArrayList<>();
        student.skills().forEach(s -> addTerms(terms, s, SKILL_BOOST, null));
        student.interests().forEach(i -> addTerms(terms, i, INTEREST_BOOST, null));
        student.preferredCategories().forEach(c -> addTerms(terms, c, PREFERRED_CATEGORY_BOOST, null));
        addTerms(terms, student.fieldOfStudy(), 1, null);
        addTerms(terms, student.background(), 1, null);
        addTerms(terms, student.goal(), 1, null);
        return terms;
    }

    private void addTerms(List<String> target, String text, int times, Map<String, String> surfaces) {
        for (TextPreprocessor.Token token : preprocessor.tokenize(text)) {
            for (int i = 0; i < times; i++) {
                target.add(token.term());
            }
            if (surfaces != null) {
                surfaces.putIfAbsent(token.term(), token.surface());
            }
        }
    }

    // ------------------------------------------------------------------ calcul du score

    private ScoredFormation score(FormationDocument formation,
                                  Map<String, Double> profile,
                                  StudentSignals student,
                                  QualitySignal quality,
                                  Index index) {
        long id = formation.id();
        Map<String, Double> vector = index.vectors().get(id);

        double cosine = CosineSimilarity.between(profile, vector);

        double favoriteSimilarity = closest(id, vector, weighted(student.favorites()), index);

        Map<Long, Double> liked = new HashMap<>();
        Map<Long, Double> rejected = new HashMap<>();
        student.feedbacks().forEach((other, positive) -> (positive ? liked : rejected).put(other, 1.0));

        Map<Long, Double> wellRated = new HashMap<>();
        student.ratings().forEach((other, stars) -> {
            if (stars >= 4) {
                wellRated.put(other, (stars - 3) / 2.0);        // 4★ → 0,5 ; 5★ → 1
            } else if (stars <= 2) {
                rejected.merge(other, (3 - stars) / 2.0, Math::max);
            }
        });

        ScoreBreakdown breakdown = new ScoreBreakdown(
                // Un profil (quelques mots) comparé à une description complète dépasse rarement 0,5 :
                // on ramène le cosinus sur l'échelle 0–1, sans changer l'ordre des formations.
                weights.content() * Math.min(1.0, cosine / weights.fullMatchCosine()),
                weights.favorite() * favoriteSimilarity,
                weights.rating() * closest(id, vector, wellRated, index),
                weights.liked() * closest(id, vector, liked, index),
                preferenceBonus(formation, student),
                qualityBonus(quality),
                weights.rejection() * closest(id, vector, rejected, index),
                seenPenalty(id, student));

        List<String> matched = matchedTerms(profile, vector, index.surfaces());
        return new ScoredFormation(id, breakdown.total(), cosine, breakdown, matched,
                explain(breakdown, matched));
    }

    private static Map<Long, Double> weighted(Collection<Long> ids) {
        return ids.stream().collect(Collectors.toMap(i -> i, i -> 1.0));
    }

    /** Plus forte similarité (pondérée) entre la formation et un ensemble de formations de référence. */
    private double closest(long selfId, Map<String, Double> vector, Map<Long, Double> references, Index index) {
        double best = 0;
        for (Map.Entry<Long, Double> reference : references.entrySet()) {
            Map<String, Double> other = index.vectors().get(reference.getKey());
            if (reference.getKey() == selfId || other == null) {
                continue;
            }
            best = Math.max(best, reference.getValue() * CosineSimilarity.between(vector, other));
        }
        return best;
    }

    private double preferenceBonus(FormationDocument formation, StudentSignals student) {
        double bonus = 0;
        if (student.level() != null && student.level().equalsIgnoreCase(formation.level())) {
            bonus += weights.levelMatch();
        }
        if (student.preferredModality() != null
                && student.preferredModality().equalsIgnoreCase(formation.modality())) {
            bonus += weights.modalityMatch();
        }
        if (student.maxDurationHours() != null && formation.durationHours() <= student.maxDurationHours()) {
            bonus += weights.durationMatch();
        }
        return bonus;
    }

    private double qualityBonus(QualitySignal quality) {
        if (quality == null || quality.ratingCount() < 2 || quality.averageRating() <= 3) {
            return 0;
        }
        return weights.quality() * (quality.averageRating() - 3) / 2.0;
    }

    /** Une formation déjà connue est rétrogradée, davantage si elle a été consultée souvent. */
    private double seenPenalty(long formationId, StudentSignals student) {
        int views = student.consultations().getOrDefault(formationId, 0);
        boolean known = student.favorites().contains(formationId) || student.ratings().containsKey(formationId);
        if (views == 0) {
            return known ? weights.seen() * 0.5 : 0;
        }
        return weights.seen() * Math.min(1.0, 0.5 + 0.25 * (views - 1));
    }

    /** Les termes qui contribuent le plus au produit scalaire : ils justifient la recommandation. */
    private List<String> matchedTerms(Map<String, Double> a, Map<String, Double> b, Map<String, String> surfaces) {
        return a.keySet().stream()
                .filter(b::containsKey)
                .sorted(Comparator.<String>comparingDouble(t -> a.get(t) * b.get(t)).reversed()
                        .thenComparing(Comparator.naturalOrder()))
                .limit(4)
                .map(t -> surfaces.getOrDefault(t, t))
                .toList();
    }

    private String explain(ScoreBreakdown b, List<String> matched) {
        List<String> reasons = new ArrayList<>();
        if (!matched.isEmpty()) {
            reasons.add("Correspond à votre profil : " + String.join(", ", matched));
        }
        if (b.favoriteBonus() >= 0.02) {
            reasons.add("proche de vos favoris");
        }
        if (b.likedBonus() >= 0.02) {
            reasons.add("proche de recommandations acceptées");
        }
        if (b.ratingBonus() >= 0.015) {
            reasons.add("proche de formations que vous avez bien notées");
        }
        if (b.qualityBonus() >= 0.025) {
            reasons.add("bien notée par les étudiants");
        }
        if (reasons.isEmpty()) {
            return "Suggestion basée sur vos préférences. Complétez votre profil pour affiner les résultats.";
        }
        String text = String.join(" · ", reasons);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
