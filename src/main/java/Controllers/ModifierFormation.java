package Controllers;

import entities.Formation;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import service.FormationService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class ModifierFormation {

    @javafx.fxml.FXML
    private DatePicker dateFinF_Modfier;
    @javafx.fxml.FXML
    private DatePicker dateDebutF_Modifier;
    @javafx.fxml.FXML
    private TextField nomFormation_Modifier;
    @javafx.fxml.FXML
    private Button ModifierFormationButton;
    @javafx.fxml.FXML
    private TextArea descriptionF_Modifier;
    @javafx.fxml.FXML
    private TextField maxParticipantsF_Modifier;

    private Formation currentFormation;

    public void setFormationData(Formation selectedFormation) {
        this.currentFormation = selectedFormation;

        // Fill the fields with the selected formation's data
        nomFormation_Modifier.setText(selectedFormation.getNomFormation());
        descriptionF_Modifier.setText(selectedFormation.getDescription());
        dateDebutF_Modifier.setValue(selectedFormation.getDateDebut().toLocalDate());
        dateFinF_Modfier.setValue(selectedFormation.getDateFin().toLocalDate());
        maxParticipantsF_Modifier.setText(String.valueOf(selectedFormation.getMaxParticipants()));
    }

    @javafx.fxml.FXML
    public void ValiderFormationAction(ActionEvent actionEvent) throws SQLException {
        // Validate fields
        String nom = nomFormation_Modifier.getText();
        String desc = descriptionF_Modifier.getText();
        LocalDate dateDebut = dateDebutF_Modifier.getValue();
        LocalDate dateFin = dateFinF_Modfier.getValue();
        int maxPart;

        if (nom.isEmpty() || desc.isEmpty() || dateDebut == null || dateFin == null || maxParticipantsF_Modifier.getText().isEmpty()) {
            showAlert("Champs manquants", "Veuillez remplir tous les champs.");
            return;
        }

        try {
            maxPart = Integer.parseInt(maxParticipantsF_Modifier.getText());
        } catch (NumberFormatException e) {
            showAlert("Valeur incorrecte", "Le champ Max Participants doit être un nombre.");
            return;
        }

        // Update currentFormation with new data
        currentFormation.setNomFormation(nom);
        currentFormation.setDescription(desc);
        currentFormation.setDateDebut(dateDebut.atStartOfDay());
        currentFormation.setDateFin(dateFin.atStartOfDay());
        currentFormation.setMaxParticipants(maxPart);

        // Save updated formation to the database
        FormationService formationService = new FormationService();
        formationService.modifier(currentFormation);

        showAlert("Succès", "La formation a été modifiée avec succès.");

        // Retour à la page d'affichage
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AffichageFormations.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            currentStage.setScene(scene);
            currentStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de changer de page.");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
