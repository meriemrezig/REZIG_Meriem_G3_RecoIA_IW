#!/usr/bin/env bash
# Initialise les 5 bases et charge les données de démonstration.
# Variables facultatives : PGHOST, PGPORT, PGUSER (défaut postgres), PGPASSWORD.
set -euo pipefail
cd "$(dirname "$0")/../database"
export PGUSER="${PGUSER:-postgres}"
export PGCLIENTENCODING=UTF8
for file in init/*.sql seed/*.sql; do
  echo ">> $file"
  psql -v ON_ERROR_STOP=1 -q -d postgres -f "$file"
done
echo "Bases initialisées."
