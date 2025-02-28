package controllers.offreManagement.user;

import entities.Entreprise;
import entities.Offre;
import entities.User;
import entities.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import service.EntrepriseService;
import service.OfferService;
import utils.UI.SceneSwitch;
import service.UserServise;

import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import javafx.scene.control.TextField;

public class UtilisateurOffresController {

    @FXML
    private VBox offreContainer , userAppliedOffresContainer;;

    private final OfferService offerService = new OfferService();
    private final EntrepriseService entrepriseService = new EntrepriseService();
    private final UserServise userService = new UserServise();

    private final User loggedInUser = UserSession.getInstance().getUser();
    @FXML
    private AnchorPane useroffre;
    @FXML
    private Button addEntrepriseBTN;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> sortBox;

    @FXML
    public void initialize() {
        loadUserApplications();
        loadOffres();
        setupSearchAndSort();
    }

    private void loadOffres() {
        offreContainer.getChildren().clear();
        List<Offre> offres = offerService.getAll();
        LocalDateTime now = LocalDateTime.now(); // ✅ Get current time

        if (offres.isEmpty()) {
            Label noOffresLabel = new Label("Aucune offre disponible.");
            offreContainer.getChildren().add(noOffresLabel);
            return;
        }

        // ✅ Apply search filter
        String searchText = searchField.getText().toLowerCase();
        offres = offres.stream()
                .filter(offre -> offre.getTitre_offre().toLowerCase().contains(searchText))
                .collect(Collectors.toList());

        for (Offre offre : offres) {
            if (offre.getDate_exp().isBefore(now)) {
                continue;
            }

            HBox offreBox = new HBox(10);
            Label offreLabel = new Label("  Titre: " + offre.getTitre_offre());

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

        if (entreprise == null) {
            entreprise = entrepriseService.getById(offre.getId_entreprise());
            offre.setEntreprise(entreprise);
        }

        AnchorPane parentPane = (useroffre instanceof AnchorPane) ? useroffre : (AnchorPane) useroffre.getParent();

        UtilisateurOffreDetailsController controller = SceneSwitch.switchScene(
                parentPane, "/interfaces/offreManagement/I_B_UtilisateurOffreDetails.fxml"
        );

        if (controller != null) {
            controller.setOffreDetails(offre, entreprise);
        } else {
            System.out.println("❌ Failed to load UtilisateurOffreDetailsController!");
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

    @FXML
    public void onAddEntrepriseClick(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene((AnchorPane) useroffre.getParent(), "/interfaces/entrepriseManagement/D_AddEntreprise.fxml");
    }


    private void loadUserApplications() {
        userAppliedOffresContainer.getChildren().clear();
        LocalDateTime now = LocalDateTime.now();

        try {
            List<Offre> offres = offerService.getOffersByUser(loggedInUser.getId());

            if (offres.isEmpty()) {
                Label noOffresLabel = new Label("Vous n'avez postulé à aucune offre.");
                userAppliedOffresContainer.getChildren().add(noOffresLabel);
                return;
            }

            // ✅ Apply search filter
            String searchText = searchField.getText().toLowerCase();
            offres = offres.stream()
                    .filter(offre -> offre.getTitre_offre().toLowerCase().contains(searchText))
                    .collect(Collectors.toList());

            // ✅ Apply sorting filter based on status
            String selectedSort = sortBox.getValue();
            if (selectedSort != null) {
                offres = offres.stream()
                        .filter(offre -> {
                            try {
                                return userService.getApplicationStatus(loggedInUser.getId(), offre.getId_offre()).equals(selectedSort);
                            } catch (SQLException e) {
                                System.out.println("❌ Error fetching status: " + e.getMessage());
                                return false;
                            }
                        })
                        .collect(Collectors.toList());
            }

            for (Offre offre : offres) {
                if (offre.getDate_exp().isBefore(now)) {
                    continue;
                }

                String status = userService.getApplicationStatus(loggedInUser.getId(), offre.getId_offre());

                HBox offreBox = new HBox(10);
                Label offreLabel = new Label(  " Titre: " + offre.getTitre_offre() + " | Statut: " + status);

                Button detailsButton = new Button("Détails");
                detailsButton.setOnAction(event -> {
                    try {
                        openOffreDetails(offre);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });

                offreBox.getChildren().addAll(offreLabel, detailsButton);
                userAppliedOffresContainer.getChildren().add(offreBox);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading user applications: " + e.getMessage());
        }
    }
    private void setupSearchAndSort() {
        // ✅ Add sorting options
        sortBox.getItems().addAll("En cours", "Passer au Entretien", "Refusé");

        // ✅ Add listener for search functionality
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            loadOffres();
            loadUserApplications();
        });

        // ✅ Add listener for sorting applied offers
        sortBox.setOnAction(event -> loadUserApplications());
    }
}
