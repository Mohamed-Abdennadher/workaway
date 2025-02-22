package controllers.entrepriseManagement.user;

import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.Optional;
import java.util.regex.Pattern;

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
    private VBox addEntreprisePage;
    @FXML
    private AnchorPane addEntreprisePagee;

    @FXML
    private void handleAjouter() throws IOException {
        // ✅ Validate input fields before submission
        if (!validateInput()) {
            return; // Stop execution if validation fails
        }

        // ✅ Check uniqueness for Email, Phone, and Website
        if (entrepriseService.existsByEmail(emailField.getText())) {
            showAlert("Erreur", "Cet email existe déjà. Veuillez en choisir un autre.", Alert.AlertType.ERROR);
            return;
        }
        if (entrepriseService.existsByPhone(telField.getText())) {
            showAlert("Erreur", "Ce numéro de téléphone existe déjà. Veuillez en choisir un autre.", Alert.AlertType.ERROR);
            return;
        }
        if (entrepriseService.existsByWebsite(siteWebField.getText())) {
            showAlert("Erreur", "Ce site Web existe déjà. Veuillez en choisir un autre.", Alert.AlertType.ERROR);
            return;
        }

        // ✅ Create new entreprise object
        Entreprise newEntreprise = new Entreprise();
        newEntreprise.setNom_entreprise(nomField.getText());
        newEntreprise.setEmail_contact(emailField.getText());
        newEntreprise.setTel_contact(telField.getText());
        newEntreprise.setSecteur_activite(secteurField.getText());
        newEntreprise.setAdresse(adresseField.getText()); // ✅ Address must not be empty
        newEntreprise.setSite_web(siteWebField.getText());
        newEntreprise.setDescription(descriptionField.getText());

        // ✅ Set id_utilisateur (replace with real user ID)
        newEntreprise.setId_utilisateur(getLoggedInUserId());

        // ✅ Save entreprise in the database
        entrepriseService.ajouter(newEntreprise);

        showAlert("Succès", "Entreprise ajoutée avec succès !", Alert.AlertType.INFORMATION);

        // ✅ Return to main menu
        handleAnnuler();
    }

    private int getLoggedInUserId() {
        return 1; // 🔴 Replace with actual user ID retrieval logic
    }

    @FXML
    private void handleAnnuler() throws IOException {
        SceneSwitch.switchScene(addEntreprisePagee, "/interfaces/entrepriseManagement/A_MainPage.fxml");
    }

    /**
     * ✅ Validates user input for all fields
     */
    private boolean validateInput() {
        String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        String phoneRegex = "^\\d{8}$"; // Exactly 8 digits
        String websiteRegex = "^(https?://)?(www\\.)?[a-zA-Z0-9-]+\\.[a-zA-Z]{2,6}(/.*)?$"; // Example: "https://www.entreprise.com"

        if (nomField.getText().isEmpty() || emailField.getText().isEmpty() || telField.getText().isEmpty() ||
                secteurField.getText().isEmpty() || adresseField.getText().isEmpty() || siteWebField.getText().isEmpty() ||
                descriptionField.getText().isEmpty()) {

            showAlert("Erreur", "Veuillez remplir **tous les champs**.", Alert.AlertType.ERROR);
            return false;
        }

        if (!Pattern.matches(emailRegex, emailField.getText())) {
            showAlert("Erreur", "Format Email invalide !\nExemple : exemple@domaine.com", Alert.AlertType.ERROR);
            return false;
        }

        if (!Pattern.matches(phoneRegex, telField.getText())) {
            showAlert("Erreur", "Le téléphone doit contenir **exactement 8 chiffres**.\nExemple : 98765432", Alert.AlertType.ERROR);
            return false;
        }

        if (!Pattern.matches(websiteRegex, siteWebField.getText())) {
            showAlert("Erreur", "Format du site Web invalide !\nExemple : https://www.entreprise.com", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    /**
     * ✅ Displays an alert message
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
