package controllers.entrepriseManagement.user;

import controllers.entrepriseManagement.admin.EditEntrepriseController;
import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.EntrepriseService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.Optional;

public class EntrepriseDetailsController {

    @FXML
    private Label labelNomEntreprise;
    @FXML
    private Label labelEmail;
    @FXML
    private Label labelTelephone;
    @FXML
    private Label labelSecteur;
    @FXML
    private Label labelAdresse;
    @FXML
    private Label labelSiteWeb;
    @FXML
    private Label labelDescription;

    private Entreprise entreprise;
    private EntrepriseService entrepriseService = new EntrepriseService();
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
        labelDescription.setText("Description: " + entreprise.getDescription()); // ✅ Show Description
    }


    @FXML
    private void handleModifier() throws IOException {
        // ✅ Switch the scene in the existing interface
        EditEntrepriseController controller = SceneSwitch.switchScene(
                (AnchorPane) entrepriseDetailsPagee.getParent(),
                "/interfaces/entrepriseManagement/C_A_EditEntreprise.fxml"
        );

        // ✅ Pass the entreprise object if it exists
        if (entreprise != null) {
            controller.setEntrepriseDetails(entreprise);
        } else {
            System.out.println("❌ Entreprise object is NULL, cannot pass details.");
        }
    }




    @FXML
    private void handleSupprimer() throws IOException {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment supprimer cette entreprise ?", ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation de Suppression");
        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            entrepriseService.supprimer(entreprise.getId_entreprise());
            goBack();
        }
    }


    @FXML
    private void goBack() throws IOException {
        SceneSwitch.switchScene(entrepriseDetailsPagee, "/interfaces/entrepriseManagement/B_A_AdminPage.fxml");

    }
}