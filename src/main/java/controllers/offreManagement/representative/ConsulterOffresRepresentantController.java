package controllers.offreManagement.representative;

import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import entities.Offre;
import enums.Type_contrat;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.OfferService;
import javafx.scene.layout.HBox;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ConsulterOffresRepresentantController {

    @FXML
    private VBox offreContainer;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> sortBox;
    @FXML
    private AnchorPane offrerep;

    private final OfferService offerService = new OfferService();
    private Entreprise entreprise;
    private List<Offre> allOffres;

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
        if (entreprise != null) {
            System.out.println("✅ Entreprise Set: " + entreprise.getNom_entreprise());
            loadData();
        } else {
            System.out.println("❌ Entreprise is NULL!");
        }
    }

    @FXML
    public void initialize() {
        setupFilters();
    }

    private void loadData() {
        if (entreprise == null) return;

        allOffres = offerService.getByEntrepriseId(entreprise.getId_entreprise());
        applyFilters();
    }

    private void loadOffres(List<Offre> offres) {
        offreContainer.getChildren().clear();

        if (offres.isEmpty()) {
            Label noOffresLabel = new Label("Aucune offre disponible.");
            offreContainer.getChildren().add(noOffresLabel);
            return;
        }

        LocalDateTime now = LocalDateTime.now(); // ✅ Get current time

        for (Offre offre : offres) {
            HBox offreBox = new HBox(10);

            boolean isExpired = (offre.getDate_exp() != null) && offre.getDate_exp().isBefore(now);
            String statut = isExpired ? "Expirée ❌" : "Active ✅";

            // ✅ Print Debugging Info
            System.out.println("🔍 Offre: " + offre.getTitre_offre() + " | Date Exp: " + offre.getDate_exp());
            System.out.println("📢 STATUS SET: " + offre.getTitre_offre() + " -> " + statut);

            // ✅ Labels
            Label offreLabel = new Label("Titre: " + offre.getTitre_offre() + " | Type: " + offre.getType_contrat());
            Label statusLabel = new Label(statut);

            // ✅ Apply color styling
            statusLabel.setStyle(isExpired ? "-fx-text-fill: red; -fx-font-weight: bold;" : "-fx-text-fill: green; -fx-font-weight: bold;");

            // ✅ "Détails" Button
            Button detailsButton = new Button("Détails");
            detailsButton.setOnAction(event -> openOffreDetails(offre));

            // ✅ Add elements to HBox
            offreBox.getChildren().addAll(offreLabel, statusLabel, detailsButton);
            offreContainer.getChildren().add(offreBox);
        }
    }


    private void setupFilters() {
        List<String> typeContrats = Arrays.stream(Type_contrat.values())
                .map(type -> "Type Contrat (" + type.name() + ")")
                .collect(Collectors.toList());

        sortBox.getItems().addAll(
                "Titre Offre (A-Z)", "Titre Offre (Z-A)",
                "Date Pub (↑)", "Date Pub (↓)",
                "Date Exp (↑)", "Date Exp (↓)",
                "Offres Actives ✅", "Offres Expirées ❌" // ✅ NEW SORTING OPTIONS
        );
        sortBox.getItems().addAll(typeContrats);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        sortBox.setOnAction(e -> applyFilters());
    }

    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase();
        String selectedSort = sortBox.getValue();

        List<Offre> filteredOffres = allOffres.stream()
                .filter(o -> o.getTitre_offre().toLowerCase().contains(searchText))
                .collect(Collectors.toList());

        applySorting(filteredOffres, selectedSort);
    }

    private void applySorting(List<Offre> offres, String sortOption) {
        LocalDateTime now = LocalDateTime.now(); // ✅ Get current time

        if (sortOption != null) {
            switch (sortOption) {
                case "Titre Offre (A-Z)":
                    offres.sort(Comparator.comparing(Offre::getTitre_offre));
                    break;
                case "Titre Offre (Z-A)":
                    offres.sort(Comparator.comparing(Offre::getTitre_offre).reversed());
                    break;
                case "Date Pub (↑)":
                    offres.sort(Comparator.comparing(Offre::getDate_pub));
                    break;
                case "Date Pub (↓)":
                    offres.sort(Comparator.comparing(Offre::getDate_pub).reversed());
                    break;
                case "Date Exp (↑)":
                    offres.sort(Comparator.comparing(Offre::getDate_exp));
                    break;
                case "Date Exp (↓)":
                    offres.sort(Comparator.comparing(Offre::getDate_exp).reversed());
                    break;
                case "Offres Actives ✅":
                    offres = offres.stream()
                            .filter(o -> o.getDate_exp() != null && o.getDate_exp().isAfter(now)) // ✅ Keep only active offers
                            .collect(Collectors.toList());
                    break;
                case "Offres Expirées ❌":
                    offres = offres.stream()
                            .filter(o -> o.getDate_exp() != null && o.getDate_exp().isBefore(now)) // ✅ Keep only expired offers
                            .collect(Collectors.toList());
                    break;
                default:
                    if (sortOption.startsWith("Type Contrat")) {
                        String contratType = sortOption.replace("Type Contrat (", "").replace(")", "");
                        offres = offres.stream()
                                .filter(o -> o.getType_contrat().name().equalsIgnoreCase(contratType))
                                .collect(Collectors.toList());
                    }
            }
        }
        loadOffres(offres);
    }



    @FXML
    private void handleRetour() {
        try {
            System.out.println("✅ Returning to RepresentantPage...");

            if (offrerep == null) {
                System.out.println("❌ Error: rootPane is NULL!");
                return;
            }

            RepresentantPageController controller = SceneSwitch.switchScene(
                    offrerep, "/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"
            );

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

            if (offrerep == null) {
                System.out.println("❌ Error: rootPane (offrerep) is NULL!");
                return;
            }

            RepresentantOffreDetailsController controller = SceneSwitch.switchScene(
                    offrerep, "/interfaces/offreManagement/G_B_RepresentantOffreDetails.fxml"
            );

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
