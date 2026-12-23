package com.gestionmateriel.service;

import com.gestionmateriel.model.Materiel;
import java.util.List;

public interface MaterielService {
    boolean ajouterMateriel(Materiel materiel);
    boolean modifierMateriel(Materiel materiel);
    boolean supprimerMateriel(Integer id);
    boolean changerEtat(Integer id, String nouvelEtat);
    Materiel trouverParId(Integer id);
    Materiel trouverParReference(String reference);
    List<Materiel> listerTous();
    List<Materiel> rechercher(String keyword);
}
