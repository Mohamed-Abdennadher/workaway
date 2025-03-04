package controllers.entrepriseManagement.admin;

import controllers.entrepriseManagement.user.EntrepriseDetailsController;
import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import service.WhatsAppService;
import utils.UI.SceneSwitch;
import service.WhatsAppService;
import java.io.IOException;
import java.util.regex.Pattern;

public class EditEntrepriseController {

    @FXML
    private TextField nomField, emailField, telField, secteurField, adresseField, siteWebField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private VBox editEntreprisePage;
    @FXML
    private AnchorPane rootPane;

    private Entreprise entreprise;
    private EntrepriseService entrepriseService = new EntrepriseService();


    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$");
    //rivate static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{8}$"); // Exactly 8 digits
    private static final Pattern WEBSITE_PATTERN = Pattern.compile("^(https?://)?(www\\.)?[a-zA-Z0-9-]+\\.[a-zA-Z]{2,6}(/.*)?$");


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
    private void handleModifier() throws IOException {

        if (!validateInputs()) {
            return;
        }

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

        entreprise.setNom_entreprise(nomField.getText());
        entreprise.setEmail_contact(emailField.getText());
        entreprise.setTel_contact(telField.getText());
        entreprise.setSecteur_activite(secteurField.getText());
        entreprise.setAdresse(adresseField.getText());
        entreprise.setSite_web(siteWebField.getText());
        entreprise.setDescription(descriptionField.getText());

        entrepriseService.modifier(entreprise);

        // Send WhatsApp Notification
        WhatsAppService whatsAppService = new WhatsAppService();
        String message = "📢 [Mise à Jour] Votre entreprise '" + entreprise.getNom_entreprise() + "' a été mise à jour avec succès !\n"
                + "✅ Les modifications effectuées sont maintenant enregistrées.\n"
                + "🔍 Assurez-vous que toutes les informations sont correctes.\n"
                + "📞 Pour toute assistance, contactez notre support.";

        whatsAppService.sendWhatsAppMessage(entreprise.getTel_contact(), message);

        // Show success alert
        showAlert("Succès", "L'entreprise a été mise à jour avec succès !", Alert.AlertType.INFORMATION);
        handleAnnuler();
    }


    @FXML
    private void handleAnnuler() throws IOException {
        EntrepriseDetailsController controller = SceneSwitch.switchScene(
                rootPane, "/interfaces/entrepriseManagement/B_B_EntrepriseDetails.fxml"
        );


        if (entreprise != null) {
            controller.setEntrepriseDetails(entreprise);
        } else {
            System.out.println("❌ Entreprise is NULL when returning!");
        }
    }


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
        /*
        if (!PHONE_PATTERN.matcher(telField.getText()).matches()) {
            showAlert("Erreur", "Le numéro de téléphone doit contenir exactement 8 chiffres.", Alert.AlertType.ERROR);
            return false;
        }
        */
        if (!WEBSITE_PATTERN.matcher(siteWebField.getText()).matches()) {
            showAlert("Erreur", "Format du site web invalide. Exemple: https://www.example.com", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }


    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
