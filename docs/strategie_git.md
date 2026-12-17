# 🌿 Stratégie Git — ReparTex

> Projet Fédérateur IRM 2A – Semestre 1 · Séance 6

---

## 1. Modèle de branches

ReparTex suit un modèle **GitHub Flow** : une branche stable `main` et une branche courte par tâche.

```mermaid
gitGraph
    commit id: "Initial"
    branch docs/cadrage-s1
    commit id: "fiche + backlog"
    checkout main
    merge docs/cadrage-s1 id: "PR #1"
    branch feature/bdd-docker
    commit id: "init.sql + compose"
    checkout main
    merge feature/bdd-docker id: "PR #3"
    branch feature/service-ia
    commit id: "service estimation"
    checkout main
    merge feature/service-ia
    branch feature/api-rest
    commit id: "API Spring Boot"
    checkout main
    merge feature/api-rest
    branch feature/frontend
    commit id: "interface Angular"
    checkout main
    merge feature/frontend
```

| Branche | Rôle | Exemple |
| :--- | :--- | :--- |
| `main` | Version stable, toujours fonctionnelle. **Jamais de push direct.** | — |
| `feature/<nom>` | Nouvelle fonctionnalité | `feature/api-rest` |
| `fix/<nom>` | Correction de bug | `fix/cors-frontend` |
| `docs/<nom>` | Documentation | `docs/readme` |
| `test/<nom>` | Ajout de tests | `test/controller` |
| `chore/<nom>` | Configuration, Docker, nettoyage | `chore/docker-complet` |

---

## 2. Cycle de travail pour chaque tâche

```bash
# 1. Partir d'un main à jour
git checkout main
git pull

# 2. Créer la branche de la tâche
git checkout -b feature/ma-tache

# 3. Travailler, puis commiter souvent
git branch          # vérifier que * n'est PAS devant main
git add <fichiers>
git commit -m "feat: description courte"

# 4. Publier la branche
git push -u origin feature/ma-tache

# 5. Sur GitHub : ouvrir une Pull Request vers main,
#    remplir le modèle, attendre la CI ✅, relire, fusionner.

# 6. Revenir sur main et supprimer la branche
git checkout main
git pull
git branch -d feature/ma-tache
```

---

## 3. Convention des messages de commit

Format **Conventional Commits** : `type: description à l'impératif ou au présent`

| Type | Usage | Exemple |
| :--- | :--- | :--- |
| `feat` | Nouvelle fonctionnalité | `feat: ajout du filtre par statut` |
| `fix` | Correction de bug | `fix: le prix estimé ne s'affichait pas` |
| `docs` | Documentation | `docs: captures d'écran dans le README` |
| `test` | Tests | `test: tests du contrôleur REST` |
| `chore` | Configuration, outils | `chore: Dockerfile du backend` |
| `refactor` | Réorganisation sans changement de comportement | `refactor: extraction du client d'estimation` |

---

## 4. Pull Requests

- Chaque PR utilise le modèle `.github/pull_request_template.md` (rempli automatiquement par GitHub).
- La **CI GitHub Actions** (`.github/workflows/ci.yml`) lance automatiquement :
  - les tests JUnit du backend,
  - les tests pytest du service d'estimation,
  - la compilation de production du frontend Angular.
- Une PR n'est fusionnée que si la CI est ✅.
- Projet réalisé en solo : chaque PR est **relue par l'auteure** avec la check-list du modèle avant fusion.

---

## 5. Protection de `main` (recommandé)

Sur GitHub : **Settings → Branches → Add branch ruleset** (ou *Add rule*) pour `main` :

- ✅ *Require a pull request before merging*
- ✅ *Require status checks to pass* → cocher les 3 jobs de la CI
- ✅ *Block force pushes*

Ainsi, il devient impossible de pousser directement sur `main` par erreur.

---

## 6. Tests automatisés

| Composant | Outil | Nombre de tests | Commande |
| :--- | :--- | :---: | :--- |
| Backend — demandes et droits par profil | JUnit 5 + Mockito | 15 | `mvnw test` |
| Backend — connexion, inscription, comptes, JWT | JUnit 5 + Mockito | 11 | `mvnw test` |
| Backend — cycle de vie des statuts | JUnit 5 (tests paramétrés) | 12 | `mvnw test` |
| Backend — contrôleurs REST et sécurité | Spring MockMvc | 16 | `mvnw test` |
| Service d'estimation | pytest + TestClient | 14 | `pytest -v` |
| **Total** | | **68** | |
