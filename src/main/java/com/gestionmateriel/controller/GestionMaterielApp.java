package com.gestionmateriel.controller;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class GestionMaterielApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        URL fxmlUrl = getClass().getResource("/views/emprunt-view.fxml");

        if (fxmlUrl == null) {
            throw new IllegalStateException(
                    "Fichier FXML introuvable : /views/emprunt-view.fxml"
            );
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);

        Parent root = loader.load();

        Scene scene = new Scene(root);

        stage.setTitle("Gestion des emprunts");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}