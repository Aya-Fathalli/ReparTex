package com.repartex.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Atelier de couture qui prend en charge des réparations (table "atelier"). */
@Entity
@Table(name = "atelier")
public class Atelier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    private String nom;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 100)
    private String ville;

    @Size(max = 20)
    private String telephone;

    @Email(message = "Email invalide")
    @Size(max = 150)
    private String email;

    public Atelier() {
    }

    public Atelier(String nom, String ville, String telephone, String email) {
        this.nom = nom;
        this.ville = ville;
        this.telephone = telephone;
        this.email = email;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
