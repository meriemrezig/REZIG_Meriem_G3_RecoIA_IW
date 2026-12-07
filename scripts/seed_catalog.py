# -*- coding: utf-8 -*-
"""Catalogue de démonstration (établissements fictifs).

Format d'une ligne : titre | niveau | modalité | heures | mots-clés (;) | description
Niveau : D, I, A  -  Modalité : L (en ligne), P (présentiel), H (hybride)
"""

CATEGORIES = [
    # (nom, description, image)
    ("Data Science & IA", "Analyse de données, machine learning et intelligence artificielle", "data"),
    ("Développement Web", "Applications web front-end et back-end", "web"),
    ("Développement Mobile", "Applications Android, iOS et multiplateformes", "mobile"),
    ("Cybersécurité", "Protection des systèmes, réseaux et applications", "security"),
    ("Réseaux & Cloud", "Infrastructures, virtualisation, DevOps et cloud", "cloud"),
    ("Bases de données", "Modélisation, SQL, administration et NoSQL", "database"),
    ("Génie logiciel", "Conception, architecture, qualité et gestion de projet", "software"),
    ("Design & UX", "Interfaces, ergonomie et expérience utilisateur", "design"),
    ("Marketing digital", "Communication numérique, contenu et analyse d'audience", "marketing"),
]

PROVIDERS = [
    "Institut Atlas du Numérique", "Campus Tassili Tech", "École Hoggar Data",
    "Centre de formation Casbah Code", "Académie Zéralda Digital",
]

