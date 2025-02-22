package controllers.entrepriseManagement.representative;

import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.regex.Pattern;

public class RepresentantEditEntrepriseController {

    @FXML
    private TextField nomField, emailField, telField, secteurField, adresseField, siteWebField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private VBox representantEditPage;
    @FXML
    private AnchorPane rootPane;

    private Entreprise entreprise;
    private EntrepriseService entrepriseService = new EntrepriseService();

    // **Regular Expressions for Validation**
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{8}$"); // Exactly 8 digits
    private static final Pattern WEBSITE_PATTERN = Pattern.compile("^(https?://)?(www\\.)?[a-zA-Z0-9-]+\\.[a-zA-Z]{2,6}(/.*)?$");

    // **Set entreprise details before modification**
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
        // ✅ Validate input fields before updating
        if (!validateInputs()) {
            return;
        }

        // ✅ Check uniqueness before updating (ignore current entreprise's data)
        if (!entreprise.getEmail_contact().equals(emailField.getText()) && entrepriseService.existsByEmail(emailField.getText())) {
            showAlert("Erreur", "Cet email existe déjà. Veuillez en choisir un autre.", Alert.AlertType.ERROR);
            return;
        }
        if (!entreprise.getTel_contact().equals(telField.getText()) && entrepriseService.existsByPhone(telField.getText())) {
            showAlert("Erreur", "Ce numéro de téléphone existe déjà. Veuillez en choisir un autre.", Alert.AlertType.ERROR);
            return;
        }
        if (!entreprise.getSite_web().equals(siteWebField.getText()) && entrepriseService.existsByWebsite(siteWebField.getText())) {
            showAlert("Erreur", "Ce site Web existe déjà. Veuillez en choisir un autre.", Alert.AlertType.ERROR);
            return;
        }

        // ✅ Update entreprise details
        entreprise.setNom_entreprise(nomField.getText());
        entreprise.setEmail_contact(emailField.getText());
        entreprise.setTel_contact(telField.getText());
        entreprise.setSecteur_activite(secteurField.getText());
        entreprise.setAdresse(adresseField.getText());
        entreprise.setSite_web(siteWebField.getText());
        entreprise.setDescription(descriptionField.getText());

        // ✅ Save the updated entreprise to the database
        entrepriseService.modifier(entreprise);

        showAlert("Succès", "Entreprise mise à jour avec succès !", Alert.AlertType.INFORMATION);

        // ✅ Return to entreprise details page
        returnToDetailsPage();
    }

    @FXML
    private void handleAnnuler() {
        try {
            System.out.println("✅ Returning to RepresentantDetails Page...");

            // ✅ Fetch the updated entreprise details
            Entreprise updatedEntreprise = entrepriseService.getById(entreprise.getId_entreprise());

            // ✅ Ensure the rootPane is correctly linked
            if (rootPane == null) {
                System.out.println("❌ Error: rootPane is NULL!");
                return;
            }

            // ✅ Switch scene and pass updated entreprise data
            RepresentantDetailsController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/entrepriseManagement/F_B_RepresentantDetails.fxml"
            );

            if (controller != null && updatedEntreprise != null) {
                controller.setEntrepriseDetails(updatedEntreprise);
                System.out.println("✅ Updated entreprise data passed: " + updatedEntreprise.getNom_entreprise());
            } else {
                showAlert("Erreur", "Impossible de charger les détails mis à jour de l'entreprise !", Alert.AlertType.ERROR);
                System.out.println("❌ Error: Updated entreprise data is NULL!");
            }

        } catch (IOException e) {
            showAlert("Erreur", "Échec du retour à la page des détails de l'entreprise.", Alert.AlertType.ERROR);
            System.out.println("❌ Error: Unable to return to RepresentantDetails Page!");
            e.printStackTrace();
        }
    }

    // ✅ Use SceneSwitch for smooth scene transition
    private void returnToDetailsPage() {
        try {
            System.out.println("✅ Returning to RepresentantDetails Page...");

            // ✅ Fetch the updated entreprise details
            Entreprise updatedEntreprise = entrepriseService.getById(entreprise.getId_entreprise());

            // ✅ Ensure the rootPane is correctly linked
            if (rootPane == null) {
                System.out.println("❌ Error: rootPane is NULL!");
                return;
            }

            // ✅ Switch scene and pass updated entreprise data
            RepresentantDetailsController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/entrepriseManagement/F_B_RepresentantDetails.fxml"
            );

            if (controller != null && updatedEntreprise != null) {
                controller.setEntrepriseDetails(updatedEntreprise);
                System.out.println("✅ Updated entreprise data passed: " + updatedEntreprise.getNom_entreprise());
            } else {
                showAlert("Erreur", "Impossible de charger les détails mis à jour de l'entreprise !", Alert.AlertType.ERROR);
                System.out.println("❌ Error: Updated entreprise data is NULL!");
            }

        } catch (IOException e) {
            showAlert("Erreur", "Échec du retour à la page des détails de l'entreprise.", Alert.AlertType.ERROR);
            System.out.println("❌ Error: Unable to return to RepresentantDetails Page!");
            e.printStackTrace();
        }
    }

    /**
     * ✅ **Validates all inputs before updating.**
     */
    private boolean validateInputs() {
        if (nomField.getText().isEmpty() || emailField.getText().isEmpty() || telField.getText().isEmpty()
                || secteurField.getText().isEmpty() || adresseField.getText().isEmpty()
                || siteWebField.getText().isEmpty() || descriptionField.getText().isEmpty()) {
            showAlert("Erreur", "Tous les champs doivent être remplis.", Alert.AlertType.ERROR);
            return false;
        }

        if (!EMAIL_PATTERN.matcher(emailField.getText()).matches()) {
            showAlert("Erreur", "Format de l'email invalide. Exemple: example@email.com", Alert.AlertType.ERROR);
            return false;
        }

        if (!PHONE_PATTERN.matcher(telField.getText()).matches()) {
            showAlert("Erreur", "Le numéro de téléphone doit contenir exactement 8 chiffres.", Alert.AlertType.ERROR);
            return false;
        }

        if (!WEBSITE_PATTERN.matcher(siteWebField.getText()).matches()) {
            showAlert("Erreur", "Format du site web invalide. Exemple: https://www.example.com", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    /**
     * ✅ Displays an alert message.
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
