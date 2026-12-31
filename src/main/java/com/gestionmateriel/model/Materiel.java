package com.gestionmateriel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Materiel {

    private Integer id;
    private String reference;
    private String designation;
    private String type;
    private String etat;
    private boolean disponible;
    private Integer responsableId;

    public Materiel(String reference, String designation, String type, String etat, boolean disponible, Integer responsableId) {
        this.reference = reference;
        this.designation = designation;
        this.type = type;
        this.etat = etat;
        this.disponible = disponible;
        this.responsableId = responsableId;
    }

    @Override
    public String toString() {
        return reference + " - " + designation + " (" + etat + ")";
    }
}
