# 🧵 ReparTex — Réparer plutôt que jeter

> Application web de gestion des demandes de réparation de vêtements.
> Projet Fédérateur IRM 2A – Semestre 1

![Statut](https://img.shields.io/badge/statut-terminé-2f6f5e)
![Backend](https://img.shields.io/badge/backend-Spring%20Boot-6DB33F)
![Frontend](https://img.shields.io/badge/frontend-Angular-DD0031)
![BDD](https://img.shields.io/badge/BDD-PostgreSQL-336791)
![Docker](https://img.shields.io/badge/docker-compose-2496ED)
[![CI](https://github.com/Aya-Fathalli/ReparTex/actions/workflows/ci.yml/badge.svg)](https://github.com/Aya-Fathalli/ReparTex/actions/workflows/ci.yml)

---

## 📖 Description

Beaucoup de vêtements finissent à la poubelle pour un simple bouton manquant, un ourlet décousu ou une fermeture éclair cassée.

**ReparTex** permet à un client de **déposer une demande de réparation** pour un vêtement, d'**obtenir une estimation automatique du prix et du délai**, puis de **suivre l'avancement** de sa réparation chez un atelier de couture.

### Fonctionnalités principales

- 🔐 **Connexion sécurisée** (JWT) et **inscription** des clients
- 👥 **3 profils** avec des droits différents : client, atelier, administrateur
- ✅ **Gestion des demandes de réparation** : créer, consulter, modifier, supprimer (CRUD)
- 🔄 **Suivi du statut** : `DÉPOSÉE → ACCEPTÉE → EN COURS → TERMINÉE` (ou `ANNULÉE`)
- 🤖 **Estimation automatique** du prix, du délai et de la difficulté (service Python), **en direct** pendant la saisie
- 🛠️ **Gestion des comptes** par l'administrateur

### Profils et droits

| Action | Client | Atelier | Admin |
| :--- | :---: | :---: | :---: |
| S'inscrire / se connecter | ✅ | ✅ (compte créé par l'admin) | ✅ |
| Voir les demandes | Les siennes | Toutes | Toutes |
| Créer une demande | ✅ | — | ✅ (pour un client au comptoir) |
| Modifier / supprimer une demande | Tant qu'elle est *déposée* | — | ✅ |
| Accepter → commencer → terminer | — | ✅ | ✅ |
| Annuler une demande | Avant qu'elle soit *en cours* | ✅ | ✅ |
| Gérer les utilisateurs | — | — | ✅ |

> ReparTex fonctionne avec **un seul atelier** : toutes les demandes lui sont destinées.

---

## 🏗️ Architecture

Application en **architecture 3 tiers**, avec un micro-service d'estimation :

```
┌─────────────────┐    REST/JSON    ┌─────────────────┐     JDBC      ┌──────────────┐
│    Frontend     │ ──────────────▶ │     Backend     │ ────────────▶ │  PostgreSQL  │
│    Angular      │                 │   Spring Boot   │               │              │
│    :4200        │                 │     :8080       │               │    :5432     │
└─────────────────┘                 └────────┬────────┘               └──────────────┘
                                             │ REST
                                             ▼
                                    ┌─────────────────┐
                                    │ Service IA      │
                                    │ FastAPI (Python)│
                                    │     :8000       │
                                    └─────────────────┘
```

| Couche | Technologie |
| :--- | :--- |
| Frontend | Angular |
| Backend | Spring Boot (Java 17) |
| Base de données | PostgreSQL |
| Service d'estimation | FastAPI (Python 3.11) |
| Conteneurisation | Docker + docker-compose |

---

## 📁 Structure du projet

```
ReparTex/
├── .github/
│   ├── workflows/ci.yml           # Tests automatiques à chaque push / PR
│   └── pull_request_template.md   # Modèle de Pull Request
├── backend/                       # API REST Spring Boot (+ Dockerfile)
├── frontend/                      # Interface Angular (+ Dockerfile, nginx.conf)
├── ia-service/                    # Service Python d'estimation (+ Dockerfile)
├── database/
│   └── init.sql                   # Création des tables et données de test
├── docs/
│   ├── fiche_cadrage_projet.md
│   ├── matrice_moscow_backlog.md
│   ├── modele_donnees.md
│   ├── strategie_git.md
│   └── captures/
├── docker-compose.yml             # Lance les 4 services
├── .env.example
├── .gitignore
└── README.md
```

---

## 🚀 Installation et lancement

### Prérequis

- [Git](https://git-scm.com/downloads)
- [Docker Desktop](https://www.docker.com/products/docker-desktop) (lancé)

### Étapes

**1. Cloner le dépôt**

```bash
git clone https://github.com/Aya-Fathalli/ReparTex.git
cd ReparTex
```

**2. Créer le fichier d'environnement**

```bash
# Windows
copy .env.example .env

# Linux / macOS
cp .env.example .env
```

Puis renseigner les valeurs dans `.env` (mot de passe de la base, etc.).

> ⚠️ Le fichier `.env` ne doit **jamais** être commité : il est ignoré par `.gitignore`.

**3. Lancer l'application** (les 4 services : base, service IA, backend, frontend)

```bash
docker compose up --build
```

Le premier lancement prend quelques minutes (téléchargement et compilation). L'application est prête quand `repartex-backend` affiche `Started RepartexApplication`.

**4. Accéder aux services**

| Service | URL |
| :--- | :--- |
| Application (frontend) | http://localhost:4200 |
| API REST (backend) | http://localhost:8080/api |
| Documentation API (Swagger) | http://localhost:8080/swagger-ui.html |
| Service d'estimation | http://localhost:8000/docs |

**5. Se connecter avec un compte de démonstration**

| Profil | Email | Mot de passe |
| :--- | :--- | :--- |
| Client | `sarra@example.com` | `client1234` |
| Atelier | `atelier@repartex.tn` | `atelier1234` |
| Admin | `admin@repartex.tn` | `admin1234` |

> Comptes fictifs créés par `database/init.sql` (mots de passe stockés hachés avec BCrypt). Les boutons « Comptes de démonstration » de la page de connexion remplissent ces identifiants.

**Arrêter l'application :**

```bash
docker compose down        # garde les données
docker compose down -v     # efface aussi la base (elle sera recréée par init.sql)
```

---

## 🔌 API REST (aperçu)

Toutes les routes sauf la connexion et l'inscription demandent l'en-tête `Authorization: Bearer <jeton>`. Dans Swagger, cliquez sur **Authorize** et collez le jeton renvoyé par `/api/auth/login`.

| Méthode | Endpoint | Description | Profils |
| :---: | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Se connecter (renvoie un jeton JWT) | Public |
| `POST` | `/api/auth/inscription` | Créer un compte client | Public |
| `GET` | `/api/auth/moi` | Utilisateur connecté | Tous |
| `GET` | `/api/demandes` | Lister les demandes visibles | Tous |
| `GET` | `/api/demandes/{id}` | Consulter une demande | Tous |
| `POST` | `/api/demandes` | Créer une demande | Client, admin |
| `PUT` | `/api/demandes/{id}` | Modifier une demande | Client, admin |
| `DELETE` | `/api/demandes/{id}` | Supprimer une demande | Client, admin |
| `PATCH` | `/api/demandes/{id}/statut` | Changer le statut | Tous (client : annuler seulement) |
| `POST` | `/api/estimation` | Estimation en direct, sans enregistrer | Tous |
| `GET` `POST` `DELETE` | `/api/utilisateurs` | Gérer les comptes | Admin |
| `POST` | `/estimer` *(service IA, port 8000)* | Estimer le prix et le délai d'une réparation | Interne |

Exemple d'estimation :

```json
// Requête
{ "typeVetement": "JEAN", "typeDegat": "FERMETURE_ECLAIR", "description": "jean épais, urgent" }

// Réponse
{ "prixEstime": 18.0, "delaiEstimeJours": 2, "scoreDifficulte": 3 }
```

---

## 🧪 Tests

| Composant | Outil | Tests |
| :--- | :--- | :---: |
| Backend — demandes et droits par profil | JUnit 5 + Mockito | 15 |
| Backend — connexion, inscription, comptes | JUnit 5 + Mockito | 9 |
| Backend — jetons JWT | JUnit 5 | 2 |
| Backend — cycle de vie des statuts | JUnit 5 (paramétrés) | 12 |
| Backend — contrôleurs REST et sécurité (401/403) | Spring MockMvc + Spring Security Test | 16 |
| Service d'estimation | pytest + TestClient | 14 |
| **Total** | | **68** |

```bash
# Backend (Spring Boot)
cd backend
./mvnw test          # Windows : mvnw.cmd test

# Service d'estimation (Python)
cd ia-service
pytest -v
```

Les tests sont aussi lancés **automatiquement par GitHub Actions** à chaque push et à chaque Pull Request (onglet *Actions*).

---

## 📸 Captures d'écran

| Liste des demandes | Formulaire de demande |
| :---: | :---: |
| ![Liste des demandes](docs/captures/capture_liste.png) | ![Formulaire](docs/captures/capture_formulaire.png) |

---

## 🗓️ Avancement

| Séance | Livrable | Statut |
| :---: | :--- | :---: |
| S1 | Cadrage, backlog MoSCoW, dépôt GitHub | ✅ |
| S2 | Modélisation BDD + Docker PostgreSQL | ✅ |
| S3 | Service Python d'estimation + tests | ✅ |
| S4 | API REST CRUD (Spring Boot) | ✅ |
| S5 | Interface Angular | ✅ |
| S6 | Tests, branches, Pull Requests | ✅ |
| S7 | Conteneurisation complète + soutenance | ✅ |

📄 Détails : [Fiche de cadrage](docs/fiche_cadrage_projet.md) · [Backlog MoSCoW](docs/matrice_moscow_backlog.md) · [Modèle de données](docs/modele_donnees.md) · [Stratégie Git](docs/strategie_git.md)

---

## 🌿 Conventions Git

- `main` : branche stable, modifiée **uniquement via Pull Request**
- `feature/<nom>` : nouvelle fonctionnalité (ex. `feature/crud-demandes`)
- `docs/<nom>` : documentation
- `fix/<nom>` : correction de bug

Messages de commit : `type: description` (ex. `feat: ajout endpoint POST /api/demandes`)

---

## 👩‍💻 Auteure

**Aya Fathalli** — IRM 2A
GitHub : [@Aya-Fathalli](https://github.com/Aya-Fathalli)
