package com.gestionmateriel.model;

import java.time.LocalDate;



public class Emprunt {

    private Integer id;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourEffective;
    private Integer employeId;
    private Integer materielId;
    private Integer responsableId;

    public Emprunt() {
    }

    public Emprunt(LocalDate dateEmprunt, Integer employeId, Integer materielId, Integer responsableId) {
        this.dateEmprunt = dateEmprunt;
        this.dateRetourEffective = null;
        this.employeId = employeId;
        this.materielId = materielId;
        this.responsableId = responsableId;
    }

    public Emprunt(Integer id, LocalDate dateEmprunt, LocalDate dateRetourEffective, Integer employeId, Integer materielId, Integer responsableId) {
        this.id = id;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourEffective = dateRetourEffective;
        this.employeId = employeId;
        this.materielId = materielId;
        this.responsableId = responsableId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public LocalDate getDateRetourEffective() { return dateRetourEffective; }
    public void setDateRetourEffective(LocalDate dateRetourEffective) { this.dateRetourEffective = dateRetourEffective; }

    public Integer getEmployeId() { return employeId; }
    public void setEmployeId(Integer employeId) { this.employeId = employeId; }

    public Integer getMaterielId() { return materielId; }
    public void setMaterielId(Integer materielId) { this.materielId = materielId; }

    public Integer getResponsableId() { return responsableId; }
    public void setResponsableId(Integer responsableId) { this.responsableId = responsableId; }

    @Override
    public String toString() {
        return "Emprunt #" + id + " | date=" + dateEmprunt;
    }
}