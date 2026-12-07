-- Schéma de user_db (réexécutable sans perte de données)
\encoding UTF8
\connect user_db
SET ROLE recoia;

CREATE TABLE IF NOT EXISTS users (
    id                  BIGSERIAL PRIMARY KEY,
    email               VARCHAR(160) NOT NULL UNIQUE,
    password_hash       VARCHAR(100) NOT NULL,          -- empreinte BCrypt, jamais en clair
    first_name          VARCHAR(80)  NOT NULL,
    last_name           VARCHAR(80)  NOT NULL,
    role                VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'ETUDIANT')),
    level               VARCHAR(20)  CHECK (level IN ('DEBUTANT', 'INTERMEDIAIRE', 'AVANCE')),
    field_of_study      VARCHAR(160),
    academic_background VARCHAR(1000),
    goal                VARCHAR(500),
    preferred_modality  VARCHAR(20)  CHECK (preferred_modality IN ('EN_LIGNE', 'PRESENTIEL', 'HYBRIDE')),
    max_duration_hours  INTEGER      CHECK (max_duration_hours > 0),
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS user_skills (
    user_id BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    skill   VARCHAR(80) NOT NULL,
    PRIMARY KEY (user_id, skill)
);

CREATE TABLE IF NOT EXISTS user_interests (
    user_id  BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    interest VARCHAR(80) NOT NULL,
    PRIMARY KEY (user_id, interest)
);

CREATE TABLE IF NOT EXISTS user_preferred_categories (
    user_id  BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    category VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id, category)
);
