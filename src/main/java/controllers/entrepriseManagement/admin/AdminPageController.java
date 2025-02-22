package controllers.entrepriseManagement.admin;

import controllers.offreManagement.user.OffreDetailsController;
import controllers.entrepriseManagement.user.EntrepriseDetailsController;
import controllers.offreManagement.admin.AdminConsulterOffresController;
import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import org.springframework.beans.factory.annotation.Autowired;
import service.EntrepriseService;
import service.OfferService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.List;

public class AdminPageController {

    @FXML
    private VBox offreContainer;

    @FXML
    private VBox entrepriseContainer;

    @FXML
    private VBox adminPage;

    @FXML
    private AnchorPane adminePage;

    private final EntrepriseService entrepriseService = new EntrepriseService();
    private final OfferService offerService = new OfferService();

    @FXML
    private EntrepriseService EntrepriseService;

    @FXML
    public void initialize() {
        loadEntreprises();
        loadOffres();
    }
    public void setEntreprise(Entreprise entreprise) {
        if (entreprise != null) {
            System.out.println("✅ Entreprise set in AdminPage: " + entreprise.getNom_entreprise());
        } else {
            System.out.println("❌ Error: Entreprise is NULL in AdminPage!");
        }
    }



    private void loadEntreprises() {
        entrepriseContainer.getChildren().clear();
        List<Entreprise> entreprises = entrepriseService.getAll();

        for (Entreprise entreprise : entreprises) {
            HBox entrepriseBox = new HBox(10);
            Label entrepriseLabel = new Label("ID: " + entreprise.getId_entreprise() + " | Nom: " + entreprise.getNom_entreprise());

            Button detailsButton = new Button("Détails");
            detailsButton.setOnAction(event -> {
                try {
                    openEntrepriseDetails(entreprise);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            Button consulterOffresButton = new Button("Consulter Offres");
            consulterOffresButton.setOnAction(event -> {
                try {
                    handleConsulterOffres(entreprise);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            entrepriseBox.getChildren().addAll(entrepriseLabel, detailsButton, consulterOffresButton);
            entrepriseContainer.getChildren().add(entrepriseBox);
        }
    }

    private void loadOffres() {
        offreContainer.getChildren().clear();
        List<Offre> offres = offerService.getAll();

        for (Offre offre : offres ) {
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

    private void openEntrepriseDetails(Entreprise entreprise) throws IOException {
        EntrepriseDetailsController controller = SceneSwitch.switchScene((AnchorPane) adminePage.getParent(), "/interfaces/entrepriseManagement/B_B_EntrepriseDetails.fxml");
        controller.setEntrepriseDetails(entreprise);
    }


    private void openOffreDetails(Offre offre) throws IOException {
        Entreprise entreprise = offre.getEntreprise();

        // Fetch Entreprise manually if null
        if (entreprise == null) {
            entreprise = entrepriseService.getById(offre.getId_entreprise());
            offre.setEntreprise(entreprise); // Set the entreprise in the Offre object
        }

        OffreDetailsController controller = SceneSwitch.switchScene(
                (AnchorPane) adminePage.getParent(), "/interfaces/offreManagement/B_D_OffreDetails.fxml");

        controller.setOffreDetails(offre, entreprise);
    }

    @Deprecated
    private void handleConsulterOffres(Entreprise entreprise) throws IOException {
        AdminConsulterOffresController controller = SceneSwitch.switchScene((AnchorPane) adminePage.getParent(), "/interfaces/offreManagement/B_C_AdminConsulterOffres.fxml");

        controller.setEntreprise(entreprise);
        

        }

}
