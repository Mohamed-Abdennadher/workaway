package controllers.offreManagement.user;

import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import service.EntrepriseService;
import service.OfferService;

import java.io.IOException;
import java.util.List;

public class UtilisateurOffresController {

    @FXML
    private VBox offreContainer;

    private OfferService offerService = new OfferService();
    private EntrepriseService entrepriseService = new EntrepriseService();

    @FXML
    public void initialize() {
        loadOffres();
    }

    private void loadOffres() {
        offreContainer.getChildren().clear();
        List<Offre> offres = offerService.getAll();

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

    private void openOffreDetails(Offre offre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/I_B_UtilisateurOffreDetails.fxml"));
            Parent root = loader.load();

            UtilisateurOffreDetailsController controller = loader.getController();
            Entreprise entreprise = entrepriseService.getById(offre.getId_entreprise());
            controller.setOffreDetails(offre, entreprise);

            Stage stage = (Stage) offreContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/A_MainPage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) offreContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
