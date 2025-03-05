package controllers.entrepriseManagement.user;


import controllers.entrepriseManagement.admin.EditEntrepriseController;
import controllers.entrepriseManagement.user.UserPageController;
import entities.Entreprise;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import service.UserService;
import service.WhatsAppService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;


public class UserEntrepriseDetailsController {
    @FXML
    private Label labelNomEntreprise, labelEmail, labelTelephone, labelSecteur, labelAdresse, labelSiteWeb, labelDescription;

    private Entreprise entreprise;
    private final EntrepriseService entrepriseService = new EntrepriseService();
    private final UserService userService = UserService.getInstance();

    private String previousPage;

    @FXML
    private VBox entrepriseDetailsPage;
    @FXML
    private AnchorPane entrepriseDetailsPagee;

    public void setEntrepriseDetails(Entreprise entreprise) {
        if (entreprise == null) {
            System.out.println("❌ No entreprise data received!");
            return;
        }
        this.entreprise = entreprise;
        labelNomEntreprise.setText("Nom: " + entreprise.getNom_entreprise());
        labelEmail.setText("Email: " + entreprise.getEmail_contact());
        labelTelephone.setText("Téléphone: " + entreprise.getTel_contact());
        labelSecteur.setText("Secteur: " + entreprise.getSecteur_activite());
        labelAdresse.setText("Adresse: " + entreprise.getAdresse());
        labelSiteWeb.setText("Site Web: " + entreprise.getSite_web());
        labelDescription.setText("Description: " + entreprise.getDescription());
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FXML
    private void goBack() throws IOException {
        if (previousPage != null) {
            SceneSwitch.switchScene(entrepriseDetailsPagee, previousPage); // Return to the stored page
        } else {
            SceneSwitch.switchScene(entrepriseDetailsPagee, "/interfaces/entrepriseManagement/B_A_UserPage.fxml"); // Default fallback
        }
    }


    public void setPreviousPage(String previousPage) {
        this.previousPage = previousPage;
    }

}
