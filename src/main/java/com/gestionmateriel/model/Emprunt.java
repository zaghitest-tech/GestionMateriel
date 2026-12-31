package com.gestionmateriel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Emprunt {

    private Integer id;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourEffective;
    private Integer employeId;
    private Integer materielId;
    private Integer responsableId;

    public Emprunt(LocalDate dateEmprunt, Integer employeId, Integer materielId, Integer responsableId) {
        this.dateEmprunt = dateEmprunt;
        this.dateRetourEffective = null;
        this.employeId = employeId;
        this.materielId = materielId;
        this.responsableId = responsableId;
    }

    @Override
    public String toString() {
        return "Emprunt #" + id + " | date=" + dateEmprunt;
    }
}
