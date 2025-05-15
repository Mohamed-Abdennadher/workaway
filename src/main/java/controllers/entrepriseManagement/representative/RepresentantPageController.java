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
import service.EntrepriseService;
import utils.UI.SceneSwitch;

import java.awt.event.ActionEvent;
import java.io.IOException;


public class RepresentantPageController {

    @FXML
    private Label labelNomEntreprise;

    @FXML
    private Button consulterOffreButton, btnStatistiques;  // ✅ Added statistics button;

    private Entreprise entreprise;
    @FXML
    private VBox representantPage;
    @FXML
    private AnchorPane rootPane;

    public void setEntrepriseDetails(Entreprise entreprise) {
        if (entreprise != null) {
            this.entreprise = entreprise;

            EntrepriseService entrepriseService = new EntrepriseService();
            this.entreprise = entrepriseService.getById(entreprise.getId_entreprise());

            if (this.entreprise != null) {
                labelNomEntreprise.setText(this.entreprise.getNom_entreprise());
                System.out.println("✅ Entreprise details updated in UI: " + this.entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Entreprise introuvable!");
            }
        } else {
            System.out.println("❌ Entreprise is NULL when setting details!");
        }
    }




    @FXML
    private void handleDetails() {
        try {
            System.out.println("✅ Opening F_B_RepresentantDetails.fxml...");


            Parent parentNode = rootPane != null ? rootPane : representantPage;


            RepresentantDetailsController controller = SceneSwitch.switchScene(
                    (AnchorPane) parentNode,
                    "/interfaces/entrepriseManagement/F_B_RepresentantDetails.fxml"
            );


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

            AddOffreController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/offreManagement/F_C_AddOffre.fxml"
            );

            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
                System.out.println("✅ Entreprise details passed to AddOffreController: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Error: Entreprise or controller is NULL!");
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

            ConsulterOffresRepresentantController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/offreManagement/F_D_ConsulterOffresRepresentant.fxml"
            );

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

    @FXML
    private void handleStatistics() {
        try {
            System.out.println("📊 Opening statistics page...");

            // ✅ Set flag to true before switching
            RepresentantStatistiquesController.setFromStatisticsButton(true);

            SceneSwitch.switchScene(rootPane, "/interfaces/entrepriseManagement/representantStatistics.fxml");

        } catch (IOException e) {
            System.out.println("❌ Error: Could not load representantStatistics.fxml!");
            e.printStackTrace();
        }
    }




}
