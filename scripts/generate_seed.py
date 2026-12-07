# -*- coding: utf-8 -*-
"""Génère les scripts SQL de données de démonstration (résultat déterministe).

Usage : python scripts/generate_seed.py        (nécessite : pip install bcrypt)
"""
import random
import unicodedata
from datetime import datetime, timedelta
from pathlib import Path

import bcrypt

from seed_catalog import CATEGORIES, FORMATIONS, PROVIDERS

random.seed(2026)
ROOT = Path(__file__).resolve().parent.parent
SEED_DIR = ROOT / "database" / "seed"
NOW = datetime(2026, 11, 30, 12, 0, 0)

ADMIN_PASSWORD = "Admin@2026"
STUDENT_PASSWORD = "Etudiant@2026"

LEVELS = {"D": "DEBUTANT", "I": "INTERMEDIAIRE", "A": "AVANCE"}
MODALITIES = {"L": "EN_LIGNE", "P": "PRESENTIEL", "H": "HYBRIDE"}


def sql(value):
    if value is None:
        return "NULL"
    if isinstance(value, bool):
        return "TRUE" if value else "FALSE"
    if isinstance(value, (int, float)):
        return str(value)
    if isinstance(value, datetime):
        return "'" + value.strftime("%Y-%m-%d %H:%M:%S+00") + "'"
    return "'" + str(value).replace("'", "''") + "'"


def insert(table, columns, rows):
    if not rows:
        return ""
    values = ",\n".join("  (" + ", ".join(sql(v) for v in row) + ")" for row in rows)
    return f"INSERT INTO {table} ({', '.join(columns)}) VALUES\n{values};\n\n"


def reset_sequence(table):
    return (f"SELECT setval(pg_get_serial_sequence('{table}', 'id'), "
            f"COALESCE((SELECT MAX(id) FROM {table}), 1));\n")


def write(name, database, tables, body):
    header = ("-- Fichier généré par scripts/generate_seed.py (ne pas modifier à la main)\n"
              "\\encoding UTF8\n"
              f"\\connect {database}\n"
              "BEGIN;\n"
              f"TRUNCATE {', '.join(tables)} RESTART IDENTITY CASCADE;\n\n")
    (SEED_DIR / name).write_text(header + body + "COMMIT;\n", encoding="utf-8")


def slug(text):
    return unicodedata.normalize("NFD", text).encode("ascii", "ignore").decode().lower().replace(" ", "")


def password_hash(password):
    # coût 10 : identique à la valeur par défaut de BCryptPasswordEncoder
    return bcrypt.hashpw(password.encode(), bcrypt.gensalt(rounds=10, prefix=b"2a")).decode()


# ---------------------------------------------------------------- catalogue
categories, formations, keywords = [], [], []
by_category = {}
for category_id, (name, description, image) in enumerate(CATEGORIES, start=1):
    categories.append((category_id, name, description))
    lines = [line for line in FORMATIONS[name].strip().splitlines() if line]
    for line in lines:
        title, level, modality, hours, words, text = line.split("|")
        formation_id = len(formations) + 1
        created = NOW - timedelta(days=random.randint(70, 240))
        video = "/videos/presentation.mp4" if formation_id % 5 == 1 else None
        formations.append((formation_id, title, text, category_id, LEVELS[level], MODALITIES[modality],
                           int(hours), random.choice(PROVIDERS), "Français",
                           f"/images/categories/{image}.svg", video, True, created, created))
        word_list = words.split(";")
        keywords += [(formation_id, w) for w in word_list]
        by_category.setdefault(name, []).append((formation_id, LEVELS[level]))

