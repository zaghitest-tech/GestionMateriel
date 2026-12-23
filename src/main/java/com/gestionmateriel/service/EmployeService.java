package com.gestionmateriel.service;

import com.gestionmateriel.model.Employe;
import java.util.List;

public interface EmployeService {
    boolean ajouterEmploye(Employe employe);
    boolean modifierEmploye(Employe employe);
    boolean supprimerEmploye(Integer id);
    Employe trouverParId(Integer id);
    List<Employe> listerTous();
    List<Employe> rechercher(String keyword);
}
