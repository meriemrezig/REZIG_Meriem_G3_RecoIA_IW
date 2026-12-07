-- Fichier généré par scripts/generate_seed.py (ne pas modifier à la main)
\encoding UTF8
\connect analytics_db
BEGIN;
TRUNCATE stats_snapshots RESTART IDENTITY CASCADE;

INSERT INTO stats_snapshots (captured_at, total_students, total_formations, total_consultations, total_favorites, total_ratings, average_rating, accepted_recommendations, rejected_recommendations) VALUES
  ('2026-10-05 12:00:00+00', 34, 64, 282, 37, 78, 3.58, 60, 28),
  ('2026-10-12 12:00:00+00', 34, 64, 304, 43, 84, 3.57, 66, 33),
  ('2026-10-19 12:00:00+00', 34, 64, 331, 44, 93, 3.59, 67, 38),
  ('2026-10-26 12:00:00+00', 34, 64, 361, 49, 99, 3.63, 70, 47),
  ('2026-11-02 12:00:00+00', 34, 64, 383, 53, 104, 3.62, 75, 55),
  ('2026-11-09 12:00:00+00', 34, 64, 411, 57, 110, 3.61, 79, 59),
  ('2026-11-16 12:00:00+00', 34, 64, 430, 61, 122, 3.64, 86, 62),
  ('2026-11-23 12:00:00+00', 34, 64, 455, 67, 127, 3.62, 95, 66);

COMMIT;
