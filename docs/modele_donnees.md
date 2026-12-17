# 🗄️ Modèle de données — ReparTex

> Projet Fédérateur IRM 2A – Semestre 1 · Séance 2

---

## 1. Schéma relationnel

```mermaid
erDiagram
    ATELIER ||--o{ DEMANDE_REPARATION : "prend en charge"

    ATELIER {
        BIGSERIAL id PK
        VARCHAR nom
        VARCHAR ville
        VARCHAR telephone
        VARCHAR email UK
    }

    DEMANDE_REPARATION {
        BIGSERIAL id PK
        VARCHAR nom_client
        VARCHAR email_client
        VARCHAR type_vetement
        VARCHAR type_degat
        TEXT description
        VARCHAR statut
        NUMERIC prix_estime
        INTEGER delai_estime_jours
        INTEGER score_difficulte
        TIMESTAMP date_depot
        BIGINT atelier_id FK
    }
```

**Relation :** un atelier peut prendre en charge **0 à N** demandes. Une demande est liée à **0 ou 1** atelier : elle peut ne pas encore être attribuée.

---

## 2. Table `demande_reparation` (entité principale)

| Colonne | Type | Contraintes | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGSERIAL | PK | Identifiant auto-incrémenté |
| `nom_client` | VARCHAR(100) | NOT NULL | Nom du client |
| `email_client` | VARCHAR(150) | NOT NULL | Email du client |
| `type_vetement` | VARCHAR(30) | NOT NULL, CHECK | `TSHIRT`, `PANTALON`, `JEAN`, `ROBE`, `VESTE`, `MANTEAU`, `AUTRE` |
| `type_degat` | VARCHAR(30) | NOT NULL, CHECK | `BOUTON`, `OURLET`, `COUTURE`, `FERMETURE_ECLAIR`, `TROU`, `AJUSTEMENT` |
| `description` | TEXT | — | Détail libre du problème |
| `statut` | VARCHAR(20) | NOT NULL, défaut `DEPOSEE`, CHECK | `DEPOSEE`, `ACCEPTEE`, `EN_COURS`, `TERMINEE`, `ANNULEE` |
| `prix_estime` | NUMERIC(8,2) | ≥ 0 | Prix calculé par le service IA (DT) |
| `delai_estime_jours` | INTEGER | ≥ 0 | Délai calculé par le service IA |
| `score_difficulte` | INTEGER | entre 1 et 5 | Difficulté calculée par le service IA |
| `date_depot` | TIMESTAMP | NOT NULL, défaut maintenant | Date de création |
| `atelier_id` | BIGINT | FK → `atelier(id)`, ON DELETE SET NULL | Atelier attribué (optionnel) |

## 3. Table `atelier`

| Colonne | Type | Contraintes | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGSERIAL | PK | Identifiant auto-incrémenté |
| `nom` | VARCHAR(100) | NOT NULL | Nom de l'atelier |
| `ville` | VARCHAR(100) | NOT NULL | Ville |
| `telephone` | VARCHAR(20) | — | Téléphone |
| `email` | VARCHAR(150) | UNIQUE | Email de contact |

---

## 4. Choix de conception

- **Statuts et types en `VARCHAR` + `CHECK`** plutôt qu'un type `ENUM` PostgreSQL : c'est plus simple à faire correspondre avec `@Enumerated(EnumType.STRING)` dans Spring Boot, et plus facile à faire évoluer.
- **`ON DELETE SET NULL`** sur `atelier_id` : si un atelier est supprimé, ses demandes sont conservées et redeviennent « non attribuées ».
- **Champs d'estimation nullables** : ils sont remplis par le service Python (séance 3) et peuvent donc être vides à la création.
- **Index** sur `statut` et `atelier_id`, les deux colonnes les plus utilisées pour filtrer.

---

## 5. Cycle de vie d'une demande

```mermaid
stateDiagram-v2
    [*] --> DEPOSEE
    DEPOSEE --> ACCEPTEE
    DEPOSEE --> ANNULEE
    ACCEPTEE --> EN_COURS
    ACCEPTEE --> ANNULEE
    EN_COURS --> TERMINEE
    TERMINEE --> [*]
    ANNULEE --> [*]
```

---

## 6. Données de test

Le script `database/init.sql` insère **3 ateliers** et **6 demandes**, avec tous les statuts représentés. Cela permet de tester l'API et l'interface dès les premières séances.
