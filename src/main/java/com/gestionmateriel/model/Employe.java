package com.gestionmateriel.model;

public class Employe {

    private Integer id;
    private String nom;
    private String prenom;
    private String email;
    private String service;

    public Employe() {
    }

    public Employe(String nom, String prenom, String email, String service) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.service = service;
    }

    public Employe(Integer id, String nom, String prenom, String email, String service) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.service = service;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    @Override
    public String toString() {
        return nom + " " + prenom + " (" + service + ")";
    }
}