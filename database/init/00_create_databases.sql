-- À exécuter avec un super-utilisateur PostgreSQL :
--   psql -U postgres -f database/init/00_create_databases.sql
-- Crée le rôle applicatif (mot de passe de développement) et les cinq bases.
SELECT 'CREATE ROLE recoia LOGIN PASSWORD ''recoia'''
 WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'recoia')\gexec

SELECT format('CREATE DATABASE %I OWNER recoia ENCODING ''UTF8'' TEMPLATE template0', name)
  FROM unnest(ARRAY['user_db', 'catalog_db', 'interaction_db', 'reco_db', 'analytics_db']) AS name
 WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = name)\gexec
