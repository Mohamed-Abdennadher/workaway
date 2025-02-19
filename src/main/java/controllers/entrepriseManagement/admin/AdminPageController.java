package controllers.entrepriseManagement.admin;

import controllers.offreManagement.user.OffreDetailsController;
import controllers.entrepriseManagement.user.EntrepriseDetailsController;
import controllers.offreManagement.admin.AdminConsulterOffresController;
import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import service.EntrepriseService;
import service.OfferService;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


import java.io.IOException;
import java.util.List;

public class AdminPageController {


    @FXML
    private VBox offreContainer;
    @FXML
    private VBox entrepriseContainer; // ✅ Must be declared to reference FXML element


    private EntrepriseService entrepriseService = new EntrepriseService();
    private OfferService offerService = new OfferService();



    @FXML
    public void initialize() {
        loadEntreprises();
        loadOffres();
    }

    private void loadEntreprises() {
        entrepriseContainer.getChildren().clear();
        List<Entreprise> entreprises = entrepriseService.getAll();

        for (Entreprise entreprise : entreprises) {
            HBox entrepriseBox = new HBox(10);
            Label entrepriseLabel = new Label("ID: " + entreprise.getId_entreprise() + " | Nom: " + entreprise.getNom_entreprise());

            Button detailsButton = new Button("Détails");
            detailsButton.setOnAction(event -> openEntrepriseDetails(entreprise));

            Button consulterOffresButton = new Button("Consulter Offres"); // ✅ New button
            consulterOffresButton.setOnAction(event -> handleConsulterOffres(entreprise)); // ✅ Open new page

            entrepriseBox.getChildren().addAll(entrepriseLabel, detailsButton, consulterOffresButton);
            entrepriseContainer.getChildren().add(entrepriseBox);
        }
    }




    // ✅ Fixed offres list loading method
    private void loadOffres() {
        offreContainer.getChildren().clear();
        List<Offre> offres = offerService.getAll();

        for (Offre offre : offres) {
            HBox offreBox = new HBox(10);
            Label offreLabel = new Label("ID: " + offre.getId_offre() + " | Titre: " + offre.getTitre_offre());
            Button detailsButton = new Button("Details");

            detailsButton.setOnAction(event -> openOffreDetails(offre));

            offreBox.getChildren().addAll(offreLabel, detailsButton);
            offreContainer.getChildren().add(offreBox);
        }
    }





    // ✅ Fixed method to open entreprise details
    private void openEntrepriseDetails(Entreprise entreprise) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/B_B_EntrepriseDetails.fxml"));
            Parent root = loader.load();

            // Get controller and pass entreprise details
            EntrepriseDetailsController controller = loader.getController();
            controller.setEntrepriseDetails(entreprise);

            // Get the current stage
            Stage stage = (Stage) entrepriseContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    // ✅ Fixed method to open offre details
    // ✅ Remplacer la scène actuelle avec les détails de l’offre
    private void openOffreDetails(Offre offre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/B_D_OffreDetails.fxml"));
            Parent root = loader.load();

            OffreDetailsController controller = loader.getController();
            EntrepriseService entrepriseService = new EntrepriseService();
            Entreprise entreprise = entrepriseService.getById(offre.getId_entreprise());

            controller.setOffreDetails(offre, entreprise);

            // ✅ Remplacer la scène actuelle
            Stage stage = (Stage) offreContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }




    // ✅ Fixed goBack method
    @FXML
    private void goBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/A_MainPage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) entrepriseContainer.getScene().getWindow(); // ✅ Fixed variable name
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleConsulterOffres(Entreprise entreprise) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/B_C_AdminConsulterOffres.fxml"));
            Parent root = loader.load();

            AdminConsulterOffresController controller = loader.getController();
            controller.setEntreprise(entreprise); // ✅ Pass entreprise details

            Stage stage = (Stage) entrepriseContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("❌ Error: Could not load B_C_AdminConsulterOffres.fxml!");
        }
    }

    public void setEntrepriseDetails(Entreprise entreprise) {
        System.out.println("✅ Setting entreprise details in Admin Page: " + entreprise.getNom_entreprise());
        // If you have a label or text field to display entreprise name, update it here
    }


}
