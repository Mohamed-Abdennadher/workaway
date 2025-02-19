package controllers.offreManagement.representative;

import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import service.OfferService;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.List;

public class ConsulterOffresRepresentantController {

    @FXML
    private VBox offreContainer;

    private OfferService offerService = new OfferService();
    private Entreprise entreprise;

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

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"));
            Parent root = loader.load();

            RepresentantPageController controller = loader.getController();

            // ✅ Ensure entreprise is correctly passed back
            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
                System.out.println("✅ Returning with Entreprise: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Entreprise is NULL when returning!");
            }

            // ✅ Close current window before opening the new one
            Stage currentStage = (Stage) offreContainer.getScene().getWindow();
            currentStage.setScene(new Scene(root));
            currentStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("❌ Error: Could not return to F_A_RepresentantPage.fxml!");
        }
    }




    private void openOffreDetails(Offre offre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/G_B_RepresentantOffreDetails.fxml"));
            Parent root = loader.load();

            RepresentantOffreDetailsController controller = loader.getController();
            controller.setOffreDetails(offre);

            Stage stage = (Stage) offreContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
