package com.gestionmateriel.controller;

import com.gestionmateriel.dao.ResponsableDAO;
import com.gestionmateriel.dao.impl.ResponsableDAOImpl;
import com.gestionmateriel.model.Employe;
import com.gestionmateriel.model.Responsable;
import com.gestionmateriel.service.EmployeService;
import com.gestionmateriel.service.impl.EmployeServiceImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class LoginController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMessage;

    private final ResponsableDAO responsableDAO = new ResponsableDAOImpl();
    private final EmployeService employeService = new EmployeServiceImpl();

    @FXML
    public void handleLogin(ActionEvent event) throws IOException {
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Veuillez remplir l'email et le mot de passe.");
            return;
        }

        List<Responsable> responsables = responsableDAO.findAll();
        for (Responsable r : responsables) {
            if (r.getEmail().equalsIgnoreCase(email) && password.equals(r.getMotDePasse())) {
                Parent root = FXMLLoader.load(getClass().getResource("/views/materiel-view.fxml"));
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setTitle("Espace Responsable - " + r.getNom());
                stage.setScene(new Scene(root));
                stage.show();
                return;
            }
        }

        List<Employe> employes = employeService.listerTous();
        for (Employe e : employes) {
            if (e.getEmail().equalsIgnoreCase(email) && password.equals(e.getMotDePasse())) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/demande-view.fxml"));
                Parent root = loader.load();

                DemandeController controller = loader.getController();
                controller.setEmploye(e);

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setTitle("Espace Employé - " + e.getNom());
                stage.setScene(new Scene(root));
                stage.show();
                return;
            }
        }

        lblMessage.setText("Email ou mot de passe incorrect.");
    }
}
