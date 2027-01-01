package com.gestionmateriel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employe {

    private Integer id;
    private String nom;
    private String prenom;
    private String email;
    private String service;
    private String motDePasse;

    public Employe(String nom, String prenom, String email, String service) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.service = service;
    }

    @Override
    public String toString() {
        return nom + " " + prenom + " (" + service + ")";
    }
}
