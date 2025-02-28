package controllers.offreManagement.user;

import controllers.entrepriseManagement.admin.AdminPageController;
import controllers.offreManagement.admin.AdminConsulterOffresController;
import controllers.offreManagement.admin.ModifierOffreController;
import entities.Entreprise;
import entities.Offre;
import entities.User;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import service.OfferService;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import service.UserServise;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import utils.UI.SceneSwitch;
import java.sql.SQLException;
import java.util.stream.Collectors;


public class OffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation, labelDatePub, labelDateExp;
    @FXML
    private Label labelEntrepriseId, labelEntrepriseNom; // ✅ Add Labels for Entreprise details
    @FXML
    private Label labelNbrEmployesRequis;
    @FXML
    private VBox userListContainer; // ✅ New VBox for displaying user list
    @FXML
    private Button goBackButton;

    private Offre currentOffre;
    private Entreprise currentEntreprise; // ✅ Store Entreprise details
    private OfferService offerService = new OfferService();
    private UserServise userService = new UserServise();
    @FXML
    private Button modifierButton;
    @FXML
    private AnchorPane offreDetailsPagee;

    @FXML
    private PieChart offreUserStatsChart;
    @FXML
    private Button supprimerButton;
    @FXML
    private VBox offreDetailsPage;

    @FXML
    private VBox userApplications;

    @FXML
    public void initialize() {
        if (goBackButton == null) {
            System.out.println("goBackButton is NULL! Check FXML fx:id.");
        }
    }

    public void setOffreDetails(Offre offre, Entreprise entreprise) {
        this.currentOffre = offre;
        this.currentEntreprise = entreprise;

        LocalDateTime now = LocalDateTime.now(); // ✅ Get the current time
        boolean isExpired = (offre.getDate_exp() != null) && offre.getDate_exp().isBefore(now);

        if (offre != null) {
            labelTitre.setText("Titre: " + offre.getTitre_offre());
            labelDescription.setText("Description: " + offre.getDescription());
            labelSalaire.setText("Salaire: " + offre.getSalaire());
            labelTypeContrat.setText("Type: " + offre.getType_contrat());
            labelLocalisation.setText("Localisation: " + offre.getLocalisation());
            labelDatePub.setText("Publiée le: " + offre.getDate_pub());
            labelDateExp.setText("Expire le: " + offre.getDate_exp());
            labelNbrEmployesRequis.setText("Nombre d'employés requis: " + offre.getNbr_employes_requis());
            // ✅ Hide "Modifier" button if offer is expired
            modifierButton.setVisible(!isExpired);
        }

        if (entreprise != null) {
            labelEntrepriseNom.setText("Nom Entreprise: " + entreprise.getNom_entreprise());
        } else {
            labelEntrepriseNom.setText("Nom Entreprise: Inconnu");
        }

        loadUsersWhoJoinedOffer();// ✅ Load users when opening details
        loadOffreUserStats();
    }



    @FXML
    private void goBack() {
        try {
            System.out.println("✅ Returning to AdminPage.fxml using SceneSwitch...");

            // ✅ Use SceneSwitch to navigate back to AdminPage
            AdminPageController controller = SceneSwitch.switchScene(
                    offreDetailsPagee, "/interfaces/entrepriseManagement/B_A_AdminPage.fxml"
            );

            // ✅ Ensure entreprise is passed back correctly
            if (controller != null && currentEntreprise != null) {
                controller.setEntreprise(currentEntreprise);
                System.out.println("✅ Entreprise restored in AdminPage: " + currentEntreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Error: Entreprise is NULL when returning to AdminPage!");
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Could not return to AdminPage.fxml!");
            e.printStackTrace();
        }
    }




    @FXML
    private void modifierOffre() throws IOException {
        // ✅ Switch the scene within the same interface
        ModifierOffreController controller = SceneSwitch.switchScene(
                (AnchorPane) offreDetailsPagee.getParent(),
                "/interfaces/offreManagement/C_B_ModifierOffre.fxml"
        );

        // ✅ Ensure the offer and entreprise are passed
        if (currentOffre != null && currentEntreprise != null) {
            controller.setOffreDetails(currentOffre, currentEntreprise, this);
        } else {
            System.out.println("❌ Offre or Entreprise is NULL when modifying!");
        }
    }






    // Supprimer button logic
    @FXML
    private void supprimerOffre() throws IOException {
        if (currentOffre != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de Suppression");
            alert.setHeaderText("Supprimer l'Offre");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer cette offre ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                offerService.supprimer(currentOffre.getId_offre());
                System.out.println("Offre supprimée avec succès !");
                goBack();
            }
        }
    }
    public void refreshOffreDetails(Offre updatedOffre) {
        this.currentOffre = updatedOffre;

        labelTitre.setText("Titre: " + updatedOffre.getTitre_offre());
        labelDescription.setText("Description: " + updatedOffre.getDescription());
        labelSalaire.setText("Salaire: " + updatedOffre.getSalaire());
        labelTypeContrat.setText("Type: " + updatedOffre.getType_contrat());
        labelLocalisation.setText("Localisation: " + updatedOffre.getLocalisation());
        labelDatePub.setText("Publiée le: " + updatedOffre.getDate_pub());
        labelDateExp.setText("Expire le: " + updatedOffre.getDate_exp());
        labelNbrEmployesRequis.setText("Nombre d'employés requis: " + updatedOffre.getNbr_employes_requis());
    }

    private void loadUsersWhoJoinedOffer() {
        userApplications.getChildren().clear();
        try {
            List<User> users = userService.getUsersByOffer(currentOffre.getId_offre());
            if (users.isEmpty()) {
                userApplications.getChildren().add(new Label("Aucun utilisateur n'a rejoint cette offre."));
                return;
            }

            for (User user : users) {
                String status = userService.getApplicationStatus(user.getId(), currentOffre.getId_offre());
                HBox userBox = new HBox(10);
                userBox.setStyle("-fx-background-color: #f0e8ff; -fx-padding: 5px; -fx-border-color: #5c24a1; -fx-border-radius: 5px;");
                Label userLabel = new Label("Utilisateur: " + user.getName() + " | Statut: " + status);
                userBox.getChildren().add(userLabel);
                userApplications.getChildren().add(userBox);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading users: " + e.getMessage());
        }
    }
    private void loadOffreUserStats() {
        try {
            List<User> users = userService.getUsersByOffer(currentOffre.getId_offre());

            // ✅ Group users by their application status (en cours, refusée, passer au entretien)
            Map<String, Long> statusStats = users.stream()
                    .collect(Collectors.groupingBy(User::getStatus, Collectors.counting()));

            // ✅ Debugging: Print the retrieved data
            System.out.println("📊 Debugging User Status Counts:");
            statusStats.forEach((status, count) ->
                    System.out.println("🔹 " + status + ": " + count)
            );

            // ✅ Clear previous data and add the new statistics
            offreUserStatsChart.getData().clear();
            statusStats.forEach((status, count) ->
                    offreUserStatsChart.getData().add(new PieChart.Data(status, count))
            );

        } catch (SQLException e) {
            System.out.println("❌ Error loading offer-user stats: " + e.getMessage());
        }
    }


}
