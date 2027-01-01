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
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class EmpruntController {

    @FXML private VBox rootPane;
    @FXML private ComboBox<Employe> comboEmploye;
    @FXML private ComboBox<Materiel> comboMateriel;
    @FXML private ComboBox<Responsable> comboResponsable;

    @FXML private TableView<Emprunt> tableEmprunts;
    @FXML private TableColumn<Emprunt, Integer> colId;
    @FXML private TableColumn<Emprunt, Integer> colEmployeId;
    @FXML private TableColumn<Emprunt, Integer> colMaterielId;
    @FXML private TableColumn<Emprunt, Integer> colResponsableId;
    @FXML private TableColumn<Emprunt, LocalDate> colDateEmprunt;
    @FXML private TableColumn<Emprunt, LocalDate> colDateRetour;

    @FXML private Label lblMessage;

    private final EmpruntService empruntService = new EmpruntServiceImpl();
    private final EmployeService employeService = new EmployeServiceImpl();
    private final MaterielService materielService = new MaterielServiceImpl();
    private final ResponsableDAO responsableDAO = new ResponsableDAOImpl();

    @FXML
    public void initialize() {
        configurerTableau();
        try {
            chargerDonnees();
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void configurerTableau() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEmployeId.setCellValueFactory(new PropertyValueFactory<>("employeId"));
        colMaterielId.setCellValueFactory(new PropertyValueFactory<>("materielId"));
        colResponsableId.setCellValueFactory(new PropertyValueFactory<>("responsableId"));
        colDateEmprunt.setCellValueFactory(new PropertyValueFactory<>("dateEmprunt"));
        colDateRetour.setCellValueFactory(new PropertyValueFactory<>("dateRetourEffective"));
    }

    private void chargerDonnees() {
        comboEmploye.getItems().setAll(employeService.listerTous());
        comboResponsable.getItems().setAll(responsableDAO.findAll());

        comboMateriel.getItems().clear();
        for (Materiel materiel : materielService.listerTous()) {
            if (materiel.isDisponible() && !MaterielServiceImpl.isEtatIndisponible(materiel.getEtat())) {
                comboMateriel.getItems().add(materiel);
            }
        }

        tableEmprunts.getItems().setAll(empruntService.listerTous());
    }

    @FXML
    private void handleEnregistrer() {
        Employe employe = comboEmploye.getValue();
        Materiel materiel = comboMateriel.getValue();
        Responsable responsable = comboResponsable.getValue();

        if (employe == null || materiel == null || responsable == null) {
            afficherErreur("Veuillez remplir tous les champs.");
            return;
        }

        try {
            boolean resultat = empruntService.emprunterMateriel(
                    employe.getId(),
                    materiel.getId(),
                    responsable.getId()
            );

            if (resultat) {
                viderFormulaire();
                chargerDonnees();
                afficherSucces("Emprunt enregistré avec succès !");
            } else {
                afficherErreur("Impossible d'enregistrer l'emprunt.");
            }
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void handleRetour() {
        Emprunt selectionne = tableEmprunts.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherErreur("Veuillez sélectionner un emprunt dans le tableau.");
            return;
        }

        try {
            if (empruntService.retournerMateriel(selectionne.getId(), LocalDate.now())) {
                chargerDonnees();
                afficherSucces("Retour enregistré avec succès !");
            } else {
                afficherErreur("Impossible d'enregistrer le retour.");
            }
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void handleActualiser() {
        try {
            chargerDonnees();
            afficherSucces("Liste actualisée.");
        } catch (RuntimeException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void goToMateriels(ActionEvent event) throws IOException {
        changerScene("/views/materiel-view.fxml", "Espace Responsable - Matériels");
    }

    @FXML
    private void goToEmprunts(ActionEvent event) throws IOException {
        changerScene("/views/emprunt-view.fxml", "Espace Responsable - Emprunts");
    }

    @FXML
    private void handleDeconnexion(ActionEvent event) throws IOException {
        changerScene("/views/login-view.fxml", "Connexion - Gestion du matériel");
    }

    private void changerScene(String fxmlPath, String titre) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = (Stage) rootPane.getScene().getWindow();
        stage.setTitle(titre);
        stage.setScene(new Scene(root));
        stage.show();
    }

    private void viderFormulaire() {
        comboEmploye.getSelectionModel().clearSelection();
        comboMateriel.getSelectionModel().clearSelection();
        comboResponsable.getSelectionModel().clearSelection();
    }

    private void afficherSucces(String message) {
        lblMessage.setStyle("-fx-text-fill: green;");
        lblMessage.setText(message);
    }

    private void afficherErreur(String message) {
        lblMessage.setStyle("-fx-text-fill: red;");
        lblMessage.setText(message);
    }
}