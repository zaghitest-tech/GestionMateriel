package com.gestionmateriel.service.impl;

import com.gestionmateriel.dao.EmployeDAO;
import com.gestionmateriel.dao.EmpruntDAO;
import com.gestionmateriel.dao.impl.EmployeDAOImpl;
import com.gestionmateriel.dao.impl.EmpruntDAOImpl;
import com.gestionmateriel.exception.BusinessException;
import com.gestionmateriel.model.Employe;
import com.gestionmateriel.service.EmployeService;

import java.util.List;

public class EmployeServiceImpl implements EmployeService {

    private final EmployeDAO employeDAO;
    private final EmpruntDAO empruntDAO;

    public EmployeServiceImpl() {
        this.employeDAO = new EmployeDAOImpl();
        this.empruntDAO = new EmpruntDAOImpl();
    }

    public EmployeServiceImpl(EmployeDAO employeDAO, EmpruntDAO empruntDAO) {
        this.employeDAO = employeDAO;
        this.empruntDAO = empruntDAO;
    }

    @Override
    public boolean ajouterEmploye(Employe employe) {
        validerEmploye(employe);
        return employeDAO.add(employe);
    }

    @Override
    public boolean modifierEmploye(Employe employe) {
        if (employe == null || employe.getId() == null) {
            throw new BusinessException("L'identifiant de l'employé est obligatoire pour la modification.");
        }
        if (employeDAO.findById(employe.getId()) == null) {
            throw new BusinessException("Aucun employé trouvé avec l'ID : " + employe.getId());
        }
        validerEmploye(employe);
        return employeDAO.update(employe);
    }

    @Override
    public boolean supprimerEmploye(Integer id) {
        if (id == null) {
            throw new BusinessException("L'identifiant de l'employé est obligatoire.");
        }
        if (employeDAO.findById(id) == null) {
            throw new BusinessException("Aucun employé trouvé avec l'ID : " + id);
        }
        if (empruntDAO.hasEmpruntEnCoursByEmploye(id)) {
            throw new BusinessException("Impossible de supprimer cet employé : il a encore un ou plusieurs emprunts en cours.");
        }
        return employeDAO.delete(id);
    }

    @Override
    public Employe trouverParId(Integer id) {
        if (id == null) {
            throw new BusinessException("L'identifiant de l'employé ne peut pas être null.");
        }
        return employeDAO.findById(id);
    }

    @Override
    public List<Employe> listerTous() {
        return employeDAO.findAll();
    }

    @Override
    public List<Employe> rechercher(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return employeDAO.findAll();
        }
        return employeDAO.search(keyword.trim());
    }

    private void validerEmploye(Employe employe) {
        if (employe == null) {
            throw new BusinessException("Les données de l'employé ne peuvent pas être nulles.");
        }
        if (isBlank(employe.getNom())) {
            throw new BusinessException("Le nom de l'employé est obligatoire.");
        }
        if (isBlank(employe.getPrenom())) {
            throw new BusinessException("Le prénom de l'employé est obligatoire.");
        }
        if (isBlank(employe.getEmail()) || !employe.getEmail().contains("@")) {
            throw new BusinessException("L'adresse email de l'employé est invalide.");
        }
        if (isBlank(employe.getService())) {
            throw new BusinessException("Le service de l'employé est obligatoire.");
        }

        employe.setNom(employe.getNom().trim());
        employe.setPrenom(employe.getPrenom().trim());
        employe.setEmail(employe.getEmail().trim());
        employe.setService(employe.getService().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
