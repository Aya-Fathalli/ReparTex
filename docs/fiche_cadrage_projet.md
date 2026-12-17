# 📋 Fiche de Cadrage — ReparTex

> Projet Fédérateur IRM 2A – Semestre 1 · Séance 1

---

## 1. Identité du projet

| Élément | Contenu |
| :--- | :--- |
| **Nom du projet** | ReparTex |
| **Slogan** | Réparer plutôt que jeter 🧵 |
| **Dépôt GitHub** | `https://github.com/<organisation>/repartex` |
| **Date de démarrage** | Séance 1 |
| **Date de soutenance** | Séance 7 |

---

## 2. Équipe et rôles

| Membre | Rôle principal | Responsabilités |
| :--- | :--- | :--- |
| _Prénom Nom_ | **Chef de projet** | Planning, backlog, coordination, préparation des audits flash |
| _Prénom Nom_ | **Dev Backend** | API REST Spring Boot, entités JPA, connexion PostgreSQL |
| _Prénom Nom_ | **Dev Frontend** | Interface Angular, composants, appels à l'API |
| _Prénom Nom_ | **DevOps / Qualité** | Git (branches, PR), Docker, tests, service Python |

> Chaque membre code et fait au moins 2 commits par séance, quel que soit son rôle.

---

## 3. Le problème

Beaucoup de vêtements sont jetés pour un défaut mineur : un bouton manquant, un ourlet décousu, une fermeture éclair cassée. Les particuliers ne savent pas toujours **à qui s'adresser**, **combien ça coûte** ni **combien de temps ça prend**. De leur côté, les petits ateliers de couture gèrent souvent leurs demandes **sur papier ou par téléphone**, sans suivi clair.

---

## 4. La solution (en une phrase)

> **ReparTex est une application web où un client dépose une demande de réparation pour un vêtement, obtient une estimation de prix et de délai, puis suit l'avancement de sa réparation chez un atelier.**

---

## 5. Utilisateurs cibles

| Profil | Besoin principal |
| :--- | :--- |
| **Client** (étudiant, particulier) | Déposer une demande, connaître le prix estimé, suivre l'avancement |
| **Atelier de couture** | Voir les demandes reçues, les accepter, mettre à jour leur statut |

---

## 6. Fonctionnalités principales (3 à 5)

1. **Gérer les demandes de réparation** : CRUD complet (créer, consulter, modifier, supprimer).
2. **Suivre le statut** d'une demande : `DEPOSEE → ACCEPTEE → EN_COURS → TERMINEE`.
3. **Estimer automatiquement** le prix, le délai et la difficulté (service Python).
4. **Attribuer une demande à un atelier** et lister les ateliers.
5. **Tableau de bord** : nombre de demandes par statut, vêtements « sauvés ».

---

## 7. Modèle de données (première version)

### Entité principale : `DemandeReparation`

| Champ | Type | Description |
| :--- | :--- | :--- |
| `id` | Long | Identifiant unique |
| `nomClient` | String | Nom du client |
| `emailClient` | String | Email de contact |
| `typeVetement` | Enum | `TSHIRT`, `PANTALON`, `JEAN`, `ROBE`, `VESTE`, `MANTEAU`, `AUTRE` |
| `typeDegat` | Enum | `BOUTON`, `OURLET`, `COUTURE`, `FERMETURE_ECLAIR`, `TROU`, `AJUSTEMENT` |
| `description` | String | Détail libre du problème |
| `statut` | Enum | `DEPOSEE`, `ACCEPTEE`, `EN_COURS`, `TERMINEE`, `ANNULEE` |
| `prixEstime` | Double | Calculé par le service Python (en DT) |
| `delaiEstimeJours` | Integer | Calculé par le service Python |
| `dateDepot` | Date | Date de création |
| `atelier` | Atelier (FK) | Atelier qui prend en charge la demande (optionnel) |

### Entité secondaire : `Atelier`

| Champ | Type | Description |
| :--- | :--- | :--- |
| `id` | Long | Identifiant unique |
| `nom` | String | Nom de l'atelier |
| `ville` | String | Localisation |
| `telephone` | String | Contact |

**Relation :** un `Atelier` peut avoir plusieurs `DemandeReparation` (relation 1-N).

---

## 8. Service IA / algorithmique (Séance 3)

**Estimateur de réparation** (FastAPI, Python)

- **Entrée :** `typeVetement`, `typeDegat`, `description`
- **Sortie :** `prixEstime`, `delaiEstimeJours`, `scoreDifficulte` (de 1 à 5)
- **Logique :** un prix de base selon le dégât, multiplié par un coefficient selon le vêtement. Des mots-clés dans la description (« doublure », « cuir », « urgent »…) ajustent le score.

Exemple :
```
Entrée  : JEAN + FERMETURE_ECLAIR + "jean épais, urgent"
Sortie  : prix = 18 DT · délai = 2 jours · difficulté = 3/5
```

> Ce service vise le **bonus de +2 points** (service IA/algorithmique pertinent et fonctionnel).

---

## 9. Architecture technique

| Couche | Technologie |
| :--- | :--- |
| Frontend | Angular |
| Backend | Spring Boot (Java 17) |
| Base de données | PostgreSQL |
| Service IA | FastAPI (Python) |
| Versioning | Git + GitHub |
| Conteneurisation | Docker + docker-compose |

```
Navigateur ──HTTP──▶ Angular ──REST/JSON──▶ Spring Boot ──JDBC──▶ PostgreSQL
                                                │
                                                └──REST──▶ Service Python (estimation)
```

---

## 10. Périmètre

### ✅ Dans le périmètre
- CRUD des demandes de réparation
- Suivi du statut
- Estimation automatique (service Python)
- Gestion simple des ateliers
- Lancement complet avec `docker compose up`

### ❌ Hors périmètre
- Paiement en ligne
- Messagerie entre client et atelier
- Authentification avancée (OAuth, rôles multiples)
- Application mobile
- Upload de photos (possible en bonus si on a le temps)

---

## 11. Planning prévisionnel

| Séance | Objectif ReparTex |
| :---: | :--- |
| **S1** | Fiche de cadrage, backlog MoSCoW, dépôt GitHub + `.gitignore` + README |
| **S2** | Schéma des tables `demande_reparation` et `atelier`, `docker-compose.yml` avec PostgreSQL, `init.sql` avec des données de test |
| **S3** | Service Python d'estimation + tests unitaires |
| **S4** | API REST CRUD `/api/demandes` et `/api/ateliers`, testable via Swagger |
| **S5** | Pages Angular : liste des demandes, formulaire d'ajout/modification |
| **S6** | Tests JUnit, branches par fonctionnalité, Pull Requests |
| **S7** | Docker multi-services (front + back + BDD + IA) et soutenance |

---

## 12. Risques identifiés

| Risque | Impact | Parade |
| :--- | :--- | :--- |
| Un membre peu à l'aise avec le code | Moyen | Binômes, tâches progressives, revue de code |
| Retard sur le frontend | Élevé | Une seule page fonctionnelle d'abord (liste + formulaire) |
| Problèmes d'installation Docker | Moyen | Suivre le guide d'installation avant S2, s'entraider |
| Périmètre qui grossit | Élevé | S'en tenir au backlog MoSCoW, les « Could » seulement à la fin |
