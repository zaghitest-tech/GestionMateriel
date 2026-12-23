package com.gestionmateriel.service.impl;

import com.gestionmateriel.dao.EmpruntDAO;
import com.gestionmateriel.dao.MaterielDAO;
import com.gestionmateriel.dao.ResponsableDAO;
import com.gestionmateriel.dao.impl.EmpruntDAOImpl;
import com.gestionmateriel.dao.impl.MaterielDAOImpl;
import com.gestionmateriel.dao.impl.ResponsableDAOImpl;
import com.gestionmateriel.exception.BusinessException;
import com.gestionmateriel.model.Materiel;
import com.gestionmateriel.service.MaterielService;

import java.util.List;

public class MaterielServiceImpl implements MaterielService {

    private final MaterielDAO materielDAO;
    private final EmpruntDAO empruntDAO;
    private final ResponsableDAO responsableDAO;

    public MaterielServiceImpl() {
        this.materielDAO = new MaterielDAOImpl();
        this.empruntDAO = new EmpruntDAOImpl();
        this.responsableDAO = new ResponsableDAOImpl();
    }

    public MaterielServiceImpl(MaterielDAO materielDAO, EmpruntDAO empruntDAO, ResponsableDAO responsableDAO) {
        this.materielDAO = materielDAO;
        this.empruntDAO = empruntDAO;
        this.responsableDAO = responsableDAO;
    }

    @Override
    public boolean ajouterMateriel(Materiel materiel) {
        validerMateriel(materiel);

        // R1 : la référence doit être unique
        if (materielDAO.existsByReference(materiel.getReference())) {
            throw new BusinessException("R1 : Un matériel avec la référence '" + materiel.getReference() + "' existe déjà.");
        }

        // Si l'état indique une indisponibilité, forcer disponible = false
        if (isEtatIndisponible(materiel.getEtat())) {
            materiel.setDisponible(false);
        }

        return materielDAO.add(materiel);
    }

    @Override
    public boolean modifierMateriel(Materiel materiel) {
        if (materiel == null || materiel.getId() == null) {
            throw new BusinessException("L'identifiant du matériel est obligatoire pour la modification.");
        }
        Materiel existant = materielDAO.findById(materiel.getId());
        if (existant == null) {
            throw new BusinessException("Aucun matériel trouvé avec l'ID : " + materiel.getId());
        }

        validerMateriel(materiel);

        // R1 : si la référence change, vérifier son unicité
        if (!existant.getReference().equalsIgnoreCase(materiel.getReference())
                && materielDAO.existsByReference(materiel.getReference())) {
            throw new BusinessException("R1 : Un matériel avec la référence '" + materiel.getReference() + "' existe déjà.");
        }

        if (isEtatIndisponible(materiel.getEtat())) {
            materiel.setDisponible(false);
        } else if (empruntDAO.hasEmpruntEnCoursByMateriel(materiel.getId())) {
            materiel.setDisponible(false);
        }

        return materielDAO.update(materiel);
    }

    @Override
    public boolean supprimerMateriel(Integer id) {
        if (id == null) {
            throw new BusinessException("L'identifiant du matériel est obligatoire.");
        }
        if (materielDAO.findById(id) == null) {
            throw new BusinessException("Aucun matériel trouvé avec l'ID : " + id);
        }
        if (empruntDAO.hasEmpruntEnCoursByMateriel(id)) {
            throw new BusinessException("Impossible de supprimer ce matériel : il est actuellement emprunté.");
        }
        return materielDAO.delete(id);
    }

    @Override
    public boolean changerEtat(Integer id, String nouvelEtat) {
        if (id == null) {
            throw new BusinessException("L'identifiant du matériel est obligatoire.");
        }
        if (isBlank(nouvelEtat)) {
            throw new BusinessException("Le nouvel état du matériel est obligatoire.");
        }

        Materiel materiel = materielDAO.findById(id);
        if (materiel == null) {
            throw new BusinessException("Aucun matériel trouvé avec l'ID : " + id);
        }

        String etatNettoye = nouvelEtat.trim();
        boolean etatUpdated = materielDAO.updateEtat(id, etatNettoye);
        if (!etatUpdated) {
            return false;
        }

        if (isEtatIndisponible(etatNettoye)) {
            materielDAO.updateDisponibilite(id, false);
        } else if (!empruntDAO.hasEmpruntEnCoursByMateriel(id)) {
            materielDAO.updateDisponibilite(id, true);
        }

        return true;
    }

    @Override
    public Materiel trouverParId(Integer id) {
        if (id == null) {
            throw new BusinessException("L'identifiant du matériel ne peut pas être null.");
        }
        return materielDAO.findById(id);
    }

    @Override
    public Materiel trouverParReference(String reference) {
        if (isBlank(reference)) {
            throw new BusinessException("La référence du matériel ne peut pas être vide.");
        }
        return materielDAO.findByReference(reference.trim());
    }

    @Override
    public List<Materiel> listerTous() {
        return materielDAO.findAll();
    }

    @Override
    public List<Materiel> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return materielDAO.findAll();
        }
        return materielDAO.search(keyword.trim());
    }

    private void validerMateriel(Materiel materiel) {
        if (materiel == null) {
            throw new BusinessException("Les données du matériel ne peuvent pas être nulles.");
        }
        if (isBlank(materiel.getReference())) {
            throw new BusinessException("La référence du matériel est obligatoire.");
        }
        if (isBlank(materiel.getDesignation())) {
            throw new BusinessException("La désignation du matériel est obligatoire.");
        }
        if (isBlank(materiel.getType())) {
            throw new BusinessException("Le type du matériel est obligatoire.");
        }
        if (isBlank(materiel.getEtat())) {
            throw new BusinessException("L'état du matériel est obligatoire.");
        }
        if (materiel.getResponsableId() != null && responsableDAO.findById(materiel.getResponsableId()) == null) {
            throw new BusinessException("Aucun responsable trouvé avec l'ID : " + materiel.getResponsableId());
        }

        materiel.setReference(materiel.getReference().trim());
        materiel.setDesignation(materiel.getDesignation().trim());
        materiel.setType(materiel.getType().trim());
        materiel.setEtat(materiel.getEtat().trim());
    }

    public static boolean isEtatIndisponible(String etat) {
        if (etat == null) {
            return false;
        }
        String normalized = etat.trim().toUpperCase().replace(" ", "_").replace("-", "_");
        return normalized.contains("PANNE")
                || normalized.contains("HORS_SERVICE")
                || normalized.contains("MAINTENANCE")
                || normalized.contains("REPARATION");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
