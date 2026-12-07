-- Schéma de reco_db (réexécutable sans perte de données)
\encoding UTF8
\connect reco_db
SET ROLE recoia;

-- Une ligne par couple (étudiant, formation) déjà recommandé.
CREATE TABLE IF NOT EXISTS recommendations (
    id                    BIGSERIAL PRIMARY KEY,
    user_id               BIGINT           NOT NULL,
    formation_id          BIGINT           NOT NULL,
    score                 DOUBLE PRECISION NOT NULL,
    cosine_similarity     DOUBLE PRECISION NOT NULL,
    content_score         DOUBLE PRECISION NOT NULL,
    favorite_bonus        DOUBLE PRECISION NOT NULL,
    rating_bonus          DOUBLE PRECISION NOT NULL,
    liked_bonus           DOUBLE PRECISION NOT NULL,
    preference_bonus      DOUBLE PRECISION NOT NULL,
    quality_bonus         DOUBLE PRECISION NOT NULL,
    rejection_penalty     DOUBLE PRECISION NOT NULL,
    seen_penalty          DOUBLE PRECISION NOT NULL,
    matched_terms         VARCHAR(300),
    explanation           VARCHAR(600)     NOT NULL,
    rank_position         INTEGER          NOT NULL,
    active                BOOLEAN          NOT NULL DEFAULT TRUE,  -- présente dans la liste actuelle
    times_recommended     INTEGER          NOT NULL DEFAULT 1,
    first_recommended_at  TIMESTAMPTZ      NOT NULL DEFAULT now(),
    last_recommended_at   TIMESTAMPTZ      NOT NULL DEFAULT now(),
    UNIQUE (user_id, formation_id)
);
CREATE INDEX IF NOT EXISTS idx_recommendations_formation ON recommendations (formation_id);
