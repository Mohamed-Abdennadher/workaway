package controllers.offreManagement.admin;


import controllers.entrepriseManagement.admin.AdminPageController;
import controllers.offreManagement.user.OffreDetailsController;
import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import service.OfferService;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.List;

public class AdminConsulterOffresController {

    @FXML
    private VBox offreContainer;

    private OfferService offerService = new OfferService();
    private Entreprise entreprise;

    // ✅ Set entreprise and load offers
    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
        if (entreprise != null) {
            System.out.println("✅ Entreprise Set: " + entreprise.getNom_entreprise());
            loadOffres();  // ✅ Ensure offers are loaded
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

            Button detailsButton = new Button("Détails");
            detailsButton.setOnAction(event -> openOffreDetails(offre));

            offreBox.getChildren().addAll(offreLabel, detailsButton);
            offreContainer.getChildren().add(offreBox);
        }
    }

    // ✅ Ouvrir les détails d'une offre
    private void openOffreDetails(Offre offre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/B_D_OffreDetails.fxml"));
            Parent root = loader.load();

            OffreDetailsController controller = loader.getController();
            EntrepriseService entrepriseService = new EntrepriseService();
            Entreprise entreprise = entrepriseService.getById(offre.getId_entreprise());

            // ✅ Pass the details to the controller
            controller.setOffreDetails(offre, entreprise);

            // ✅ Get the current stage and replace the scene
            Stage currentStage = (Stage) offreContainer.getScene().getWindow();
            currentStage.setScene(new Scene(root));
            currentStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    // ✅ Return to Admin Page
    @FXML
    private void handleRetour() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/B_A_AdminPage.fxml"));
            Parent root = loader.load();

            AdminPageController controller = loader.getController();
            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
            }

            Stage stage = (Stage) offreContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
