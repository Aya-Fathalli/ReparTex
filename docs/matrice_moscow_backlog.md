# 🗂️ Backlog MoSCoW — ReparTex

> Projet Fédérateur IRM 2A – Semestre 1 · Séance 1

**Légende des priorités**
- **M — Must have** : indispensable, le projet n'a pas de sens sans.
- **S — Should have** : important, à faire si possible.
- **C — Could have** : bonus, si on a le temps.
- **W — Won't have (this time)** : volontairement exclu de cette version.

**Estimation** : en points de complexité (1 = très simple, 5 = complexe).

---

## 🔴 MUST HAVE

| ID | User story | Critères d'acceptation | Estim. | Séance | Responsable |
| :---: | :--- | :--- | :---: | :---: | :--- |
| M1 | En tant que **client**, je veux **créer une demande de réparation** pour faire réparer mon vêtement. | Formulaire avec vêtement, dégât et description ; enregistrement en BDD ; statut initial `DEPOSEE` | 3 | S4–S5 | |
| M2 | En tant que **client**, je veux **voir la liste des demandes** pour suivre mes réparations. | Tableau avec vêtement, dégât, statut, prix estimé et date | 2 | S4–S5 | |
| M3 | En tant que **client**, je veux **modifier une demande** pour corriger une erreur. | Formulaire prérempli ; mise à jour en BDD | 2 | S4–S5 | |
| M4 | En tant que **client**, je veux **supprimer une demande** si je change d'avis. | Bouton supprimer avec confirmation ; suppression en BDD | 1 | S4–S5 | |
| M5 | En tant qu'**atelier**, je veux **changer le statut** d'une demande pour informer le client. | Statuts : `DEPOSEE → ACCEPTEE → EN_COURS → TERMINEE` (+ `ANNULEE`) | 2 | S4–S5 | |
| M6 | En tant qu'**équipe**, nous voulons une **base PostgreSQL dans Docker** pour stocker les données. | `docker-compose.yml` fonctionnel ; tables créées par `init.sql` | 2 | S2 | |
| M7 | En tant qu'**équipe**, nous voulons **lancer toute l'application avec une seule commande**. | `docker compose up --build` lance le front, le back, la BDD et le service IA | 3 | S7 | |

---

## 🟠 SHOULD HAVE

| ID | User story | Critères d'acceptation | Estim. | Séance | Responsable |
| :---: | :--- | :--- | :---: | :---: | :--- |
| S1 | En tant que **client**, je veux **obtenir un prix et un délai estimés** pour savoir à quoi m'attendre. | Le service Python renvoie le prix, le délai et la difficulté ; les valeurs s'affichent dans la demande | 3 | S3 | |
| S2 | En tant qu'**admin**, je veux **gérer les comptes** (atelier, admin, client). | Liste, création avec profil, suppression ; réservé à l'admin | 2 | S4–S5 | Aya |
| S3 | En tant que **client**, je veux **créer un compte et me connecter** pour retrouver mes demandes. | Inscription, connexion JWT, 3 profils (client, atelier, admin), chaque profil ne voit que ce qui le concerne | 3 | S4–S5 | Aya |
| S4 | En tant que **client**, je veux **filtrer les demandes par statut**. | Liste déroulante de filtre sur la page liste | 1 | S5 | |
| S5 | En tant qu'**équipe**, nous voulons des **tests unitaires** sur le service métier et le service Python. | Au moins 5 tests JUnit et 5 tests pytest qui passent | 3 | S3, S6 | |

---

## 🟢 COULD HAVE

| ID | User story | Critères d'acceptation | Estim. | Séance | Responsable |
| :---: | :--- | :--- | :---: | :---: | :--- |
| C1 | En tant qu'**utilisateur**, je veux un **tableau de bord** pour voir l'activité. | Nombre de demandes par statut, total de vêtements réparés, graphique simple | 3 | S5–S6 | |
| C2 | En tant que **client**, je veux **rechercher une demande** par nom ou par vêtement. | Barre de recherche sur la liste | 1 | S5 | |
| C3 | En tant que **client**, je veux **joindre une photo** du dégât. | Upload d'image, affichée dans le détail de la demande | 4 | S6 | |
| C4 | En tant qu'**utilisateur**, je veux une **interface responsive** (mobile). | Affichage correct sur un petit écran | 2 | S6 | |

---

## ⚪ WON'T HAVE (cette version)

| ID | Fonctionnalité | Raison de l'exclusion |
| :---: | :--- | :--- |
| W1 | Paiement en ligne | Trop complexe, nécessite une API externe payante |
| W2 | Messagerie client ↔ atelier | Hors périmètre de 7 séances |
| W3 | Plusieurs ateliers avec attribution des demandes | Un seul atelier dans cette version (simplifie le parcours) |
| W4 | Application mobile native | Le web responsive suffit |
| W5 | Géolocalisation des ateliers sur une carte | Bonus non prioritaire |

---

## 📊 Récapitulatif

| Priorité | Nombre | Points estimés |
| :--- | :---: | :---: |
| Must | 7 | 15 |
| Should | 5 | 11 |
| Could | 4 | 10 |
| Won't | 5 | — |

> **Objectif réaliste :** 100 % des Must et au moins 3 Should d'ici la soutenance (S7).
