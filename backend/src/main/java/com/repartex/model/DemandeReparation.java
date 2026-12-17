package com.repartex.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    /** Client propriétaire de la demande (null si créée par l'admin pour un client sans compte). */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Utilisateur client;

    @PrePersist
    void avantCreation() {
        if (dateDepot == null) {
            dateDepot = LocalDateTime.now();
        }
        if (statut == null) {
            statut = Statut.DEPOSEE;
        }
    }

    /** Identifiant du client, exposé dans le JSON sans charger tout l'utilisateur. */
    public Long getClientId() {
        return client == null ? null : client.getId();
    }

    /** Vrai si cette demande appartient à l'utilisateur donné. */
    public boolean appartientA(Long utilisateurId) {
        return client != null && client.getId() != null && client.getId().equals(utilisateurId);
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

    public Utilisateur getClient() { return client; }
    public void setClient(Utilisateur client) { this.client = client; }
}
