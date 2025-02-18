package controllers;

import entity.Candidature;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import service.ServiceCandidature;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class ajouterCandidature {

    @FXML
    private TextField idCvField;

    @FXML
    private TextField filePathField;

    private File selectedFile;
    private final ServiceCandidature serviceCandidature = new ServiceCandidature();

    @FXML
    void chooseFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un fichier CV");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.docx", "*.txt")
        );
        selectedFile = fileChooser.showOpenDialog(new Stage());

        if (selectedFile != null) {
            filePathField.setText(selectedFile.getAbsolutePath());
        }
    }


    @FXML
    void ajouterCandidature(ActionEvent event) {
        try {
            // Ajout de la candidature (comme déjà fait)
            int idCv = Integer.parseInt(idCvField.getText());
            byte[] fileContent = Files.readAllBytes(selectedFile.toPath());
            Candidature candidature = new Candidature(idCv, fileContent);
            serviceCandidature.ajouter(candidature);
            System.out.println("Candidature ajoutée avec succès !");

            // Redirection vers afficherCandidature.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/afficherCandidature.fxml"));
            Parent root = loader.load(); // Correction : évitez les chemins absolus
            Stage stage = (Stage) idCvField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste des Candidatures");
            stage.show();

        } catch (IOException e) {
            System.out.println("Erreur lors du chargement de la page : " + e.getMessage());
        }
    }


    @FXML
    void annuler(ActionEvent event) {
        System.out.println("Ajout annulé.");
    }
}
