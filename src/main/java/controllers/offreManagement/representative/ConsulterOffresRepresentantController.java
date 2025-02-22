package controllers.offreManagement.representative;

import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.OfferService;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.List;

public class ConsulterOffresRepresentantController {

    @FXML
    private VBox offreContainer;

    private OfferService offerService = new OfferService();
    private Entreprise entreprise;
    @FXML
    private AnchorPane offrerep;

    // ✅ Set entreprise and load offers
    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
        if (entreprise != null) {
            System.out.println("✅ Entreprise Set: " + entreprise.getNom_entreprise());
            loadOffres();
        } else {
            System.out.println("❌ Entreprise is NULL!");
        }
    }

    // ✅ Load all offers related to the entreprise
    public void loadOffres() {
        offreContainer.getChildren().clear();
        List<Offre> offres = offerService.getByEntrepriseId(entreprise.getId_entreprise());

        if (offres.isEmpty()) {
            Label noOffresLabel = new Label("Aucune offre disponible.");
            offreContainer.getChildren().add(noOffresLabel);
            return;
        }

        for (Offre offre : offres) {
            HBox offreBox = new HBox(10);
            Label offreLabel = new Label("ID: " + offre.getId_offre() + " | Titre: " + offre.getTitre_offre());

            Button detailsButton = new Button("Details");
            detailsButton.setOnAction(event -> openOffreDetails(offre));

            offreBox.getChildren().addAll(offreLabel, detailsButton);
            offreContainer.getChildren().add(offreBox);
        }
    }

    @FXML
    private void handleRetour() {
        try {
            System.out.println("✅ Returning to RepresentantPage...");

            // ✅ Ensure rootPane is correctly initialized
            if (offrerep == null) {
                System.out.println("❌ Error: rootPane is NULL!");
                return;
            }

            // ✅ Use SceneSwitch for seamless navigation
            RepresentantPageController controller = SceneSwitch.switchScene(
                    offrerep, "/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"
            );

            // ✅ Pass entreprise details back
            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
                System.out.println("✅ Returning with Entreprise: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Error: Entreprise is NULL when returning!");
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Could not return to F_A_RepresentantPage.fxml!");
            e.printStackTrace();
        }
    }

    private void openOffreDetails(Offre offre) {
        try {
            System.out.println("✅ Opening RepresentantOffreDetails.fxml...");

            // ✅ Ensure rootPane (offrerep) is correctly initialized
            if (offrerep == null) {
                System.out.println("❌ Error: rootPane (offrerep) is NULL!");
                return;
            }

            // ✅ Use SceneSwitch for seamless scene transition
            RepresentantOffreDetailsController controller = SceneSwitch.switchScene(
                    offrerep, "/interfaces/offreManagement/G_B_RepresentantOffreDetails.fxml"
            );

            // ✅ Pass offer details
            if (controller != null && offre != null) {
                controller.setOffreDetails(offre);
                System.out.println("✅ Offer details passed: " + offre.getTitre_offre());
            } else {
                System.out.println("❌ Error: Offer data is NULL!");
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Unable to open G_B_RepresentantOffreDetails.fxml!");
            e.printStackTrace();
        }
    }

}
