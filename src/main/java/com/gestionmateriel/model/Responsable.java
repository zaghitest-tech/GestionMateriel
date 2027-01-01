package com.gestionmateriel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Responsable {

    private Integer id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;

    public Responsable(String nom, String prenom, String email) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    @Override
    public String toString() {
        return nom + " " + prenom;
    }
}
