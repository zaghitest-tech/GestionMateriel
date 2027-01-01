package com.gestionmateriel.controller;

import com.gestionmateriel.dao.ResponsableDAO;
import com.gestionmateriel.dao.impl.ResponsableDAOImpl;
import com.gestionmateriel.exception.BusinessException;
import com.gestionmateriel.model.Materiel;
import com.gestionmateriel.model.Responsable;
import com.gestionmateriel.service.MaterielService;
import com.gestionmateriel.service.impl.MaterielServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;

import java.util.List;

public class MaterielController {

    @FXML private TextField txtReference;
    @FXML private VBox rootPane;
    @FXML private TextField txtDesignation;
    @FXML private TextField txtType;
    @FXML private ComboBox<String> comboEtat;
    @FXML private Button btnAjouter;

    @FXML private TextField txtRecherche;
    @FXML private Button btnRechercher;
    @FXML private Button btnActualiser;

    @FXML private TableView<Materiel> tableMateriels;
    @FXML private TableColumn<Materiel, Integer> colId;
    @FXML private TableColumn<Materiel, String> colReference;
    @FXML private TableColumn<Materiel, String> colDesignation;
    @FXML private TableColumn<Materiel, String> colType;
    @FXML private TableColumn<Materiel, String> colEtat;
    @FXML private TableColumn<Materiel, Boolean> colDisponible;

    @FXML private ComboBox<String> comboNouvelEtat;
    @FXML private Button btnChangerEtat;
    @FXML private Label lblMessage;

    private final MaterielService materielService = new MaterielServiceImpl();
    private final ResponsableDAO responsableDAO = new ResponsableDAOImpl();
    private final ObservableList<Materiel> materielsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurerTableau();
        tableMateriels.setItems(materielsList);

        tableMateriels.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                comboNouvelEtat.setValue(newVal.getEtat());
            }
        });

        chargerMateriels();
    }

    @FXML
    private void handleAjouter() {
        try {
            String reference = txtReference.getText();
            String designation = txtDesignation.getText();
            String type = txtType.getText();
            String etat = comboEtat.getValue();

            if (etat == null || etat.trim().isEmpty()) {
                afficherErreur("Veuillez choisir un état.");
                return;
            }

            List<Responsable> responsables = responsableDAO.findAll();
            if (responsables.isEmpty()) {
                afficherErreur("Aucun responsable trouvé dans la base de données.");
                return;
            }
            Integer responsableId = responsables.get(0).getId();

            Materiel materiel = new Materiel(reference, designation, type, etat, true, responsableId);
            if (materielService.ajouterMateriel(materiel)) {
                viderFormulaireAjout();
                chargerMateriels();
                afficherSucces("Matériel ajouté avec succès !");
            } else {
                afficherErreur("Impossible d'ajouter le matériel.");
            }
        } catch (BusinessException e) {
            afficherErreur(e.getMessage());
        } catch (Exception e) {
            afficherErreur("Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    @FXML
    private void handleRechercher() {
        try {
            String keyword = txtRecherche.getText();
            List<Materiel> resultats = materielService.rechercher(keyword);
            materielsList.setAll(resultats);
            afficherSucces(resultats.size() + " matériel(s) trouvé(s).");
        } catch (Exception e) {
            afficherErreur("Erreur lors de la recherche : " + e.getMessage());
        }
    }

    @FXML
    private void handleActualiser() {
        txtRecherche.clear();
        if (chargerMateriels()) {
            afficherSucces("Liste actualisée.");
        }
    }

    @FXML
    private void handleChangerEtat() {
        Materiel selectionne = tableMateriels.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherErreur("Veuillez sélectionner un matériel dans le tableau.");
            return;
        }

        String nouvelEtat = comboNouvelEtat.getValue();
        if (nouvelEtat == null || nouvelEtat.trim().isEmpty()) {
            afficherErreur("Veuillez choisir un nouvel état.");
            return;
        }

        try {
            if (materielService.changerEtat(selectionne.getId(), nouvelEtat)) {
                chargerMateriels();
                afficherSucces("État du matériel '" + selectionne.getReference() + "' modifié en " + nouvelEtat + ".");
            } else {
                afficherErreur("Impossible de modifier l'état du matériel.");
            }
        } catch (BusinessException e) {
            afficherErreur(e.getMessage());
        } catch (Exception e) {
            afficherErreur("Erreur lors du changement d'état : " + e.getMessage());
        }
    }

    private void configurerTableau() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colReference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colDesignation.setCellValueFactory(new PropertyValueFactory<>("designation"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colEtat.setCellValueFactory(new PropertyValueFactory<>("etat"));
        colDisponible.setCellValueFactory(new PropertyValueFactory<>("disponible"));

        colDisponible.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item ? "Oui" : "Non");
                }
            }
        });
    }

    private boolean chargerMateriels() {
        try {
            materielsList.setAll(materielService.listerTous());
            return true;
        } catch (Exception e) {
            afficherErreur("Connexion à la base de données impossible : vérifiez que MySQL est démarré.");
            return false;
        }
    }

    private void viderFormulaireAjout() {
        txtReference.clear();
        txtDesignation.clear();
        txtType.clear();
        comboEtat.getSelectionModel().clearSelection();
    }

    private void afficherSucces(String message) {
        lblMessage.setStyle("-fx-text-fill: #2e7d32;");
        lblMessage.setText(message);
    }

    private void afficherErreur(String message) {
        lblMessage.setStyle("-fx-text-fill: #c62828;");
        lblMessage.setText(message);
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
}
