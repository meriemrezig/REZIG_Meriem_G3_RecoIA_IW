-- Schéma de catalog_db (réexécutable sans perte de données)
\encoding UTF8
\connect catalog_db
SET ROLE recoia;

CREATE TABLE IF NOT EXISTS categories (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(300)
);

CREATE TABLE IF NOT EXISTS formations (
    id             BIGSERIAL PRIMARY KEY,
    title          VARCHAR(200)  NOT NULL,
    description    VARCHAR(4000) NOT NULL,
    category_id    BIGINT        NOT NULL REFERENCES categories (id),
    level          VARCHAR(20)   NOT NULL CHECK (level IN ('DEBUTANT', 'INTERMEDIAIRE', 'AVANCE')),
    modality       VARCHAR(20)   NOT NULL CHECK (modality IN ('EN_LIGNE', 'PRESENTIEL', 'HYBRIDE')),
    duration_hours INTEGER       NOT NULL CHECK (duration_hours > 0),
    provider       VARCHAR(160)  NOT NULL,
    language       VARCHAR(40)   NOT NULL,
    image_url      VARCHAR(500),
    video_url      VARCHAR(500),
    active         BOOLEAN       NOT NULL DEFAULT TRUE,   -- FALSE = supprimée (archivée)
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_formations_category ON formations (category_id);

CREATE TABLE IF NOT EXISTS formation_keywords (
    formation_id BIGINT      NOT NULL REFERENCES formations (id) ON DELETE CASCADE,
    keyword      VARCHAR(80) NOT NULL,
    PRIMARY KEY (formation_id, keyword)
);
