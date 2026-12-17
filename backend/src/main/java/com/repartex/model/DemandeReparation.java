package com.repartex.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Demande de réparation d'un vêtement — entité principale (table "demande_reparation"). */
@Entity
@Table(name = "demande_reparation")
public class DemandeReparation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_client", nullable = false, length = 100)
    private String nomClient;

    @Column(name = "email_client", nullable = false, length = 150)
    private String emailClient;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_vetement", nullable = false, length = 30)
    private TypeVetement typeVetement;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_degat", nullable = false, length = 30)
    private TypeDegat typeDegat;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.DEPOSEE;

    // Champs remplis par le service Python d'estimation
    @Column(name = "prix_estime", precision = 8, scale = 2)
    private BigDecimal prixEstime;

    @Column(name = "delai_estime_jours")
    private Integer delaiEstimeJours;

    @Column(name = "score_difficulte")
    private Integer scoreDifficulte;

    @Column(name = "date_depot", nullable = false, updatable = false)
    private LocalDateTime dateDepot;

    // Plusieurs demandes peuvent être confiées au même atelier (optionnel)
    @ManyToOne
    @JoinColumn(name = "atelier_id")
    private Atelier atelier;

    @PrePersist
    void avantCreation() {
        if (dateDepot == null) {
            dateDepot = LocalDateTime.now();
        }
        if (statut == null) {
            statut = Statut.DEPOSEE;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }

    public String getEmailClient() { return emailClient; }
    public void setEmailClient(String emailClient) { this.emailClient = emailClient; }

    public TypeVetement getTypeVetement() { return typeVetement; }
    public void setTypeVetement(TypeVetement typeVetement) { this.typeVetement = typeVetement; }

    public TypeDegat getTypeDegat() { return typeDegat; }
    public void setTypeDegat(TypeDegat typeDegat) { this.typeDegat = typeDegat; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }

    public BigDecimal getPrixEstime() { return prixEstime; }
    public void setPrixEstime(BigDecimal prixEstime) { this.prixEstime = prixEstime; }

    public Integer getDelaiEstimeJours() { return delaiEstimeJours; }
    public void setDelaiEstimeJours(Integer delaiEstimeJours) { this.delaiEstimeJours = delaiEstimeJours; }

    public Integer getScoreDifficulte() { return scoreDifficulte; }
    public void setScoreDifficulte(Integer scoreDifficulte) { this.scoreDifficulte = scoreDifficulte; }

    public LocalDateTime getDateDepot() { return dateDepot; }
    public void setDateDepot(LocalDateTime dateDepot) { this.dateDepot = dateDepot; }

    public Atelier getAtelier() { return atelier; }
    public void setAtelier(Atelier atelier) { this.atelier = atelier; }
}
