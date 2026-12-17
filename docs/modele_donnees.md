# 🗄️ Modèle de données — ReparTex

> Projet Fédérateur IRM 2A – Semestre 1

---

## 1. Schéma relationnel

```mermaid
erDiagram
    UTILISATEUR ||--o{ DEMANDE_REPARATION : "dépose"

    UTILISATEUR {
        BIGSERIAL id PK
        VARCHAR nom
        VARCHAR email UK
        VARCHAR mot_de_passe "haché BCrypt"
        VARCHAR role "CLIENT, ATELIER, ADMIN"
        TIMESTAMP date_creation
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
        BIGINT client_id FK
    }
```

**Relation :** un client dépose **0 à N** demandes. Une demande appartient à **0 ou 1** client : elle n'a pas de client quand l'admin la saisit pour une personne sans compte, au comptoir.

ReparTex fonctionne avec **un seul atelier**. Les comptes de profil `ATELIER` sont les employés de cet atelier : ils voient et traitent toutes les demandes.

---

## 2. Table `utilisateur`

| Colonne | Type | Contraintes | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGSERIAL | PK | Identifiant auto-incrémenté |
| `nom` | VARCHAR(100) | NOT NULL | Nom affiché |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE | Identifiant de connexion |
| `mot_de_passe` | VARCHAR(100) | NOT NULL | **Haché avec BCrypt**, jamais stocké en clair |
| `role` | VARCHAR(20) | NOT NULL, défaut `CLIENT`, CHECK | `CLIENT`, `ATELIER`, `ADMIN` |
| `date_creation` | TIMESTAMP | NOT NULL, défaut maintenant | Date d'inscription |

## 3. Table `demande_reparation` (entité principale)

| Colonne | Type | Contraintes | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGSERIAL | PK | Identifiant auto-incrémenté |
| `nom_client` | VARCHAR(100) | NOT NULL | Nom du client (copié depuis son compte) |
| `email_client` | VARCHAR(150) | NOT NULL | Email du client |
| `type_vetement` | VARCHAR(30) | NOT NULL, CHECK | `TSHIRT`, `PANTALON`, `JEAN`, `ROBE`, `VESTE`, `MANTEAU`, `AUTRE` |
| `type_degat` | VARCHAR(30) | NOT NULL, CHECK | `BOUTON`, `OURLET`, `COUTURE`, `FERMETURE_ECLAIR`, `TROU`, `AJUSTEMENT` |
| `description` | TEXT | — | Détail libre du problème |
| `statut` | VARCHAR(20) | NOT NULL, défaut `DEPOSEE`, CHECK | `DEPOSEE`, `ACCEPTEE`, `EN_COURS`, `TERMINEE`, `ANNULEE` |
| `prix_estime` | NUMERIC(8,2) | ≥ 0 | Prix calculé par le service IA (DT) |
| `delai_estime_jours` | INTEGER | ≥ 0 | Délai calculé par le service IA |
| `score_difficulte` | INTEGER | entre 1 et 5 | Difficulté calculée par le service IA |
| `date_depot` | TIMESTAMP | NOT NULL, défaut maintenant | Date de création |
| `client_id` | BIGINT | FK → `utilisateur(id)`, ON DELETE CASCADE | Client propriétaire (optionnel) |

---

## 4. Choix de conception

- **Mots de passe hachés (BCrypt)** : même en cas de fuite de la base, les mots de passe ne sont pas lisibles.
- **Rôle stocké dans l'utilisateur** et recopié dans le **jeton JWT** : le backend connaît les droits sans relire la base à chaque requête.
- **`nom_client` / `email_client` conservés dans la demande** : on garde une trace même pour un client sans compte (saisie au comptoir par l'admin).
- **`ON DELETE CASCADE`** sur `client_id` : supprimer un compte client supprime aussi ses demandes.
- **Statuts et types en `VARCHAR` + `CHECK`** : correspondance simple avec `@Enumerated(EnumType.STRING)` dans Spring Boot.
- **Index** sur `statut` et `client_id`, les deux colonnes les plus utilisées pour filtrer.

---

## 5. Cycle de vie d'une demande

```mermaid
stateDiagram-v2
    [*] --> DEPOSEE : le client dépose
    DEPOSEE --> ACCEPTEE : l'atelier accepte
    DEPOSEE --> ANNULEE : client / atelier
    ACCEPTEE --> EN_COURS : l'atelier commence
    ACCEPTEE --> ANNULEE : client / atelier
    EN_COURS --> TERMINEE : l'atelier termine
    TERMINEE --> [*]
    ANNULEE --> [*]
```

---

## 6. Données de démonstration

Le script `database/init.sql` crée **6 comptes** (1 admin, 1 atelier, 4 clients) et **6 demandes**, avec tous les statuts représentés.

| Profil | Email | Mot de passe |
| :--- | :--- | :--- |
| Admin | `admin@repartex.tn` | `admin1234` |
| Atelier | `atelier@repartex.tn` | `atelier1234` |
| Client | `sarra@example.com` (et youssef, meriem, nour) | `client1234` |
