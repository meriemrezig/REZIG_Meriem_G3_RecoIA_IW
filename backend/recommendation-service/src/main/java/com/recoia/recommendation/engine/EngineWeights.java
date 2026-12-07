package com.recoia.recommendation.engine;

/**
 * Poids du score hybride. Les regrouper ici permet de les ajuster
 * (ou de les expliquer à la soutenance) sans toucher à l'algorithme.
 */
public record EngineWeights(
        double content,
        double favorite,
        double rating,
        double liked,
        double rejection,
        double levelMatch,
        double modalityMatch,
        double durationMatch,
        double quality,
        double seen,
        double fullMatchCosine) {

    public static EngineWeights defaults() {
        return new EngineWeights(
                0.70,   // proximité profil ↔ formation (TF-IDF + cosinus)
                0.15,   // proximité avec les favoris
                0.10,   // proximité avec les formations bien notées par l'étudiant
                0.15,   // proximité avec les recommandations acceptées
                0.35,   // pénalité de proximité avec les formations rejetées
                0.06,   // niveau recherché
                0.03,   // modalité préférée
                0.02,   // durée compatible
                0.05,   // note moyenne de la communauté
                0.12,   // formation déjà consultée / connue
                0.50);  // cosinus considéré comme une correspondance totale (calibrage)
    }
}
