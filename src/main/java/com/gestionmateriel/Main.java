package com.gestionmateriel;

import com.gestionmateriel.dao.ResponsableDAO;
import com.gestionmateriel.dao.impl.ResponsableDAOImpl;
import com.gestionmateriel.exception.BusinessException;
import com.gestionmateriel.model.Employe;
import com.gestionmateriel.model.Emprunt;
import com.gestionmateriel.model.Materiel;
import com.gestionmateriel.model.Responsable;
import com.gestionmateriel.service.EmployeService;
import com.gestionmateriel.service.EmpruntService;
import com.gestionmateriel.service.MaterielService;
import com.gestionmateriel.service.impl.EmployeServiceImpl;
import com.gestionmateriel.service.impl.EmpruntServiceImpl;
import com.gestionmateriel.service.impl.MaterielServiceImpl;
import com.gestionmateriel.util.DatabaseConnection;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection db = DatabaseConnection.getInstance();

        try {

            if (!db.testConnection()) {
                System.out.println("✗ Échec de connexion à MySQL ! Vérifie que XAMPP/MySQL est démarré.");
                return;
            }
            System.out.println("✓ Connexion à MySQL réussie !\n");

            ResponsableDAO responsableDAO = new ResponsableDAOImpl();
            EmployeService employeService = new EmployeServiceImpl();
            MaterielService materielService = new MaterielServiceImpl();
            EmpruntService empruntService = new EmpruntServiceImpl();

            long suffix = System.currentTimeMillis() % 10000;

            System.out.println("=== TEST 1 : RESPONSABLE ===");
            List<Responsable> responsables = responsableDAO.findAll();
            Responsable resp;
            if (responsables.isEmpty()) {
                resp = new Responsable(null, "Alami", "Youssef", "y.alami" + suffix + "@entreprise.ma", "1234");
                responsableDAO.save(resp);
                System.out.println("✓ Responsable ajouté : ID=" + resp.getId());
            } else {
                resp = responsables.get(0);
                System.out.println("✓ Responsable existant utilisé : ID=" + resp.getId());
            }

            System.out.println("\n=== TEST 2 : EMPLOYE ===");
            Employe emp = new Employe("Bennani", "Salma", "s.bennani" + suffix + "@entreprise.ma", "IT");
            employeService.ajouterEmploye(emp);
            System.out.println("✓ Employé ajouté : ID=" + emp.getId() + " | " + emp);

            emp.setService("Finance");
            employeService.modifierEmploye(emp);
            System.out.println("✓ Employé modifié : " + employeService.trouverParId(emp.getId()));
            System.out.println("✓ Recherche 'Bennani' : " + employeService.rechercher("Bennani").size() + " résultat(s)");

            System.out.println("\n=== TEST 3 : MATERIEL + REGLE R1 ===");
            String ref = "LAP-" + suffix;
            Materiel mat = new Materiel(ref, "Dell Latitude 5540", "PC Portable", "BON", true, resp.getId());
            materielService.ajouterMateriel(mat);
            System.out.println("✓ Matériel ajouté : ID=" + mat.getId() + " | " + mat + " | dispo=" + mat.isDisponible());

            try {
                Materiel doublon = new Materiel(ref, "Autre PC", "PC Portable", "BON", true, resp.getId());
                materielService.ajouterMateriel(doublon);
                System.out.println("✗ ERREUR : R1 n'a pas bloqué le doublon !");
            } catch (BusinessException e) {
                System.out.println("✓ R1 OK (erreur attendue) : " + e.getMessage());
            }

            System.out.println("\n=== TEST 4 : EMPRUNT (TRANSACTION) + REGLE R2 ===");
            empruntService.emprunterMateriel(emp.getId(), mat.getId(), resp.getId());
            System.out.println("✓ Emprunt enregistré !");
            System.out.println("  -> Disponible après emprunt : " + materielService.trouverParId(mat.getId()).isDisponible());

            try {
                empruntService.emprunterMateriel(emp.getId(), mat.getId(), resp.getId());
                System.out.println("✗ ERREUR : R2 n'a pas bloqué l'emprunt !");
            } catch (BusinessException e) {
                System.out.println("✓ R2 OK (erreur attendue) : " + e.getMessage());
            }

            try {
                employeService.supprimerEmploye(emp.getId());
                System.out.println("✗ ERREUR : la suppression aurait dû être bloquée !");
            } catch (BusinessException e) {
                System.out.println("✓ Blocage suppression employé OK : " + e.getMessage());
            }

            List<Emprunt> enCours = empruntService.listerEnCours();
            System.out.println("\n✓ Emprunts en cours : " + enCours.size());

            Integer empruntId = enCours.stream()
                    .filter(em -> mat.getId().equals(em.getMaterielId()))
                    .map(Emprunt::getId)
                    .findFirst()
                    .orElse(null);

            System.out.println("\n=== TEST 5 : RETOUR (TRANSACTION) ===");
            if (empruntId != null) {
                empruntService.retournerMateriel(empruntId, LocalDate.now());
                System.out.println("✓ Matériel retourné !");
                System.out.println("  -> Disponible après retour : " + materielService.trouverParId(mat.getId()).isDisponible());
            }

            System.out.println("\n=== TEST 6 : CHANGEMENT D'ETAT ===");
            materielService.changerEtat(mat.getId(), "EN_PANNE");
            Materiel apresPanne = materielService.trouverParId(mat.getId());
            System.out.println("✓ Après EN_PANNE : etat=" + apresPanne.getEtat() + " | dispo=" + apresPanne.isDisponible());

            try {
                empruntService.emprunterMateriel(emp.getId(), mat.getId(), resp.getId());
                System.out.println("✗ ERREUR : un matériel EN_PANNE ne doit pas être emprunté !");
            } catch (BusinessException e) {
                System.out.println("✓ R2 (matériel EN_PANNE) OK : " + e.getMessage());
            }

            materielService.changerEtat(mat.getId(), "BON");
            Materiel apresReparation = materielService.trouverParId(mat.getId());
            System.out.println("✓ Après BON : etat=" + apresReparation.getEtat() + " | dispo=" + apresReparation.isDisponible());

            System.out.println("\n=== FIN DES TESTS : vérifie les données dans phpMyAdmin ! ===");

        } catch (Exception e) {
            System.err.println("✗ Erreur inattendue : " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.closePool();
        }
    }
}
