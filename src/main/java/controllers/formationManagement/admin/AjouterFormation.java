package controllers.formationManagement.admin;
import entities.Formation;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import service.FormationService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class AjouterFormation {
    @javafx.fxml.FXML
    private TextArea descriptionF;
    @javafx.fxml.FXML
    private TextField maxParticipantsF;
    @javafx.fxml.FXML
    private TextField nomFormation;
    @javafx.fxml.FXML
    private DatePicker dateDebutF;
    @javafx.fxml.FXML
    private Button ValiderFormationButton;
    @javafx.fxml.FXML
    private DatePicker dateFinF;
    @javafx.fxml.FXML
    private AnchorPane AjoutFormationPage;



    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void clearFields() {
        nomFormation.clear();
        descriptionF.clear();
        dateDebutF.setValue(null);
        dateFinF.setValue(null);
        maxParticipantsF.clear();
    }


    @javafx.fxml.FXML
    public void ValiderFormationAction(ActionEvent actionEvent) throws SQLException {
        String nom = nomFormation.getText();
        String description = descriptionF.getText();
        LocalDate dateDebutValue = dateDebutF.getValue();
        LocalDate dateFinValue = dateFinF.getValue();
        int maxParticipants;

        // Validate fields
        if (nom.isEmpty() || description.isEmpty() || dateDebutValue == null || dateFinValue == null || maxParticipantsF.getText().isEmpty()) {
            showAlert("Champs manquants", "Veuillez remplir tous les champs.");
            return;
        }

        // Validate maxParticipants as an integer
        try {
            maxParticipants = Integer.parseInt(maxParticipantsF.getText());
        } catch (NumberFormatException e) {
            showAlert("Valeur incorrecte", "Le champ Max Participants doit être un nombre.");
            return;
        }

        // Create a new Formation object
        Formation formation = new Formation();
        formation.setNomFormation(nom);
        formation.setDescription(description);
        formation.setDateDebut(dateDebutValue.atStartOfDay());
        formation.setDateFin(dateFinValue.atStartOfDay());
        formation.setMaxParticipants(maxParticipants);
        formation.setCurrentParticipants(0); // Set default value for current participants

        // Save the formation using FormationService
        FormationService formationService = new FormationService();
        formationService.ajouter(formation);

        // Show success message and clear fields
        showAlert("Succès", "La formation a été ajoutée avec succès.");
        clearFields();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/formationManagement/AffichageFormations.fxml"));
            Parent root = loader.load();


            // Create a new scene
            Scene scene = new Scene(root);

            // Get the current stage
            Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();

            // Set the new scene on the current stage
            currentStage.setScene(scene);
            currentStage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
