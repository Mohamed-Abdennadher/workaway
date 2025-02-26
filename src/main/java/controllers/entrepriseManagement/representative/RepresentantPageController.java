package controllers.entrepriseManagement.representative;

import controllers.offreManagement.representative.AddOffreController;
import controllers.offreManagement.representative.ConsulterOffresRepresentantController;
import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;


public class RepresentantPageController {

    @FXML
    private Label labelNomEntreprise; // Ensure this is linked to FXML

    @FXML
    private Button consulterOffreButton;

    private Entreprise entreprise;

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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/F_B_RepresentantDetails.fxml"));
            Parent root = loader.load();

            RepresentantDetailsController controller = loader.getController();
            controller.setEntrepriseDetails(entreprise); // Send entreprise details

            Stage stage = (Stage) labelNomEntreprise.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddOffre() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/F_C_AddOffre.fxml"));
            Parent root = loader.load();

            // ✅ Get the controller of AddOffreController
            AddOffreController controller = loader.getController();

            // ✅ Ensure entreprise is passed correctly
            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
                System.out.println("✅ Entreprise passed to AddOffreController: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Controller or Entreprise is NULL in handleAddOffre()");
            }

            Stage stage = (Stage) labelNomEntreprise.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/A_MainPage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) labelNomEntreprise.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleConsulterOffres() {
        try {
            System.out.println("✅ Opening F_D_ConsulterOffresRepresentant.fxml...");

            // ✅ Ensure the correct file path is used
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/F_D_ConsulterOffresRepresentant.fxml"));
            Parent root = loader.load();

            ConsulterOffresRepresentantController controller = loader.getController();

            // ✅ Pass entreprise details
            if (controller != null && entreprise != null) {
                controller.setEntreprise(entreprise);
                System.out.println("✅ Entreprise set in ConsulterOffresRepresentantController: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Error: Entreprise is NULL in ConsulterOffresRepresentantController");
            }

            // ✅ Set scene
            Stage stage = (Stage) consulterOffreButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("❌ Error: Could not load F_D_ConsulterOffresRepresentant.fxml!");
        }
    }

}
