-- Schéma de interaction_db (réexécutable sans perte de données)
\encoding UTF8
\connect interaction_db
SET ROLE recoia;

-- user_id et formation_id référencent d'autres bases : pas de clé étrangère (database per service).
CREATE TABLE IF NOT EXISTS consultations (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL,
    formation_id BIGINT      NOT NULL,
    viewed_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_consultations_user ON consultations (user_id);
CREATE INDEX IF NOT EXISTS idx_consultations_formation ON consultations (formation_id);

CREATE TABLE IF NOT EXISTS ratings (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL,
    formation_id BIGINT      NOT NULL,
    score        INTEGER     NOT NULL CHECK (score BETWEEN 1 AND 5),
    comment      VARCHAR(500),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, formation_id)
);

CREATE TABLE IF NOT EXISTS favorites (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL,
    formation_id BIGINT      NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, formation_id)
);

CREATE TABLE IF NOT EXISTS feedbacks (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL,
    formation_id BIGINT      NOT NULL,
    liked        BOOLEAN     NOT NULL,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, formation_id)
);
