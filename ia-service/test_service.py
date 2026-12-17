"""
Tests unitaires du service d'estimation ReparTex.
Lancement :  pytest -v
"""

from fastapi.testclient import TestClient

from scoring_service import TypeDegat, TypeVetement, app, arrondir_demi, estimer

client = TestClient(app)


# ---------------------------------------------------------------------------
# Tests de la logique métier
# ---------------------------------------------------------------------------


def test_bouton_pantalon_cas_simple():
    r = estimer(TypeVetement.PANTALON, TypeDegat.BOUTON)
    assert r["prixEstime"] == 5.0
    assert r["delaiEstimeJours"] == 1
    assert r["scoreDifficulte"] == 1


def test_exemple_de_la_fiche_de_cadrage():
    r = estimer(TypeVetement.JEAN, TypeDegat.FERMETURE_ECLAIR, "jean épais, urgent")
    assert r["prixEstime"] == 18.0
    assert r["delaiEstimeJours"] == 2
    assert r["scoreDifficulte"] == 3


def test_manteau_plus_cher_que_tshirt():
    manteau = estimer(TypeVetement.MANTEAU, TypeDegat.TROU)
    tshirt = estimer(TypeVetement.TSHIRT, TypeDegat.TROU)
    assert manteau["prixEstime"] > tshirt["prixEstime"]


def test_cuir_augmente_prix_delai_et_difficulte():
    normal = estimer(TypeVetement.VESTE, TypeDegat.COUTURE, "")
    cuir = estimer(TypeVetement.VESTE, TypeDegat.COUTURE, "veste en cuir")
    assert cuir["prixEstime"] > normal["prixEstime"]
    assert cuir["delaiEstimeJours"] == normal["delaiEstimeJours"] + 2
    assert cuir["scoreDifficulte"] == normal["scoreDifficulte"] + 2


def test_mots_cles_insensibles_a_la_casse():
    r1 = estimer(TypeVetement.ROBE, TypeDegat.OURLET, "robe en SOIE")
    r2 = estimer(TypeVetement.ROBE, TypeDegat.OURLET, "robe en soie")
    assert r1 == r2


def test_urgence_reduit_le_delai_sans_descendre_sous_1_jour():
    r = estimer(TypeVetement.PANTALON, TypeDegat.OURLET, "urgent")
    assert r["delaiEstimeJours"] == 1


def test_difficulte_plafonnee_a_5():
    r = estimer(
        TypeVetement.MANTEAU,
        TypeDegat.TROU,
        "manteau en cuir avec doublure en soie, laine",
    )
    assert r["scoreDifficulte"] == 5


def test_description_vide_ou_none():
    assert estimer(TypeVetement.JEAN, TypeDegat.OURLET, None)["prixEstime"] > 0
    assert estimer(TypeVetement.JEAN, TypeDegat.OURLET, "")["prixEstime"] > 0


def test_arrondi_au_demi_dinar():
    assert arrondir_demi(13.8) == 14.0
    assert arrondir_demi(9.2) == 9.0
    assert arrondir_demi(9.3) == 9.5


def test_tous_les_cas_donnent_un_resultat_valide():
    for vetement in TypeVetement:
        for degat in TypeDegat:
            r = estimer(vetement, degat)
            assert r["prixEstime"] > 0
            assert r["delaiEstimeJours"] >= 1
            assert 1 <= r["scoreDifficulte"] <= 5


# ---------------------------------------------------------------------------
# Tests de l'API REST
# ---------------------------------------------------------------------------


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "ok"}


def test_api_estimer_ok():
    response = client.post(
        "/estimer",
        json={"typeVetement": "JEAN", "typeDegat": "FERMETURE_ECLAIR", "description": "urgent"},
    )
    assert response.status_code == 200
    data = response.json()
    assert set(data) == {"prixEstime", "delaiEstimeJours", "scoreDifficulte", "explications"}


def test_api_type_invalide_renvoie_422():
    response = client.post("/estimer", json={"typeVetement": "CHAUSSURE", "typeDegat": "TROU"})
    assert response.status_code == 422


def test_api_champ_manquant_renvoie_422():
    response = client.post("/estimer", json={"typeVetement": "JEAN"})
    assert response.status_code == 422
