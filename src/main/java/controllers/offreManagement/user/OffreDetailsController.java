package controllers.offreManagement.user;

import controllers.offreManagement.admin.ModifierOffreController;
import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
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


public class OffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation, labelDatePub, labelDateExp;
    @FXML
    private Label labelEntrepriseId, labelEntrepriseNom; // ✅ Add Labels for Entreprise details
    @FXML
    private Button goBackButton;

    private Offre currentOffre;
    private Entreprise currentEntreprise; // ✅ Store Entreprise details
    private OfferService offerService = new OfferService();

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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/B_A_AdminPage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) goBackButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierOffre() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/C_B_ModifierOffre.fxml"));
            Parent root = loader.load();

            ModifierOffreController controller = loader.getController();
            controller.setOffreDetails(currentOffre, this); // ✅ Passer l'offre et le contrôleur parent

            Stage newStage = new Stage();
            newStage.setScene(new Scene(root));
            newStage.setTitle("Modifier l'Offre");
            newStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }




    // Supprimer button logic
    @FXML
    private void supprimerOffre() {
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