# ---------------------------------------------------------------- étudiants
# Profils types : (filière, catégories d'affinité, compétences, centres d'intérêt, objectif)
ARCHETYPES = [
    ("Informatique - Science des données", ["Data Science & IA", "Bases de données"],
     ["Python", "SQL", "Statistiques", "Pandas", "R"],
     ["Intelligence artificielle", "Machine learning", "Visualisation de données", "Big Data", "Systèmes de recommandation"],
     "Devenir data scientist"),
    ("Informatique - Ingénierie du web", ["Développement Web", "Génie logiciel"],
     ["Java", "JavaScript", "HTML", "CSS", "TypeScript", "SQL"],
     ["Angular", "Microservices", "API REST", "Spring Boot", "Architecture logicielle"],
     "Devenir développeur full stack"),
    ("Informatique - Systèmes mobiles", ["Développement Mobile", "Design & UX"],
     ["Kotlin", "JavaScript", "Dart", "Java"],
     ["Applications mobiles", "Flutter", "React Native", "Android", "Ergonomie"],
     "Publier des applications mobiles"),
    ("Informatique - Sécurité des systèmes", ["Cybersécurité", "Réseaux & Cloud"],
     ["Linux", "Réseaux", "Python", "TCP/IP"],
     ["Cybersécurité", "Cryptographie", "Pentest", "Sécurité web"],
     "Travailler comme analyste en cybersécurité"),
    ("Informatique - Réseaux et systèmes", ["Réseaux & Cloud", "Cybersécurité"],
     ["Linux", "Shell", "Docker", "Git"],
     ["Cloud", "DevOps", "Kubernetes", "Automatisation"],
     "Devenir ingénieur DevOps"),
    ("Design numérique et multimédia", ["Design & UX", "Marketing digital"],
     ["Figma", "Illustrator", "HTML", "CSS"],
     ["UX", "Identité visuelle", "Motion design", "Accessibilité"],
     "Concevoir des interfaces centrées sur l'utilisateur"),
    ("Management et commerce numérique", ["Marketing digital", "Design & UX"],
     ["Communication", "Rédaction", "Excel"],
     ["Community management", "SEO", "Contenu vidéo", "Réseaux sociaux"],
     "Piloter la communication digitale d'une entreprise"),
]

FIRST_NAMES = ["Amina", "Yacine", "Lina", "Sofiane", "Meriem", "Rayan", "Imane", "Nassim", "Sarah", "Walid",
               "Asma", "Karim", "Nour", "Anis", "Feriel", "Mehdi", "Houda", "Samy", "Ikram", "Riad",
               "Chahinez", "Adel", "Yasmine", "Hichem", "Rania", "Bilal", "Selma", "Amine", "Dounia", "Farouk",
               "Maroua", "Ilyes", "Katia", "Zakaria"]
LAST_NAMES = ["Benali", "Cherif", "Haddad", "Mansouri", "Belkacem", "Bouzid", "Saidi", "Ziani", "Khelifi",
              "Hamidi", "Amrani", "Boudiaf", "Ferhat", "Guerroudj", "Lounis", "Meziane", "Ould Ali",
              "Rahmani", "Slimani", "Taleb", "Yahiaoui", "Zerrouki", "Brahimi", "Djebbar", "Kaci",
              "Mokrane", "Nait", "Sahraoui", "Toumi", "Bensalem", "Chaouche", "Derradji", "Idir", "Larbi"]

# Trois comptes de démonstration aux profils bien distincts
SHOWCASE = [("data@recoia.dz", 0), ("web@recoia.dz", 1), ("cyber@recoia.dz", 3)]

users, skills, interests, preferred = [], [], [], []
students = []
admin_hash = password_hash(ADMIN_PASSWORD)
student_hash = password_hash(STUDENT_PASSWORD)
joined = NOW - timedelta(days=300)
for admin_id, (email, first, last) in enumerate(
        [("admin@recoia.dz", "Nadia", "Administratrice"), ("admin2@recoia.dz", "Omar", "Gestionnaire")], start=1):
    users.append((admin_id, email, admin_hash, first, last, "ADMIN", None, None, None, None, None, None, True, joined))

for index in range(34):
    user_id = index + 3
    first, last = FIRST_NAMES[index], LAST_NAMES[index]
    if index < len(SHOWCASE):
        email, archetype_index = SHOWCASE[index]
    else:
        email = f"{slug(first)}.{slug(last)}@etu.recoia.dz"
        archetype_index = index % len(ARCHETYPES)
    field, affinity, skill_pool, interest_pool, goal = ARCHETYPES[archetype_index]
    level = random.choice(["DEBUTANT", "INTERMEDIAIRE", "INTERMEDIAIRE", "AVANCE"])
    modality = random.choice(["EN_LIGNE", "PRESENTIEL", "HYBRIDE"])
    background = random.choice(["Licence en informatique, actuellement en Master 1",
                                "Master 2 en cours après une licence",
                                "Licence 3 avec un stage en entreprise",
                                "Ingénieur d'état en préparation"])
    created = NOW - timedelta(days=random.randint(60, 200))
    users.append((user_id, email, student_hash, first, last, "ETUDIANT", level, field, background, goal,
                  modality, random.choice([None, 30, 40, 60]), True, created))
    skills += [(user_id, s) for s in random.sample(skill_pool, 3)]
    interests += [(user_id, i) for i in random.sample(interest_pool, 3)]
    preferred.append((user_id, affinity[0]))
    students.append((user_id, affinity, level, created))

# ---------------------------------------------------------------- interactions
consultations, ratings, favorites, feedbacks = [], [], [], []
all_ids = [f[0] for f in formations]


