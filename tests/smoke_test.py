#!/usr/bin/env python3
"""Test de bout en bout à travers la passerelle (services démarrés, données de démonstration chargées).

    python tests/smoke_test.py                      (passerelle sur http://localhost:8080)
    python tests/smoke_test.py http://hote:port

Aucune bibliothèque à installer. Les données créées par le test sont supprimées à la fin.
"""
import json
import sys
import time
import urllib.error
import urllib.request

BASE = sys.argv[1].rstrip("/") if len(sys.argv) > 1 else "http://localhost:8080"
failures = []


def call(method, path, token=None, body=None):
    """Retourne (code HTTP, corps JSON ou None)."""
    request = urllib.request.Request(BASE + path, method=method)
    if token:
        request.add_header("Authorization", "Bearer " + token)
    if body is not None:
        request.add_header("Content-Type", "application/json")
        request.data = json.dumps(body).encode()
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            raw = response.read()
            return response.status, json.loads(raw) if raw else None
    except urllib.error.HTTPError as error:
        raw = error.read()
        try:
            return error.code, json.loads(raw)
        except ValueError:
            return error.code, None
    except urllib.error.URLError as error:
        sys.exit(f"Passerelle injoignable ({BASE}) : {error.reason}")


def check(label, condition, detail=""):
    print(("  OK    " if condition else "  ECHEC ") + label + ("" if condition else f"  -> {detail}"))
    if not condition:
        failures.append(label)
    return condition


def login(email, password):
    status, body = call("POST", "/api/auth/login", body={"email": email, "password": password})
    if not check(f"connexion {email}", status == 200 and body and body.get("token"), (status, body)):
        sys.exit(1)
    return body["token"]


print("Sécurité")
status, _ = call("GET", "/api/users/me")
check("sans jeton : 401", status == 401, status)
status, _ = call("POST", "/api/auth/login", body={"email": "data@recoia.dz", "password": "mauvais-mot-de-passe1"})
check("mauvais mot de passe : 401", status == 401, status)
student = login("data@recoia.dz", "Etudiant@2026")
admin = login("admin@recoia.dz", "Admin@2026")
status, _ = call("POST", "/api/analytics/graphql", student, {"query": "{ totalStudents }"})
check("étudiant sur les statistiques : 403", status == 403, status)
status, _ = call("POST", "/api/catalog/categories", student, {"name": "Interdit"})
check("étudiant qui modifie le catalogue : 403", status == 403, status)

print("Étudiant")
status, profile = call("GET", "/api/users/me", student)
check("profil", status == 200 and profile["role"] == "ETUDIANT", status)
status, page = call("GET", "/api/catalog/formations?search=python&page=0&size=5&sort=title", student)
check("recherche « python »", status == 200 and page["totalElements"] > 0, (status, page))
status, recos = call("GET", "/api/recommendations/me?limit=5", student)
ok = status == 200 and len(recos["items"]) == 5
check("5 recommandations (gRPC vers user, catalog, interaction)", ok, (status, recos))
if ok:
    scores = [item["score"] for item in recos["items"]]
    check("scores classés par ordre décroissant", scores == sorted(scores, reverse=True), scores)
    target = recos["items"][0]["formation"]["id"]
    status, before = call("GET", "/api/interactions/me", student)
    previous = next((f["liked"] for f in before["feedbacks"] if f["formationId"] == target), None)
    status, _ = call("PUT", f"/api/interactions/feedbacks/{target}", student, {"liked": False})
    check("feedback « Ne me convient pas »", status in (200, 201, 204), status)
    status, after = call("GET", "/api/recommendations/me?limit=12", student)
    check("la formation rejetée disparaît",
          status == 200 and target not in [i["formation"]["id"] for i in after["items"]], target)
    # remise dans l'état initial
    if previous is None:
        call("DELETE", f"/api/interactions/feedbacks/{target}", student)
    else:
        call("PUT", f"/api/interactions/feedbacks/{target}", student, {"liked": previous})
other = login("cyber@recoia.dz", "Etudiant@2026")
status, others = call("GET", "/api/recommendations/me?limit=5", other)
check("profils différents : recommandations différentes",
      status == 200 and ok and [i["formation"]["id"] for i in others["items"]]
      != [i["formation"]["id"] for i in recos["items"]], status)

print("Administrateur")
status, categories = call("GET", "/api/catalog/categories", admin)
check("catégories", status == 200 and categories, status)
new = {"title": f"Formation de test {int(time.time())}", "description": "Créée par le test automatique.",
       "categoryId": categories[0]["id"], "level": "DEBUTANT", "modality": "EN_LIGNE", "durationHours": 3,
       "provider": "Test", "language": "Français", "imageUrl": "", "videoUrl": "", "keywords": ["test"]}
status, created = call("POST", "/api/catalog/formations", admin, new)
if check("ajout d'une formation", status == 201, (status, created)):
    path = f"/api/catalog/formations/{created['id']}"
    status, updated = call("PUT", path, admin, {**new, "durationHours": 4})
    check("modification", status == 200 and updated["durationHours"] == 4, (status, updated))
    status, _ = call("DELETE", path, admin)
    check("suppression", status == 204, status)
    status, _ = call("GET", path, admin)
    check("formation supprimée : 404", status == 404, status)
query = ("{ platformStats { totalStudents totalFormations acceptedRecommendations rejectedRecommendations }"
         " topViewedFormations(limit: 3) { title count } topRecommendedFormations(limit: 3) { title count } }")
status, graph = call("POST", "/api/analytics/graphql", admin, {"query": query})
data = (graph or {}).get("data")
if check("GraphQL (gRPC vers les 4 services)", status == 200 and data and not graph.get("errors"), (status, graph)):
    stats = data["platformStats"]
    check("au moins 30 étudiants", stats["totalStudents"] >= 30, stats)
    check("au moins 50 formations", stats["totalFormations"] >= 50, stats)
    print("        ", stats)

print()
print("Tous les tests ont réussi." if not failures else f"{len(failures)} échec(s) : {', '.join(failures)}")
sys.exit(1 if failures else 0)
