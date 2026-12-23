package com.gestionmateriel.model;

public class Materiel {

    private Integer id;
    private String reference;
    private String designation;
    private String type;
    private String etat;
    private boolean disponible;
    private Integer responsableId;

    public Materiel() {
    }

    public Materiel(String reference, String designation, String type, String etat, boolean disponible, Integer responsableId) {
        this.reference = reference;
        this.designation = designation;
        this.type = type;
        this.etat = etat;
        this.disponible = disponible;
        this.responsableId = responsableId;
    }

    public Materiel(Integer id, String reference, String designation, String type, String etat, boolean disponible, Integer responsableId) {
        this.id = id;
        this.reference = reference;
        this.designation = designation;
        this.type = type;
        this.etat = etat;
        this.disponible = disponible;
        this.responsableId = responsableId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public Integer getResponsableId() { return responsableId; }
    public void setResponsableId(Integer responsableId) { this.responsableId = responsableId; }

    @Override
    public String toString() {
        return reference + " - " + designation + " (" + etat + ")";
    }
}