-- Schéma de analytics_db (réexécutable sans perte de données)
\encoding UTF8
\connect analytics_db
SET ROLE recoia;

-- Historique des indicateurs, alimenté par analytics-service à partir des appels gRPC.
CREATE TABLE IF NOT EXISTS stats_snapshots (
    id                       BIGSERIAL PRIMARY KEY,
    captured_at              TIMESTAMPTZ      NOT NULL DEFAULT now(),
    total_students           BIGINT           NOT NULL,
    total_formations         BIGINT           NOT NULL,
    total_consultations      BIGINT           NOT NULL,
    total_favorites          BIGINT           NOT NULL,
    total_ratings            BIGINT           NOT NULL,
    average_rating           DOUBLE PRECISION NOT NULL,
    accepted_recommendations BIGINT           NOT NULL,
    rejected_recommendations BIGINT           NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_snapshots_date ON stats_snapshots (captured_at);
