# 🧵 ReparTex — Réparer plutôt que jeter

> Application web de gestion des demandes de réparation de vêtements.
> Projet Fédérateur IRM 2A – Semestre 1

![Statut](https://img.shields.io/badge/statut-en%20développement-orange)
![Backend](https://img.shields.io/badge/backend-Spring%20Boot-6DB33F)
![Frontend](https://img.shields.io/badge/frontend-Angular-DD0031)
![BDD](https://img.shields.io/badge/BDD-PostgreSQL-336791)
![Docker](https://img.shields.io/badge/docker-compose-2496ED)

---

## 📖 Description

Beaucoup de vêtements finissent à la poubelle pour un simple bouton manquant, un ourlet décousu ou une fermeture éclair cassée.

**ReparTex** permet à un client de **déposer une demande de réparation** pour un vêtement, d'**obtenir une estimation automatique du prix et du délai**, puis de **suivre l'avancement** de sa réparation chez un atelier de couture.

### Fonctionnalités principales

- ✅ **Gestion des demandes de réparation** : créer, consulter, modifier, supprimer (CRUD)
- 🔄 **Suivi du statut** : `DÉPOSÉE → ACCEPTÉE → EN COURS → TERMINÉE`
- 🤖 **Estimation automatique** du prix, du délai et de la difficulté (service Python)
- 🏪 **Gestion des ateliers** et attribution des demandes
- 📊 **Tableau de bord** de l'activité *(bonus)*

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
├── backend/            # API REST Spring Boot
├── frontend/           # Interface Angular
├── ia-service/         # Service Python d'estimation (FastAPI)
├── database/
│   └── init.sql        # Création des tables et données de test
├── docs/
│   ├── fiche_cadrage_projet.md
│   └── matrice_moscow_backlog.md
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

> La structure sera complétée au fil des séances.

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

**3. Lancer l'application**

```bash
docker compose up --build
```

**4. Accéder aux services**

| Service | URL |
| :--- | :--- |
| Application (frontend) | http://localhost:4200 |
| API REST (backend) | http://localhost:8080/api |
| Documentation API (Swagger) | http://localhost:8080/swagger-ui.html |
| Service d'estimation | http://localhost:8000/docs |

**Arrêter l'application :**

```bash
docker compose down
```

---

## 🔌 API REST (aperçu)

| Méthode | Endpoint | Description |
| :---: | :--- | :--- |
| `GET` | `/api/demandes` | Lister toutes les demandes |
| `GET` | `/api/demandes/{id}` | Consulter une demande |
| `POST` | `/api/demandes` | Créer une demande |
| `PUT` | `/api/demandes/{id}` | Modifier une demande |
| `DELETE` | `/api/demandes/{id}` | Supprimer une demande |
| `PATCH` | `/api/demandes/{id}/statut` | Changer le statut |
| `GET` | `/api/ateliers` | Lister les ateliers |
| `POST` | `/estimer` *(service IA)* | Estimer le prix et le délai d'une réparation |

Exemple d'estimation :

```json
// Requête
{ "typeVetement": "JEAN", "typeDegat": "FERMETURE_ECLAIR", "description": "jean épais, urgent" }

// Réponse
{ "prixEstime": 18.0, "delaiEstimeJours": 2, "scoreDifficulte": 3 }
```

---

## 🧪 Tests

```bash
# Tests du backend (Spring Boot)
cd backend
./mvnw test

# Tests du service d'estimation (Python)
cd ia-service
pytest
```

---

## 📸 Captures d'écran

> *Seront ajoutées à partir de la séance 5 (frontend).*

| Liste des demandes | Formulaire de demande |
| :---: | :---: |
| _à venir_ | _à venir_ |

---

## 🗓️ Avancement

| Séance | Livrable | Statut |
| :---: | :--- | :---: |
| S1 | Cadrage, backlog MoSCoW, dépôt GitHub | ✅ |
| S2 | Modélisation BDD + Docker PostgreSQL | ⏳ |
| S3 | Service Python d'estimation + tests | ⏳ |
| S4 | API REST CRUD (Spring Boot) | ⏳ |
| S5 | Interface Angular | ⏳ |
| S6 | Tests, branches, Pull Requests | ⏳ |
| S7 | Conteneurisation complète + soutenance | ⏳ |

📄 Détails : [Fiche de cadrage](docs/fiche_cadrage_projet.md) · [Backlog MoSCoW](docs/matrice_moscow_backlog.md)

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