FORMATIONS = {
"Data Science & IA": """
Python pour la Data Science|D|L|30|Python;data science;NumPy;Pandas|Prise en main de Python pour manipuler, nettoyer et visualiser des données avec NumPy, Pandas et Matplotlib.
Statistiques appliquées à l'analyse de données|D|H|24|statistiques;probabilités;analyse de données;R|Statistiques descriptives et inférentielles pour l'analyse de données : lois de probabilité, tests d'hypothèses et régression avec R.
Machine Learning avec Scikit-learn|I|L|40|machine learning;Python;Scikit-learn;classification|Algorithmes supervisés et non supervisés : régression, classification, clustering, validation croisée et évaluation des modèles.
Deep Learning avec TensorFlow|A|H|45|deep learning;TensorFlow;Keras;réseaux de neurones;Python|Réseaux de neurones profonds, convolutifs et récurrents avec TensorFlow et Keras, de l'entraînement au déploiement.
Traitement du langage naturel|A|L|35|NLP;TF-IDF;transformers;Python;intelligence artificielle|Représentation de texte (TF-IDF, plongements), classification de documents, modèles transformers et analyse de sentiments.
Vision par ordinateur avec OpenCV|I|P|32|vision par ordinateur;OpenCV;Python;images;deep learning|Traitement d'images, détection d'objets et reconnaissance visuelle avec OpenCV et des réseaux convolutifs.
Visualisation de données avec Power BI|D|L|18|Power BI;visualisation;tableaux de bord;business intelligence|Importation et modélisation de données puis création de tableaux de bord interactifs avec Power BI.
Systèmes de recommandation|A|L|28|recommandation;filtrage collaboratif;TF-IDF;similarité cosinus;machine learning|Filtrage basé sur le contenu et filtrage collaboratif, similarité cosinus, TF-IDF et métriques d'évaluation.
Ingénierie des données avec Spark|A|H|36|Big Data;Spark;ETL;Python;pipelines|Construction de pipelines ETL distribués avec Apache Spark et stockage dans des lacs de données.
Introduction à l'intelligence artificielle|D|L|20|intelligence artificielle;algorithmes;recherche;logique|Histoire et principes de l'intelligence artificielle : agents, algorithmes de recherche, logique et premiers modèles.
Systèmes décisionnels et entrepôts de données|I|P|30|SIAD;entrepôt de données;OLAP;SQL;aide à la décision|Conception d'entrepôts de données, modèles en étoile, cubes OLAP et systèmes d'aide à la décision.
""",
"Développement Web": """
HTML, CSS et responsive design|D|L|22|HTML;CSS;responsive;web|Structurer et mettre en forme des pages web adaptées à tous les écrans avec HTML5, Flexbox et CSS Grid.
JavaScript moderne|D|L|28|JavaScript;ES6;DOM;web|Variables, fonctions, modules, promesses et manipulation du DOM avec JavaScript moderne.
Angular : applications professionnelles|I|H|40|Angular;TypeScript;RxJS;composants;front-end|Composants, routage, formulaires réactifs, signaux et RxJS pour développer des applications Angular robustes.
React et son écosystème|I|L|36|React;JavaScript;hooks;front-end|Interfaces réactives avec React, hooks, gestion d'état et consommation d'API.
API REST avec Spring Boot|I|P|42|Java;Spring Boot;REST;API;back-end|Développement d'API REST sécurisées en Java avec Spring Boot, Spring Data JPA et validation.
Microservices avec Spring Cloud|A|H|45|Java;Spring Cloud;microservices;API Gateway;Eureka;gRPC|Architecture microservices : découverte de services, passerelle API, configuration centralisée et communication gRPC.
GraphQL pour les applications modernes|I|L|16|GraphQL;API;JavaScript;schéma|Conception de schémas GraphQL, requêtes, mutations et intégration côté client.
Développement back-end avec Node.js|I|L|30|Node.js;Express;JavaScript;API;MongoDB|Serveurs et API avec Node.js et Express, authentification et persistance dans MongoDB.
PHP et Laravel|D|P|34|PHP;Laravel;MVC;web|Applications web dynamiques en PHP avec le framework Laravel et son architecture MVC.
Python avec Django|I|L|32|Python;Django;ORM;web;API|Développement d'applications web en Python avec Django, son ORM et Django REST Framework.
Performance et accessibilité web|A|L|14|performance;accessibilité;SEO;web|Mesurer et améliorer la vitesse, l'accessibilité et le référencement des sites web.
""",
"Développement Mobile": """
Développement Android avec Kotlin|I|H|38|Android;Kotlin;Jetpack Compose;mobile|Applications Android natives avec Kotlin et Jetpack Compose, navigation et stockage local.
React Native multiplateforme|I|L|34|React Native;JavaScript;mobile;iOS;Android|Créer des applications mobiles iOS et Android à partir d'une base de code unique avec React Native.
Flutter et Dart|D|L|30|Flutter;Dart;mobile;widgets|Interfaces mobiles fluides avec Flutter, gestion d'état et publication sur les magasins d'applications.
Développement iOS avec Swift|I|P|36|iOS;Swift;SwiftUI;mobile|Applications iOS avec Swift et SwiftUI, appels réseau et persistance des données.
IA embarquée sur mobile|A|H|24|mobile;intelligence artificielle;TensorFlow Lite;Android|Intégrer des modèles d'intelligence artificielle dans une application mobile avec TensorFlow Lite.
Ergonomie des applications mobiles|D|L|12|UX;mobile;prototypage;ergonomie|Principes d'ergonomie mobile, parcours utilisateur et prototypage d'écrans.
""",
"Cybersécurité": """
Fondamentaux de la cybersécurité|D|L|20|cybersécurité;menaces;cryptographie;sécurité|Panorama des menaces, principes de défense, bases de la cryptographie et bonnes pratiques.
Sécurité des réseaux|I|P|32|sécurité réseau;pare-feu;VPN;TCP/IP;cybersécurité|Pare-feu, VPN, détection d'intrusion et durcissement des infrastructures réseau.
Tests d'intrusion et hacking éthique|A|H|40|pentest;Kali Linux;vulnérabilités;cybersécurité|Méthodologie de test d'intrusion autorisé, analyse de vulnérabilités avec Kali Linux et rédaction de rapports.
Sécurité des applications web|I|L|26|OWASP;JWT;sécurité web;authentification;cybersécurité|Les risques OWASP, authentification, JWT, protection contre les injections et sécurisation des API.
Cryptographie appliquée|A|L|24|cryptographie;chiffrement;PKI;signature|Chiffrement symétrique et asymétrique, signatures numériques, certificats et infrastructures à clés publiques.
Analyse forensique numérique|A|P|30|forensique;investigation;incidents;Linux;cybersécurité|Collecte de preuves numériques et analyse d'incidents sur systèmes Windows et Linux.
Gouvernance de la sécurité ISO 27001|I|L|16|ISO 27001;gouvernance;risques;audit|Mettre en place un système de management de la sécurité de l'information et auditer les risques.
""",
"Réseaux & Cloud": """
Administration Linux|D|L|26|Linux;shell;administration;serveurs|Commandes, droits, services et scripts shell pour administrer un serveur Linux.
Réseaux informatiques TCP/IP|D|P|30|réseaux;TCP/IP;routage;commutation|Modèle TCP/IP, adressage, routage et commutation avec des travaux sur équipements.
Docker et conteneurisation|I|L|18|Docker;conteneurs;DevOps;déploiement|Créer des images, composer des services et déployer des applications avec Docker.
Orchestration avec Kubernetes|A|H|32|Kubernetes;conteneurs;cloud;DevOps;microservices|Déployer, mettre à l'échelle et superviser des microservices avec Kubernetes.
Cloud computing avec AWS|I|L|34|cloud;AWS;infrastructure;serveurs|Services essentiels du cloud : calcul, stockage, réseau, sécurité et maîtrise des coûts.
CI/CD et culture DevOps|I|H|22|DevOps;CI/CD;Git;automatisation;Docker|Intégration et déploiement continus avec Git, pipelines automatisés et supervision.
Infrastructure as Code avec Terraform|A|L|20|Terraform;cloud;automatisation;DevOps|Décrire et versionner une infrastructure cloud avec Terraform.
""",
"Bases de données": """
SQL pour débutants|D|L|16|SQL;requêtes;base de données;PostgreSQL|Interroger et modifier une base relationnelle : sélections, jointures, agrégats et contraintes.
Modélisation Merise et UML|D|P|20|modélisation;UML;Merise;base de données|Concevoir un schéma de base de données à partir des besoins avec les modèles conceptuels et logiques.
PostgreSQL avancé|A|H|30|PostgreSQL;SQL;index;performance;transactions|Index, plans d'exécution, transactions, partitionnement et optimisation sous PostgreSQL.
Bases NoSQL avec MongoDB|I|L|18|NoSQL;MongoDB;documents;base de données|Modélisation orientée documents, agrégations et réplication avec MongoDB.
Administration Oracle|I|P|36|Oracle;administration;sauvegarde;SQL|Installation, sécurité, sauvegarde et restauration d'une base de données Oracle.
""",
"Génie logiciel": """
Programmation orientée objet en Java|D|P|36|Java;objet;programmation;POO|Classes, héritage, interfaces, collections et exceptions en Java.
Design patterns en Java|I|L|24|Java;design patterns;architecture;conception|Les patrons de conception classiques appliqués à des projets Java concrets.
Architecture logicielle|A|H|30|architecture;microservices;hexagonale;conception|Styles d'architecture, découpage en domaines, microservices et décisions techniques documentées.
Tests logiciels et qualité|I|L|22|tests;JUnit;qualité;TDD;Java|Tests unitaires et d'intégration avec JUnit et Mockito, développement piloté par les tests.
Git et travail collaboratif|D|L|10|Git;GitHub;versionnement;collaboration|Branches, fusions, revues de code et collaboration sur GitHub.
Gestion de projet agile Scrum|D|H|14|agile;Scrum;gestion de projet;équipe|Rôles, cérémonies et artefacts Scrum pour piloter un projet en équipe.
Algorithmique et structures de données|I|P|34|algorithmique;structures de données;C;complexité|Listes, arbres, graphes, tris et analyse de complexité avec le langage C.
""",
"Design & UX": """
Initiation au design UI/UX|D|L|18|UI;UX;Figma;design|Recherche utilisateur, maquettes et prototypes interactifs avec Figma.
Design system et accessibilité|I|L|16|design system;accessibilité;Figma;composants|Construire une bibliothèque de composants cohérente et accessible.
Recherche utilisateur et tests d'usage|I|H|20|UX;recherche utilisateur;entretiens;tests utilisateurs|Entretiens, personas, tests d'usage et priorisation des améliorations.
Identité visuelle et typographie|D|P|24|graphisme;typographie;identité visuelle;Illustrator|Couleur, typographie et création d'une identité visuelle cohérente.
Motion design pour interfaces|A|L|18|motion design;animation;After Effects;UI|Animer des interfaces et produire de courtes vidéos explicatives.
""",
"Marketing digital": """
Fondamentaux du marketing digital|D|L|16|marketing digital;stratégie;réseaux sociaux|Construire une stratégie numérique : cibles, canaux, contenus et indicateurs.
Community management|D|H|18|community management;réseaux sociaux;contenu;communication|Animer des communautés, planifier un calendrier éditorial et analyser l'engagement.
SEO et référencement naturel|I|L|14|SEO;référencement;mots-clés;contenu|Audit technique, recherche de mots-clés et optimisation de contenu.
Analyse d'audience avec Google Analytics|I|L|12|analytics;audience;données;marketing|Suivre les conversions, segmenter les visiteurs et construire des rapports d'audience.
Création de contenu vidéo|D|P|20|vidéo;montage;contenu;réseaux sociaux|Scénariser, filmer et monter des vidéos courtes pour les réseaux sociaux.
""",
}