def moment(after):
    seconds = int((NOW - after).total_seconds())
    return after + timedelta(seconds=random.randint(3600, seconds - 60))


for user_id, affinity, level, created in students:
    liked_pool = [fid for name in affinity for fid, _ in by_category[name]]
    other_pool = [fid for fid in all_ids if fid not in liked_pool]
    viewed = random.sample(liked_pool, min(6, len(liked_pool))) + random.sample(other_pool, 3)
    for formation_id in viewed:
        for _ in range(random.choice([1, 1, 1, 2, 3])):
            consultations.append((user_id, formation_id, moment(created)))
    good, unrelated = viewed[:-3], viewed[-3:]
    for formation_id in random.sample(good, 3):
        comment = random.choice([None, "Contenu clair et bien structuré.", "Exercices très utiles.",
                                 "Bon rythme, je recommande."])
        ratings.append((user_id, formation_id, random.choice([3, 4, 4, 5, 5]), comment, moment(created)))
    ratings.append((user_id, unrelated[0], random.choice([1, 2, 3]), None, moment(created)))
    for formation_id in random.sample(good, 2):
        favorites.append((user_id, formation_id, moment(created)))
    remaining = [fid for fid in liked_pool if fid not in viewed[-3:]]
    for formation_id in random.sample(remaining, 3):
        feedbacks.append((user_id, formation_id, random.random() < 0.85, moment(created)))
    for formation_id in unrelated[1:]:
        feedbacks.append((user_id, formation_id, random.random() < 0.15, moment(created)))

consultations.sort(key=lambda c: c[2])

# ---------------------------------------------------------------- écriture
SEED_DIR.mkdir(parents=True, exist_ok=True)

write("01_user_db_seed.sql", "user_db",
      ["users", "user_skills", "user_interests", "user_preferred_categories"],
      insert("users", ["id", "email", "password_hash", "first_name", "last_name", "role", "level",
                       "field_of_study", "academic_background", "goal", "preferred_modality",
                       "max_duration_hours", "active", "created_at"], users)
      + insert("user_skills", ["user_id", "skill"], skills)
      + insert("user_interests", ["user_id", "interest"], interests)
      + insert("user_preferred_categories", ["user_id", "category"], preferred)
      + reset_sequence("users"))

write("02_catalog_db_seed.sql", "catalog_db", ["categories", "formations", "formation_keywords"],
      insert("categories", ["id", "name", "description"], categories)
      + insert("formations", ["id", "title", "description", "category_id", "level", "modality",
                              "duration_hours", "provider", "language", "image_url", "video_url", "active",
                              "created_at", "updated_at"], formations)
      + insert("formation_keywords", ["formation_id", "keyword"], keywords)
      + reset_sequence("categories") + reset_sequence("formations"))

write("03_interaction_db_seed.sql", "interaction_db", ["consultations", "ratings", "favorites", "feedbacks"],
      insert("consultations", ["user_id", "formation_id", "viewed_at"], consultations)
      + insert("ratings", ["user_id", "formation_id", "score", "comment", "updated_at"], ratings)
      + insert("favorites", ["user_id", "formation_id", "created_at"], favorites)
      + insert("feedbacks", ["user_id", "formation_id", "liked", "updated_at"], feedbacks))

# Historique hebdomadaire : cumuls réellement calculés à partir des dates ci-dessus
snapshots = []
for weeks_ago in range(8, 0, -1):
    at = NOW - timedelta(weeks=weeks_ago)
    seen_ratings = [r for r in ratings if r[4] <= at]
    average = round(sum(r[2] for r in seen_ratings) / len(seen_ratings), 2) if seen_ratings else 0
    snapshots.append((at,
                      sum(1 for u in users if u[5] == "ETUDIANT" and u[13] <= at),
                      sum(1 for f in formations if f[12] <= at),
                      sum(1 for c in consultations if c[2] <= at),
                      sum(1 for f in favorites if f[2] <= at),
                      len(seen_ratings), average,
                      sum(1 for f in feedbacks if f[2] and f[3] <= at),
                      sum(1 for f in feedbacks if not f[2] and f[3] <= at)))

write("05_analytics_db_seed.sql", "analytics_db", ["stats_snapshots"],
      insert("stats_snapshots", ["captured_at", "total_students", "total_formations", "total_consultations",
                                 "total_favorites", "total_ratings", "average_rating",
                                 "accepted_recommendations", "rejected_recommendations"], snapshots))

print(f"{len(users) - 2} étudiants, 2 administrateurs, {len(formations)} formations, "
      f"{len(consultations)} consultations, {len(ratings)} notes, {len(favorites)} favoris, "
      f"{len(feedbacks)} feedbacks")
