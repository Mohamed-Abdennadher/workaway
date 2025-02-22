package controllers.entrepriseManagement.representative;

import controllers.offreManagement.representative.AddOffreController;
import controllers.offreManagement.representative.ConsulterOffresRepresentantController;
import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import utils.UI.SceneSwitch;

import java.io.IOException;


public class RepresentantPageController {

    @FXML
    private Label labelNomEntreprise; // Ensure this is linked to FXML

    @FXML
    private Button consulterOffreButton;

    private Entreprise entreprise;
    @FXML
    private VBox representantPage;
    @FXML
    private AnchorPane rootPane;

    public void setEntrepriseDetails(Entreprise entreprise) {
        if (entreprise != null) {
            this.entreprise = entreprise;
            labelNomEntreprise.setText(entreprise.getNom_entreprise()); // ✅ Update UI
            System.out.println("✅ Entreprise set: " + entreprise.getNom_entreprise());
        } else {
            System.out.println("❌ Entreprise is NULL when setting details!");
        }
    }



    @FXML
    private void handleDetails() {
        try {
            System.out.println("✅ Opening F_B_RepresentantDetails.fxml...");

            // ✅ Ensure the correct parent container is used
            Parent parentNode = rootPane != null ? rootPane : representantPage;

            // ✅ Use SceneSwitch for a smooth transition
            RepresentantDetailsController controller = SceneSwitch.switchScene(
                    (AnchorPane) parentNode,
                    "/interfaces/entrepriseManagement/F_B_RepresentantDetails.fxml"
            );

            // ✅ Pass entreprise details if available
            if (entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
            } else {
                System.out.println("❌ Entreprise is NULL! Cannot load details.");
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("❌ Error: Could not load F_B_RepresentantDetails.fxml!");
        }
    }



    @FXML
    private void handleAddOffre() {
        try {
            System.out.println("✅ Opening F_C_AddOffre.fxml...");

            // ✅ Ensure the correct parent container (use rootPane or representantPage)
            Parent parentNode = rootPane != null ? rootPane : representantPage;

            // ✅ Switch scene within the same interface
            AddOffreController controller = SceneSwitch.switchScene(
                    (AnchorPane) parentNode,
                    "/interfaces/offreManagement/F_C_AddOffre.fxml"
            );

            // ✅ Pass entreprise details if available
            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
                System.out.println("✅ Entreprise passed to AddOffreController: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Controller or Entreprise is NULL in handleAddOffre()");
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("❌ Error: Could not load F_C_AddOffre.fxml!");
        }
    }



    @FXML
    private void handleLogout() {
        try {
            System.out.println("✅ Logging out and returning to main page...");

            // ✅ Use SceneSwitch for smoother scene transition
            SceneSwitch.switchScene(rootPane, "/interfaces/entrepriseManagement/A_MainPage.fxml");

            System.out.println("✅ Logout successful! Returned to main page.");

        } catch (IOException e) {
            System.out.println("❌ Error: Unable to load the main page!");
            e.printStackTrace();
        }
    }


    @FXML
    private void handleConsulterOffres() {
        try {
            System.out.println("✅ Opening F_D_ConsulterOffresRepresentant.fxml...");

            // ✅ Ensure the correct parent container (use rootPane or representantPage)
            Parent parentNode = rootPane != null ? rootPane : representantPage;

            // ✅ Switch scene within the same interface
            ConsulterOffresRepresentantController controller = SceneSwitch.switchScene(
                    (AnchorPane) parentNode,
                    "/interfaces/offreManagement/F_D_ConsulterOffresRepresentant.fxml"
            );

            // ✅ Pass entreprise details if available
            if (controller != null && entreprise != null) {
                controller.setEntreprise(entreprise);
                System.out.println("✅ Entreprise set in ConsulterOffresRepresentantController: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Error: Entreprise is NULL in ConsulterOffresRepresentantController");
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("❌ Error: Could not load F_D_ConsulterOffresRepresentant.fxml!");
        }
    }



}
