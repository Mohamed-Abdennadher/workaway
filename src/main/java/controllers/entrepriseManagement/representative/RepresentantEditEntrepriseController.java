package controllers.entrepriseManagement.representative;

import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.EntrepriseService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;

public class RepresentantEditEntrepriseController {

    @FXML
    private TextField nomField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField telField;
    @FXML
    private TextField secteurField;
    @FXML
    private TextField adresseField;
    @FXML
    private TextField siteWebField;
    @FXML
    private TextArea descriptionField;

    private Entreprise entreprise;
    private EntrepriseService entrepriseService = new EntrepriseService();

    // Method to set entreprise details before modification
    public void setEntrepriseDetails(Entreprise entreprise) {
        this.entreprise = entreprise;
        nomField.setText(entreprise.getNom_entreprise());
        emailField.setText(entreprise.getEmail_contact());
        telField.setText(entreprise.getTel_contact());
        secteurField.setText(entreprise.getSecteur_activite());
        adresseField.setText(entreprise.getAdresse());
        siteWebField.setText(entreprise.getSite_web());
        descriptionField.setText(entreprise.getDescription());
    }

    @FXML
    private void handleModifier() {
        // Validate input
        if (nomField.getText().isEmpty() || emailField.getText().isEmpty() || telField.getText().isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs obligatoires.", Alert.AlertType.ERROR);
            return;
        }

        // Update entreprise details
        entreprise.setNom_entreprise(nomField.getText());
        entreprise.setEmail_contact(emailField.getText());
        entreprise.setTel_contact(telField.getText());
        entreprise.setSecteur_activite(secteurField.getText());
        entreprise.setAdresse(adresseField.getText());
        entreprise.setSite_web(siteWebField.getText());
        entreprise.setDescription(descriptionField.getText());

        // Update in the database
        entrepriseService.modifier(entreprise);

        // Show success message
        showAlert("Succès", "Entreprise mise à jour avec succès !", Alert.AlertType.INFORMATION);

        // Return to details page and reload data
        returnToDetailsPage();
    }

    // ✅ Method to return to RepresentantDetails page with updated entreprise data
    private void returnToDetailsPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/F_B_RepresentantDetails.fxml"));
            Parent root = loader.load();

            RepresentantDetailsController controller = loader.getController();
            controller.setEntrepriseDetails(entrepriseService.getById(entreprise.getId_entreprise())); // ✅ Fetch fresh data

            Stage stage = (Stage) nomField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAnnuler() {
        returnToDetailsPage(); // ✅ Ensure fresh data is loaded when returning
    }


    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
