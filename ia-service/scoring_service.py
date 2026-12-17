"""
ReparTex — Service d'estimation des réparations (Séance 3)

Calcule, pour une demande de réparation :
  - un prix estimé (en DT),
  - un délai estimé (en jours),
  - un score de difficulté (de 1 à 5).

Logique : un barème de base selon le type de dégât, multiplié par un
coefficient selon le type de vêtement, puis ajusté par des mots-clés
trouvés dans la description (cuir, doublure, urgent...).

Lancement :  uvicorn scoring_service:app --reload --port 8000
Documentation interactive : http://localhost:8000/docs
"""

from enum import Enum

from fastapi import FastAPI
from pydantic import BaseModel, Field

# ---------------------------------------------------------------------------
# 1. Référentiels (doivent correspondre aux valeurs de la base de données)
# ---------------------------------------------------------------------------


class TypeVetement(str, Enum):
    TSHIRT = "TSHIRT"
    PANTALON = "PANTALON"
    JEAN = "JEAN"
    ROBE = "ROBE"
    VESTE = "VESTE"
    MANTEAU = "MANTEAU"
    AUTRE = "AUTRE"


class TypeDegat(str, Enum):
    BOUTON = "BOUTON"
    OURLET = "OURLET"
    COUTURE = "COUTURE"
    FERMETURE_ECLAIR = "FERMETURE_ECLAIR"
    TROU = "TROU"
    AJUSTEMENT = "AJUSTEMENT"


# Barème de base par type de dégât : (prix en DT, délai en jours, difficulté 1-5)
BAREME_DEGAT = {
    TypeDegat.BOUTON: (5.0, 1, 1),
    TypeDegat.OURLET: (8.0, 1, 1),
    TypeDegat.COUTURE: (10.0, 2, 2),
    TypeDegat.AJUSTEMENT: (15.0, 3, 3),
    TypeDegat.FERMETURE_ECLAIR: (12.0, 3, 3),
    TypeDegat.TROU: (14.0, 3, 3),
}

# Coefficient de prix selon le vêtement (un manteau est plus long à travailler)
COEF_VETEMENT = {
    TypeVetement.TSHIRT: 0.9,
    TypeVetement.PANTALON: 1.0,
    TypeVetement.JEAN: 1.15,
    TypeVetement.ROBE: 1.1,
    TypeVetement.VESTE: 1.3,
    TypeVetement.MANTEAU: 1.5,
    TypeVetement.AUTRE: 1.0,
}

# Mots-clés de la description : (mots, coef. prix, jours en +, difficulté en +, explication)
MOTS_CLES = [
    (("cuir", "daim"), 1.5, 2, 2, "matière cuir/daim"),
    (("soie", "dentelle", "satin"), 1.3, 1, 1, "tissu délicat"),
    (("laine", "cachemire"), 1.2, 1, 1, "tissu en laine"),
    (("doublure", "double"), 1.2, 1, 1, "présence d'une doublure"),
    (("plusieurs", "deux", "trois", "multiple"), 1.5, 1, 0, "dégâts multiples"),
]

MOTS_URGENT = ("urgent", "urgence", "rapide", "vite")
COEF_URGENT = 1.3


# ---------------------------------------------------------------------------
# 2. Logique métier (fonction pure, facile à tester)
# ---------------------------------------------------------------------------


def arrondir_demi(valeur: float) -> float:
    """Arrondit un prix au 0,5 DT le plus proche."""
    return round(valeur * 2) / 2


def estimer(type_vetement: TypeVetement, type_degat: TypeDegat, description: str = "") -> dict:
    """Estime le prix, le délai et la difficulté d'une réparation."""
    prix, delai, difficulte = BAREME_DEGAT[type_degat]
    explications = [f"base {type_degat.value.lower()} : {prix:g} DT, {delai} j"]

    coef = COEF_VETEMENT[type_vetement]
    prix *= coef
    if coef != 1.0:
        explications.append(f"vêtement {type_vetement.value.lower()} : x{coef:g}")

    texte = (description or "").lower()

    for mots, coef_prix, jours, diff, explication in MOTS_CLES:
        if any(mot in texte for mot in mots):
            prix *= coef_prix
            delai += jours
            difficulte += diff
            explications.append(explication)

    if any(mot in texte for mot in MOTS_URGENT):
        prix *= COEF_URGENT
        delai = max(1, delai - 1)
        explications.append("urgence : +30 % et 1 jour de moins")

    return {
        "prixEstime": arrondir_demi(prix),
        "delaiEstimeJours": delai,
        "scoreDifficulte": max(1, min(5, difficulte)),
        "explications": explications,
    }


# ---------------------------------------------------------------------------
# 3. API REST (FastAPI)
# ---------------------------------------------------------------------------

app = FastAPI(
    title="ReparTex — Service d'estimation",
    description="Estime le prix, le délai et la difficulté d'une réparation de vêtement.",
    version="1.0.0",
)


class DemandeEstimation(BaseModel):
    typeVetement: TypeVetement
    typeDegat: TypeDegat
    description: str = Field(default="", max_length=1000)

    model_config = {
        "json_schema_extra": {
            "example": {
                "typeVetement": "JEAN",
                "typeDegat": "FERMETURE_ECLAIR",
                "description": "jean épais, urgent",
            }
        }
    }


class ResultatEstimation(BaseModel):
    prixEstime: float
    delaiEstimeJours: int
    scoreDifficulte: int
    explications: list[str]


@app.get("/health")
def health() -> dict:
    """Vérifie que le service est en ligne."""
    return {"status": "ok"}


@app.post("/estimer", response_model=ResultatEstimation)
def estimer_endpoint(demande: DemandeEstimation) -> dict:
    """Retourne l'estimation pour une demande de réparation."""
    return estimer(demande.typeVetement, demande.typeDegat, demande.description)
