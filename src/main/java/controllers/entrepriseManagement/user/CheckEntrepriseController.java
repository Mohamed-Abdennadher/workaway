package controllers.entrepriseManagement.user;

import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.EntrepriseService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import utils.UI.SceneSwitch;

import java.io.IOException;

public class CheckEntrepriseController {

    @FXML
    private TextField idEntrepriseField;

    private EntrepriseService entrepriseService = new EntrepriseService();
    @FXML
    private VBox checkEntreprisePage;
    @FXML
    private AnchorPane checkEntreprisePagee;

    @FXML
    private void handleVerify() {
        // Get ID from the text field
        String idText = idEntrepriseField.getText();

        // Validate input
        if (idText.isEmpty() || !idText.matches("\\d+")) {
            showAlert("Erreur", "Veuillez entrer un ID valide.", Alert.AlertType.ERROR);
            return;
        }

        int id = Integer.parseInt(idText);
        Entreprise entreprise = entrepriseService.getById(id);

        // Check if entreprise exists
        if (entreprise != null) {
            openRepresentantPage(entreprise);  // ✅ Open the correct page
        } else {
            showAlert("Erreur", "ID entreprise introuvable.", Alert.AlertType.ERROR);
        }
    }

    private void openRepresentantPage(Entreprise entreprise) {
        try {
            System.out.println("✅ Opening F_A_RepresentantPage.fxml...");

            // ✅ Find the correct parent container dynamically
            Parent parentContainer = checkEntreprisePagee; // Ensure this is correctly assigned to your AnchorPane

            RepresentantPageController controller = SceneSwitch.switchScene(
                    (AnchorPane) parentContainer,
                    "/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"
            );

            // ✅ Pass entreprise details to the controller
            if (controller != null) {
                controller.setEntrepriseDetails(entreprise);
            } else {
                System.out.println("❌ Failed to load RepresentantPageController!");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }





    @FXML
    private void handleCancel() throws IOException {
        SceneSwitch.switchScene(checkEntreprisePagee, "/interfaces/entrepriseManagement/A_MainPage.fxml");

    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
