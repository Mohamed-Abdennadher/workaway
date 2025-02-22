package controllers.offreManagement.user;

import controllers.entrepriseManagement.admin.AdminPageController;
import controllers.offreManagement.admin.AdminConsulterOffresController;
import controllers.offreManagement.admin.ModifierOffreController;
import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.OfferService;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import utils.UI.SceneSwitch;


public class OffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation, labelDatePub, labelDateExp;
    @FXML
    private Label labelEntrepriseId, labelEntrepriseNom; // ✅ Add Labels for Entreprise details
    @FXML
    private Label labelNbrEmployesRequis;
    @FXML
    private Button goBackButton;

    private Offre currentOffre;
    private Entreprise currentEntreprise; // ✅ Store Entreprise details
    private OfferService offerService = new OfferService();
    @FXML
    private Button modifierButton;
    @FXML
    private AnchorPane offreDetailsPagee;
    @FXML
    private Button supprimerButton;
    @FXML
    private VBox offreDetailsPage;

    @FXML
    public void initialize() {
        if (goBackButton == null) {
            System.out.println("goBackButton is NULL! Check FXML fx:id.");
        }
    }

    // ✅ Updated method to accept both Offre & Entreprise
    public void setOffreDetails(Offre offre, Entreprise entreprise) {
        this.currentOffre = offre;
        this.currentEntreprise = entreprise;

        if (offre != null) {
            labelTitre.setText("Titre: " + offre.getTitre_offre());
            labelDescription.setText("Description: " + offre.getDescription());
            labelSalaire.setText("Salaire: " + offre.getSalaire());
            labelTypeContrat.setText("Type: " + offre.getType_contrat());
            labelLocalisation.setText("Localisation: " + offre.getLocalisation());
            labelDatePub.setText("Publiée le: " + offre.getDate_pub());
            labelDateExp.setText("Expire le: " + offre.getDate_exp());
            labelNbrEmployesRequis.setText("Nombre d'employés requis: " + offre.getNbr_employes_requis()); // ✅ Show nbr_employes_requis
        }

        // ✅ Display Entreprise details
        if (entreprise != null) {
            labelEntrepriseId.setText("ID Entreprise: " + entreprise.getId_entreprise());
            labelEntrepriseNom.setText("Nom Entreprise: " + entreprise.getNom_entreprise());
        } else {
            labelEntrepriseId.setText("ID Entreprise: Non trouvé");
            labelEntrepriseNom.setText("Nom Entreprise: Inconnu");
        }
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
    }

}
