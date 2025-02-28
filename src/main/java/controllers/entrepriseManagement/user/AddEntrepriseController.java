package controllers.entrepriseManagement.user;

import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import utils.UI.SceneSwitch;
import service.UserServise;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Set;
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

    private final EntrepriseService entrepriseService = new EntrepriseService();
    @FXML
    private VBox addEntreprisePage;
    @FXML
    private AnchorPane addEntreprisePagee;
    private final UserServise userServise = UserServise.getInstance();



    @FXML
    private void handleAjouter() throws IOException {
        // ✅ Validate inputs before proceeding
        if (!validateInput()) {
            return; // Stop execution if validation fails
        }

        User loggedInUser = UserSession.getInstance().getUser();
        UserServise userService = UserServise.getInstance();

        Set<Role> updatedRoles;
        try {
            updatedRoles = userService.getRolesByUserId(loggedInUser.getId());
            loggedInUser.setRoles(updatedRoles);
            System.out.println("✅ User roles after refresh: " + updatedRoles);
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de récupérer les rôles utilisateur.", Alert.AlertType.ERROR);
            return;
        }

        if (updatedRoles.contains(Role.REPRESENTATIVE)) {
            System.out.println("❌ ERROR: User should be USER but still has REPRESENTATIVE role!");
            showAlert("Accès refusé", "Vous êtes déjà représentant d'une entreprise.", Alert.AlertType.ERROR);
            return;
        }

        Entreprise newEntreprise = new Entreprise();
        newEntreprise.setNom_entreprise(nomField.getText());
        newEntreprise.setEmail_contact(emailField.getText());
        newEntreprise.setTel_contact(telField.getText());
        newEntreprise.setSecteur_activite(secteurField.getText());
        newEntreprise.setAdresse(adresseField.getText());
        newEntreprise.setSite_web(siteWebField.getText());
        newEntreprise.setDescription(descriptionField.getText());
        newEntreprise.setId_user(loggedInUser.getId());

        entrepriseService.ajouter(newEntreprise);

        if (userService.updateUserRole(loggedInUser.getId(), Role.REPRESENTATIVE)) {
            loggedInUser = UserSession.getInstance().getUser();
            System.out.println("✅ Role updated to REPRESENTATIVE.");
        } else {
            showAlert("Erreur", "Impossible de mettre à jour votre rôle.", Alert.AlertType.ERROR);
            return;
        }

        showAlert("Mise à jour", "Vous êtes maintenant représentant d'une entreprise.", Alert.AlertType.INFORMATION);

        RepresentantPageController controller = SceneSwitch.switchScene(
                addEntreprisePagee, "/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"
        );

        if (controller != null) {
            controller.setEntrepriseDetails(newEntreprise);
        }
    }


    @FXML
    private void handleAnnuler() throws IOException {

        SceneSwitch.switchScene(addEntreprisePagee, "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml");
    }

    private boolean validateInput() {
        String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        String phoneRegex = "^\\d{8}$"; // Exactly 8 digits
        String websiteRegex = "^(https?://)?(www\\.)?[a-zA-Z0-9-]+\\.[a-zA-Z]{2,6}(/.*)?$";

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


    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
