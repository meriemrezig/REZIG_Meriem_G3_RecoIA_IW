#!/usr/bin/env bash
# Exécuté par l'image PostgreSQL au premier démarrage du conteneur (voir docker-compose.yml).
set -euo pipefail
cd /recoia-db
for file in init/*.sql seed/*.sql; do
  echo ">> $file"
  psql -v ON_ERROR_STOP=1 -q -U "$POSTGRES_USER" -d postgres -f "$file"
done
