package controllers.entrepriseManagement.admin;

import controllers.offreManagement.user.OffreDetailsController;
import controllers.entrepriseManagement.user.EntrepriseDetailsController;
import controllers.offreManagement.admin.AdminConsulterOffresController;
import entities.Entreprise;
import entities.Offre;
import entities.UserSession;
import enums.Role;
import enums.Type_contrat;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import service.EntrepriseService;
import service.OfferService;
import service.UserService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;




public class AdminPageController {

    @FXML
    private VBox offreContainer, entrepriseContainer;
    @FXML
    private AnchorPane adminePage;
    @FXML
    private ComboBox<String> sortBox;
    @FXML
    private TextField searchField;

    private final EntrepriseService entrepriseService = new EntrepriseService();
    private final OfferService offerService = new OfferService();
    private List<Entreprise> allEntreprises;
    private List<Offre> allOffres;

    @FXML
    private VBox adminPage;
    @FXML
    private Button entrepriseStatButton;
    @FXML
    private Button offreStatButton;



    @FXML
    public void initialize() {
        loadEntreprises();
        loadOffres();
        loadData();
        setupFilters();
        Platform.runLater(() -> offreContainer.requestLayout());
        System.out.println("⚡ AdminPageController: Initialization complete.");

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
            Label entrepriseLabel = new Label("Nom: " + entreprise.getNom_entreprise());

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

            entrepriseBox.getChildren().addAll(entrepriseLabel, detailsButton , consulterOffresButton);
            entrepriseContainer.getChildren().add(entrepriseBox);
        }
    }

    private void loadOffres() {
        offreContainer.getChildren().clear(); // Clear UI first
        List<Offre> offres = offerService.getAll();

        if (offres.isEmpty()) {
            System.out.println("⚠ No offers found!");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        System.out.println("🟢 DEBUG: Total offres fetched: " + offres.size());

        List<HBox> offerBoxes = new ArrayList<>();

        for (Offre offre : offres) {
            System.out.println("🔍 Offre: " + offre.getTitre_offre() + " | Date Exp: " + offre.getDate_exp());

            boolean isExpired = (offre.getDate_exp() != null) && offre.getDate_exp().isBefore(now);
            String statut = isExpired ? "Expirée ❌" : "Active ✅";

            System.out.println("📢 STATUS SET: " + offre.getTitre_offre() + " -> " + statut);

            Label offreLabel = new Label("Titre: " + offre.getTitre_offre());
            Label statusLabel = new Label(statut);

            statusLabel.setStyle(isExpired ? "-fx-text-fill: red; -fx-font-weight: bold;" : "-fx-text-fill: green; -fx-font-weight: bold;");

            Button detailsButton = new Button("Détails");
            detailsButton.setOnAction(event -> {
                try {
                    openOffreDetails(offre);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            HBox offreBox = new HBox(10, offreLabel, statusLabel, detailsButton);
            offerBoxes.add(offreBox);
        }

        // ✅ Properly refresh UI
        Platform.runLater(() -> {
            offreContainer.getChildren().setAll(offerBoxes); // Ensure UI is refreshed
            offreContainer.requestLayout();
        });
    }


    private void openEntrepriseDetails(Entreprise entreprise) throws IOException {
        EntrepriseDetailsController controller = SceneSwitch.switchScene(
                (AnchorPane) adminePage.getParent(), "/interfaces/entrepriseManagement/B_B_EntrepriseDetails.fxml"
        );
        controller.setEntrepriseDetails(entreprise);
    }

    private void openOffreDetails(Offre offre) throws IOException {
        Entreprise entreprise = offre.getEntreprise();
        if (entreprise == null) {
            entreprise = entrepriseService.getById(offre.getId_entreprise());
            offre.setEntreprise(entreprise);
        }

        OffreDetailsController controller = SceneSwitch.switchScene(
                (AnchorPane) adminePage.getParent(), "/interfaces/offreManagement/B_D_OffreDetails.fxml"
        );
        controller.setOffreDetails(offre, entreprise);
    }

    @Deprecated
    private void handleConsulterOffres(Entreprise entreprise) throws IOException {
        AdminConsulterOffresController controller = SceneSwitch.switchScene((AnchorPane) adminePage.getParent(), "/interfaces/offreManagement/B_C_AdminConsulterOffres.fxml");

        controller.setEntreprise(entreprise);
        

        }

    private void updateEntrepriseList(List<Entreprise> entreprises) {
        entrepriseContainer.getChildren().clear();
        for (Entreprise entreprise : entreprises) {
            HBox entrepriseBox = new HBox(10);
            Label entrepriseLabel = new Label( "  Nom: " + entreprise.getNom_entreprise());
            Button detailsButton = new Button("Détails");

            detailsButton.setOnAction(event -> {
                try {
                    openEntrepriseDetails(entreprise);
                } catch (IOException e) {
                    showErrorDialog("Erreur lors de l'ouverture des détails de l'entreprise.");
                }
            });

            entrepriseBox.getChildren().addAll(entrepriseLabel, detailsButton);
            entrepriseContainer.getChildren().add(entrepriseBox);
        }
    }

    private void updateOffreList(List<Offre> offres) {
        offreContainer.getChildren().clear();
        for (Offre offre : offres) {
            HBox offreBox = new HBox(10);
            Label offreLabel = new Label( "  Titre: " + offre.getTitre_offre());
            Button detailsButton = new Button("Détails");

            detailsButton.setOnAction(event -> {
                try {
                    openOffreDetails(offre);
                } catch (IOException e) {
                    showErrorDialog("Erreur lors de l'ouverture des détails de l'offre.");
                }
            });

            offreBox.getChildren().addAll(offreLabel, detailsButton);
            offreContainer.getChildren().add(offreBox);
        }
    }


    private void setupFilters() {
        List<String> typeContrats = Arrays.stream(Type_contrat.values())
                .map(type -> "Type Contrat (" + type.name() + ")")
                .collect(Collectors.toList());

        sortBox.getItems().addAll(
                "Nom Entreprise (A-Z)", "Nom Entreprise (Z-A)",
                "Titre Offre (A-Z)", "Titre Offre (Z-A)",
                "Date Pub (↑)", "Date Pub (↓)",
                "Date Exp (↑)", "Date Exp (↓)",
                "Offres Actives ✅", "Offres Expirées ❌"
        );
        sortBox.getItems().addAll(typeContrats);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        sortBox.setOnAction(e -> applyFilters());
    }



    private void loadData() {
        allEntreprises = entrepriseService.getAll();
        allOffres = offerService.getAll(); // ✅ Keep all offers, including expired ones

        applyFilters();
    }

    private void applySorting(List<Entreprise> entreprises, List<Offre> offres, String sortOption) {
        LocalDateTime now = LocalDateTime.now(); // ✅ FIX: Define 'now' at the start

        if (sortOption != null) {
            switch (sortOption) {
                case "Nom Entreprise (A-Z)":
                    entreprises.sort(Comparator.comparing(Entreprise::getNom_entreprise));
                    break;
                case "Nom Entreprise (Z-A)":
                    entreprises.sort(Comparator.comparing(Entreprise::getNom_entreprise).reversed());
                    break;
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
                case "Offres Actives ✅": // ✅ Filter only active offers
                    offres = offres.stream()
                            .filter(o -> o.getDate_exp() != null && o.getDate_exp().isAfter(now))
                            .collect(Collectors.toList());
                    break;
                case "Offres Expirées ❌": // ✅ Filter only expired offers
                    offres = offres.stream()
                            .filter(o -> o.getDate_exp() != null && o.getDate_exp().isBefore(now))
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

        updateEntrepriseList(entreprises);
        updateOffreList(offres);
    }


    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase();
        String selectedSort = sortBox.getValue();


        List<Offre> filteredOffres = allOffres.stream()
                .filter(o -> {
                    Entreprise entreprise = o.getEntreprise();
                    if (entreprise == null) {
                        entreprise = entrepriseService.getById(o.getId_entreprise());
                        o.setEntreprise(entreprise);
                    }
                    return entreprise != null &&
                            (o.getTitre_offre().toLowerCase().contains(searchText) ||
                                    entreprise.getNom_entreprise().toLowerCase().contains(searchText));
                })
                .collect(Collectors.toList());


        Set<Integer> entrepriseIdsFromOffers = filteredOffres.stream()
                .map(o -> o.getEntreprise().getId_entreprise())
                .collect(Collectors.toSet());


        List<Entreprise> filteredEntreprises = allEntreprises.stream()
                .filter(e -> e.getNom_entreprise().toLowerCase().contains(searchText) ||
                        entrepriseIdsFromOffers.contains(e.getId_entreprise())) // 🔥 Ajout des entreprises liées aux offres trouvées
                .collect(Collectors.toList());


        applySorting(filteredEntreprises, filteredOffres, selectedSort);
    }


    private void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleEntrepriseStatistique() {
        System.out.println("🟢 Bouton Statistiques Entreprises cliqué !");
        try {
            SceneSwitch.switchScene(adminePage, "/interfaces/entrepriseManagement/H_A_EntrepriseStatistiques.fxml");
            System.out.println("✅ Changement de scène réussi vers EntrepriseStatistiques.fxml");
        } catch (IOException e) {
            System.out.println("❌ Erreur lors du chargement de EntrepriseStatistiques.fxml !");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleOffreStatistique() {
        System.out.println("🟢 Bouton Statistiques Offres cliqué !");
        try {
            SceneSwitch.switchScene(adminePage, "/interfaces/offreManagement/G_A_OffreStatistiques.fxml");
            System.out.println("✅ Changement de scène réussi vers OffreStatistiques.fxml");
        } catch (IOException e) {
            System.out.println("❌ Erreur lors du chargement de OffreStatistiques.fxml !");
            e.printStackTrace();
        }
    }


}
