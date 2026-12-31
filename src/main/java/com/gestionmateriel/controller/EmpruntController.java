package com.gestionmateriel.controller;

import com.gestionmateriel.dao.ResponsableDAO;
import com.gestionmateriel.dao.impl.ResponsableDAOImpl;

import com.gestionmateriel.model.Emprunt;
import com.gestionmateriel.model.Employe;
import com.gestionmateriel.model.Materiel;
import com.gestionmateriel.model.Responsable;

import com.gestionmateriel.service.EmpruntService;
import com.gestionmateriel.service.EmployeService;
import com.gestionmateriel.service.MaterielService;

import com.gestionmateriel.service.impl.EmpruntServiceImpl;
import com.gestionmateriel.service.impl.EmployeServiceImpl;
import com.gestionmateriel.service.impl.MaterielServiceImpl;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class EmpruntController {

    @FXML
    private ComboBox<Employe> comboEmploye;

    @FXML
    private ComboBox<Materiel> comboMateriel;

    @FXML
    private ComboBox<Responsable> comboResponsable;

    @FXML
    private TableView<Emprunt> tableEmprunts;

    @FXML
    private TableColumn<Emprunt, Integer> colId;

    @FXML
    private TableColumn<Emprunt, Integer> colEmployeId;

    @FXML
    private TableColumn<Emprunt, Integer> colMaterielId;

    @FXML
    private TableColumn<Emprunt, Integer> colResponsableId;

    @FXML
    private TableColumn<Emprunt, LocalDate> colDateEmprunt;

    @FXML
    private Label lblMessage;

    private final EmpruntService empruntService =
            new EmpruntServiceImpl();

    private final EmployeService employeService =
            new EmployeServiceImpl();

    private final MaterielService materielService =
            new MaterielServiceImpl();

    private final ResponsableDAO responsableDAO =
            new ResponsableDAOImpl();


    // Initialiser l'interface

    @FXML
    public void initialize() {

        configurerTableau();

        try {
            chargerDonnees();
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }


    // Configurer les colonnes du tableau

    private void configurerTableau() {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        colEmployeId.setCellValueFactory(
                new PropertyValueFactory<>("employeId"));

        colMaterielId.setCellValueFactory(
                new PropertyValueFactory<>("materielId"));

        colResponsableId.setCellValueFactory(
                new PropertyValueFactory<>("responsableId"));

        colDateEmprunt.setCellValueFactory(
                new PropertyValueFactory<>("dateEmprunt"));
    }


    // Charger les données depuis la base

    private void chargerDonnees() {

        comboEmploye.getItems().setAll(
                employeService.listerTous());

        comboResponsable.getItems().setAll(
                responsableDAO.findAll());

        comboMateriel.getItems().clear();

        for (Materiel materiel : materielService.listerTous()) {

            if (materiel.isDisponible()
                    && !MaterielServiceImpl.isEtatIndisponible(
                    materiel.getEtat())) {

                comboMateriel.getItems().add(materiel);
            }
        }

        tableEmprunts.getItems().setAll(
                empruntService.listerTous());
    }


    // Enregistrer un emprunt

    @FXML
    private void handleEnregistrer() {

        Employe employe = comboEmploye.getValue();

        Materiel materiel = comboMateriel.getValue();

        Responsable responsable = comboResponsable.getValue();

        if (employe == null || materiel == null
                || responsable == null) {

            afficherErreur("Veuillez remplir tous les champs.");
            return;
        }

        boolean resultat;

        try {

            resultat = empruntService.emprunterMateriel(
                    employe.getId(),
                    materiel.getId(),
                    responsable.getId()
            );

        } catch (RuntimeException e) {

            afficherErreur(e.getMessage());
            return;
        }

        if (resultat) {

            viderFormulaire();

            try {

                chargerDonnees();

                afficherSucces("Emprunt enregistré avec succès !");

            } catch (RuntimeException e) {

                afficherErreur(
                        "Emprunt enregistré, mais actualisation impossible."
                );
            }

        } else {

            afficherErreur("Impossible d'enregistrer l'emprunt.");
        }
    }


    // Actualiser la liste

    @FXML
    private void handleActualiser() {

        try {

            chargerDonnees();

            afficherSucces("Liste actualisée.");

        } catch (RuntimeException e) {

            afficherErreur(e.getMessage());
        }
    }


    // Vider le formulaire

    private void viderFormulaire() {

        comboEmploye.getSelectionModel().clearSelection();

        comboMateriel.getSelectionModel().clearSelection();

        comboResponsable.getSelectionModel().clearSelection();
    }


    // Afficher un message de succès

    private void afficherSucces(String message) {

        lblMessage.setStyle("-fx-text-fill: green;");
        lblMessage.setText(message);
    }


    // Afficher un message d'erreur

    private void afficherErreur(String message) {

        lblMessage.setStyle("-fx-text-fill: red;");
        lblMessage.setText(message);
    }
}