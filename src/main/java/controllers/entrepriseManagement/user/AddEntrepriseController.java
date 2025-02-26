package controllers.entrepriseManagement.user;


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


public class AddEntrepriseController {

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

    private EntrepriseService entrepriseService = new EntrepriseService();

    @FXML
    private void handleAjouter() {
        // Validate form input
        if (nomField.getText().isEmpty() || emailField.getText().isEmpty() || telField.getText().isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs obligatoires.", Alert.AlertType.ERROR);
            return;
        }

        // Create new entreprise
        Entreprise newEntreprise = new Entreprise();
        newEntreprise.setNom_entreprise(nomField.getText());
        newEntreprise.setEmail_contact(emailField.getText());
        newEntreprise.setTel_contact(telField.getText());
        newEntreprise.setSecteur_activite(secteurField.getText());
        newEntreprise.setAdresse(adresseField.getText());
        newEntreprise.setSite_web(siteWebField.getText());
        newEntreprise.setDescription(descriptionField.getText());

        // Set id_utilisateur
        newEntreprise.setId_utilisateur(getLoggedInUserId());

        // Save entreprise to database
        entrepriseService.ajouter(newEntreprise);

        showAlert("Succès", "Entreprise ajoutée avec succès !", Alert.AlertType.INFORMATION);

        // Return to main menu
        handleAnnuler();
    }


    private int getLoggedInUserId() {
        return 1; // 🔴 Replace with actual user ID retrieval logic
    }


    @FXML
    private void handleAnnuler() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/A_MainPage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) nomField.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
