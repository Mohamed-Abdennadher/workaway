package controllers.entrepriseManagement.user;

import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.EntrepriseService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;

public class CheckEntrepriseController {

    @FXML
    private TextField idEntrepriseField;

    private EntrepriseService entrepriseService = new EntrepriseService();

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

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"));
            Parent root = loader.load();

            RepresentantPageController controller = loader.getController();
            controller.setEntrepriseDetails(entreprise);

            Stage stage = (Stage) idEntrepriseField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    @FXML
    private void handleCancel() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/A_MainPage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) idEntrepriseField.getScene().getWindow();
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
