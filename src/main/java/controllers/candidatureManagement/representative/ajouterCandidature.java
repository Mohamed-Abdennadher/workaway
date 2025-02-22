package controllers.candidatureManagement.representative;

import entities.Candidature;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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
        if (!validateInput()) {
            return; // Stop execution if validation fails
        }

        try {
            int idCv = Integer.parseInt(idCvField.getText());
            byte[] fileContent = Files.readAllBytes(selectedFile.toPath());
            Candidature candidature = new Candidature(idCv, fileContent);
            serviceCandidature.ajouter(candidature);
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Candidature ajoutée avec succès !");

            // Redirection vers afficherCandidature.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/candidatureManagement/afficherCandidature.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) idCvField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste des Candidatures");
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement de la page : " + e.getMessage());
        }
    }

    @FXML
    void annuler(ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Annulation", "Ajout annulé.");
    }

    private boolean validateInput() {
        String idText = idCvField.getText();

        if (idText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez saisir l'ID du CV.");
            return false;
        }

        try {
            int id = Integer.parseInt(idText);
            if (id <= 0) {
                showAlert(Alert.AlertType.WARNING, "Validation", "L'ID du CV doit être un entier positif.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validation", "L'ID du CV doit être un nombre valide.");
            return false;
        }

        if (selectedFile == null) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez choisir un fichier CV.");
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
