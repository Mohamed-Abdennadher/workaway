package controllers.offreManagement.admin;


import controllers.entrepriseManagement.admin.AdminPageController;
import controllers.offreManagement.user.OffreDetailsController;
import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import service.OfferService;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import utils.UI.SceneSwitch;
import service.EntrepriseService;

import java.io.IOException;
import java.util.List;

public class AdminConsulterOffresController {

    @FXML
    private VBox offreContainer;
    private EntrepriseService entrepriseService = new EntrepriseService();

    private OfferService offerService = new OfferService();
    private Entreprise entreprise;
    @FXML
    private AnchorPane offfre;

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
            detailsButton.setOnAction(event -> {
                try {
                    openOffreDetails(offre);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            offreBox.getChildren().addAll(offreLabel, detailsButton);
            offreContainer.getChildren().add(offreBox);
        }
    }

    private void openOffreDetails(Offre offre) throws IOException {
        Entreprise entreprise = offre.getEntreprise();

        // Fetch Entreprise manually if null
        if (entreprise == null) {
            entreprise = entrepriseService.getById(offre.getId_entreprise());
            offre.setEntreprise(entreprise); // Set the entreprise in the Offre object
        }

        OffreDetailsController controller = SceneSwitch.switchScene(
                (AnchorPane) offfre.getParent(), "/interfaces/offreManagement/B_D_OffreDetails.fxml");

        controller.setOffreDetails(offre, entreprise);
    }


    // ✅ Return to Admin Page
    @FXML
    private void handleRetour() throws IOException {
        SceneSwitch.switchScene(offfre, "/interfaces/entrepriseManagement/B_A_AdminPage.fxml");
    }

}
