package com.gestionmateriel.service;

import com.gestionmateriel.model.Emprunt;
import java.time.LocalDate;
import java.util.List;

public interface EmpruntService {
    boolean emprunterMateriel(Integer employeId, Integer materielId, Integer responsableId);
    boolean retournerMateriel(Integer empruntId, LocalDate dateRetourEffective);
    Emprunt trouverParId(Integer id);
    List<Emprunt> listerTous();
    List<Emprunt> listerEnCours();
    List<Emprunt> listerParEmploye(Integer employeId);
}
