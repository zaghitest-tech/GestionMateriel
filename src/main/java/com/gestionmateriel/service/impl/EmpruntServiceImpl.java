package com.gestionmateriel.service.impl;

import com.gestionmateriel.dao.EmployeDAO;
import com.gestionmateriel.dao.EmpruntDAO;
import com.gestionmateriel.dao.MaterielDAO;
import com.gestionmateriel.dao.ResponsableDAO;
import com.gestionmateriel.dao.impl.EmployeDAOImpl;
import com.gestionmateriel.dao.impl.EmpruntDAOImpl;
import com.gestionmateriel.dao.impl.MaterielDAOImpl;
import com.gestionmateriel.dao.impl.ResponsableDAOImpl;
import com.gestionmateriel.exception.BusinessException;
import com.gestionmateriel.model.Employe;
import com.gestionmateriel.model.Emprunt;
import com.gestionmateriel.model.Materiel;
import com.gestionmateriel.service.EmpruntService;
import com.gestionmateriel.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EmpruntServiceImpl implements EmpruntService {

    // Limite d'emprunts simultanés par employé (modifiable selon le cahier des charges)
    public static final int MAX_EMPRUNTS_EN_COURS = 3;

    private final EmpruntDAO empruntDAO;
    private final EmployeDAO employeDAO;
    private final MaterielDAO materielDAO;
    private final ResponsableDAO responsableDAO;

    public EmpruntServiceImpl() {
        this.empruntDAO = new EmpruntDAOImpl();
        this.employeDAO = new EmployeDAOImpl();
        this.materielDAO = new MaterielDAOImpl();
        this.responsableDAO = new ResponsableDAOImpl();
    }

    public EmpruntServiceImpl(EmpruntDAO empruntDAO, EmployeDAO employeDAO, MaterielDAO materielDAO, ResponsableDAO responsableDAO) {
        this.empruntDAO = empruntDAO;
        this.employeDAO = employeDAO;
        this.materielDAO = materielDAO;
        this.responsableDAO = responsableDAO;
    }

    @Override
    public boolean emprunterMateriel(Integer employeId, Integer materielId, Integer responsableId) {
        if (employeId == null || materielId == null) {
            throw new BusinessException("L'employé et le matériel sont obligatoires.");
        }

        Employe employe = employeDAO.findById(employeId);
        if (employe == null) {
            throw new BusinessException("Aucun employé trouvé avec l'ID : " + employeId);
        }

        Materiel materiel = materielDAO.findById(materielId);
        if (materiel == null) {
            throw new BusinessException("Aucun matériel trouvé avec l'ID : " + materielId);
        }

        if (responsableId != null && responsableDAO.findById(responsableId) == null) {
            throw new BusinessException("Aucun responsable trouvé avec l'ID : " + responsableId);
        }

        // R2 : le matériel doit être disponible, en état utilisable et sans emprunt en cours
        if (!materiel.isDisponible()
                || MaterielServiceImpl.isEtatIndisponible(materiel.getEtat())
                || empruntDAO.hasEmpruntEnCoursByMateriel(materielId)) {
            throw new BusinessException("R2 : Le matériel '" + materiel.getReference() + "' n'est pas disponible pour un emprunt.");
        }

        // R3 : limite d'emprunts simultanés par employé
        int enCours = empruntDAO.countEmpruntsEnCoursByEmploye(employeId);
        if (enCours >= MAX_EMPRUNTS_EN_COURS) {
            throw new BusinessException("R3 : Cet employé a déjà atteint la limite de " + MAX_EMPRUNTS_EN_COURS + " emprunts en cours.");
        }

        Emprunt emprunt = new Emprunt(LocalDate.now(), employeId, materielId, responsableId);

        // Transaction : insérer l'emprunt ET rendre le matériel indisponible
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean added = empruntDAO.add(conn, emprunt);
                boolean updated = materielDAO.updateDisponibilite(conn, materielId, false);

                if (added && updated) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    throw new BusinessException("Échec de la transaction d'emprunt (annulée).");
                }
            } catch (SQLException e) {
                conn.rollback();
                throw new BusinessException("Erreur lors de l'enregistrement de l'emprunt : " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new BusinessException("Erreur de connexion à la base de données : " + e.getMessage(), e);
        }
    }

    @Override
    public boolean retournerMateriel(Integer empruntId, LocalDate dateRetourEffective) {
        if (empruntId == null) {
            throw new BusinessException("L'identifiant de l'emprunt est obligatoire.");
        }

        Emprunt emprunt = empruntDAO.findById(empruntId);
        if (emprunt == null) {
            throw new BusinessException("Aucun emprunt trouvé avec l'ID : " + empruntId);
        }
        if (emprunt.getDateRetourEffective() != null) {
            throw new BusinessException("Cet emprunt a déjà été retourné le " + emprunt.getDateRetourEffective() + ".");
        }

        LocalDate dateRetour = (dateRetourEffective != null) ? dateRetourEffective : LocalDate.now();
        if (emprunt.getDateEmprunt() != null && dateRetour.isBefore(emprunt.getDateEmprunt())) {
            throw new BusinessException("La date de retour ne peut pas être antérieure à la date d'emprunt.");
        }

        Materiel materiel = materielDAO.findById(emprunt.getMaterielId());
        boolean rendreDisponible = materiel != null && !MaterielServiceImpl.isEtatIndisponible(materiel.getEtat());

        // Transaction : enregistrer le retour ET remettre le matériel disponible (si en bon état)
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean retourOk = empruntDAO.enregistrerRetour(conn, empruntId, dateRetour);
                boolean dispoOk = true;
                if (rendreDisponible) {
                    dispoOk = materielDAO.updateDisponibilite(conn, emprunt.getMaterielId(), true);
                }

                if (retourOk && dispoOk) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    throw new BusinessException("Échec de la transaction de retour (annulée).");
                }
            } catch (SQLException e) {
                conn.rollback();
                throw new BusinessException("Erreur lors du retour du matériel : " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new BusinessException("Erreur de connexion à la base de données : " + e.getMessage(), e);
        }
    }

    @Override
    public Emprunt trouverParId(Integer id) {
        if (id == null) {
            throw new BusinessException("L'identifiant de l'emprunt ne peut pas être null.");
        }
        return empruntDAO.findById(id);
    }

    @Override
    public List<Emprunt> listerTous() {
        return empruntDAO.findAll();
    }

    @Override
    public List<Emprunt> listerEnCours() {
        return empruntDAO.findEnCours();
    }

    @Override
    public List<Emprunt> listerParEmploye(Integer employeId) {
        if (employeId == null) {
            throw new BusinessException("L'identifiant de l'employé ne peut pas être null.");
        }
        return empruntDAO.findByEmploye(employeId);
    }
}
