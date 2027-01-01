package com.gestionmateriel.controller;

import com.gestionmateriel.dao.ResponsableDAO;
import com.gestionmateriel.dao.impl.ResponsableDAOImpl;
import com.gestionmateriel.exception.BusinessException;
import com.gestionmateriel.model.Employe;
import com.gestionmateriel.model.Materiel;
import com.gestionmateriel.model.Responsable;
import com.gestionmateriel.service.EmpruntService;
import com.gestionmateriel.service.MaterielService;
import com.gestionmateriel.service.impl.EmpruntServiceImpl;
import com.gestionmateriel.service.impl.MaterielServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DemandeController {

    @FXML private Label lblBienvenue;
    @FXML private Label lblMessage;

    @FXML private TableView<Materiel> tableMaterielsDisponibles;
    @FXML private TableColumn<Materiel, Integer> colId;
    @FXML private TableColumn<Materiel, String> colReference;
    @FXML private TableColumn<Materiel, String> colDesignation;
    @FXML private TableColumn<Materiel, String> colType;
    @FXML private TableColumn<Materiel, String> colEtat;

    private final MaterielService materielService = new MaterielServiceImpl();
    private final EmpruntService empruntService = new EmpruntServiceImpl();
    private final ResponsableDAO responsableDAO = new ResponsableDAOImpl();
    private final ObservableList<Materiel> materielsDisponibles = FXCollections.observableArrayList();

    private Employe employeConnecte;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colReference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colDesignation.setCellValueFactory(new PropertyValueFactory<>("designation"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colEtat.setCellValueFactory(new PropertyValueFactory<>("etat"));

        tableMaterielsDisponibles.setItems(materielsDisponibles);
        chargerMaterielsDisponibles();
    }

    public void setEmploye(Employe employe) {
        this.employeConnecte = employe;
        lblBienvenue.setText("Bienvenue, " + employe.getNom() + " " + employe.getPrenom());
    }

    @FXML
    private void handleActualiser() {
        chargerMaterielsDisponibles();
        lblMessage.setStyle("-fx-text-fill: #2e7d32;");
        lblMessage.setText("Liste actualisée.");
    }

    @FXML
    private void handleDemander() {
        if (employeConnecte == null) {
            afficherErreur("Aucun employé connecté.");
            return;
        }

        Materiel materiel = tableMaterielsDisponibles.getSelectionModel().getSelectedItem();
        if (materiel == null) {
            afficherErreur("Veuillez sélectionner un matériel.");
            return;
        }

        try {
            List<Responsable> responsables = responsableDAO.findAll();
            if (responsables.isEmpty()) {
                afficherErreur("Aucun responsable trouvé.");
                return;
            }
            Integer responsableId = responsables.get(0).getId();

            if (empruntService.emprunterMateriel(employeConnecte.getId(), materiel.getId(), responsableId)) {
                chargerMaterielsDisponibles();
                lblMessage.setStyle("-fx-text-fill: #2e7d32;");
                lblMessage.setText("Matériel " + materiel.getReference() + " demandé avec succès !");
            } else {
                afficherErreur("Impossible d'enregistrer la demande.");
            }
        } catch (BusinessException e) {
            afficherErreur(e.getMessage());
        }
    }

    @FXML
    private void handleDeconnexion(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/views/login-view.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle("Gestion du matériel");
        stage.setScene(new Scene(root));
        stage.show();
    }

    private void chargerMaterielsDisponibles() {
        List<Materiel> tous = materielService.listerTous();
        List<Materiel> dispos = new ArrayList<>();
        for (Materiel m : tous) {
            if (m.isDisponible() && !MaterielServiceImpl.isEtatIndisponible(m.getEtat())) {
                dispos.add(m);
            }
        }
        materielsDisponibles.setAll(dispos);
    }

    private void afficherErreur(String message) {
        lblMessage.setStyle("-fx-text-fill: #c62828;");
        lblMessage.setText(message);
    }
}