package controllers.offreManagement.representative;

import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import service.OfferService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import entities.Entreprise;
import service.EntrepriseService;
import java.io.IOException;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class RepresentantOffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation, labelDatePub, labelDateExp;

    @FXML
    private Button goBackButton;

    private Offre currentOffre;
    private OfferService offerService = new OfferService(); // Service to handle offer operations

    public void setOffreDetails(Offre offre) {
        this.currentOffre = offre;

        if (offre != null) {
            labelTitre.setText("Titre: " + offre.getTitre_offre());
            labelDescription.setText("Description: " + offre.getDescription());
            labelSalaire.setText("Salaire: " + offre.getSalaire());
            labelTypeContrat.setText("Type: " + offre.getType_contrat());
            labelLocalisation.setText("Localisation: " + offre.getLocalisation());
            labelDatePub.setText("Publiée le: " + offre.getDate_pub());
            labelDateExp.setText("Expire le: " + offre.getDate_exp());
        }
    }

    @FXML
    private void goBack() {
        try {
            System.out.println("✅ Returning to F_D_ConsulterOffresRepresentant.fxml...");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/F_D_ConsulterOffresRepresentant.fxml"));
            Parent root = loader.load();

            ConsulterOffresRepresentantController controller = loader.getController();

            // ✅ Pass entreprise details when returning
            if (controller != null && currentOffre != null) {
                EntrepriseService entrepriseService = new EntrepriseService();
                Entreprise entreprise = entrepriseService.getById(currentOffre.getId_entreprise());

                if (entreprise != null) {
                    controller.setEntreprise(entreprise);
                    System.out.println("✅ Entreprise restored in ConsulterOffresRepresentant: " + entreprise.getNom_entreprise());
                } else {
                    System.out.println("❌ Error: Entreprise not found when going back!");
                }
            }

            // ✅ Close current stage before opening the new one
            Stage currentStage = (Stage) goBackButton.getScene().getWindow();
            currentStage.setScene(new Scene(root));
            currentStage.show();

        } catch (IOException e) {
            System.out.println("❌ Error: Could not load F_D_ConsulterOffresRepresentant.fxml!");
            e.printStackTrace();
        }
    }


    @FXML
    private void modifierOffre() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/H_B_RepresentantModifierOffre.fxml"));
            Parent root = loader.load();

            RepresentantModifierOffreController controller = loader.getController();
            controller.setOffreDetails(currentOffre, this);

            Stage newStage = new Stage();
            newStage.setScene(new Scene(root));
            newStage.setTitle("Modifier l'Offre");
            newStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void supprimerOffre() {
        if (currentOffre != null) {
            // Show confirmation alert
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de Suppression");
            alert.setHeaderText("Supprimer l'Offre");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer cette offre ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Call delete method in OfferService
                offerService.supprimer(currentOffre.getId_offre());
                System.out.println("✅ Offre supprimée avec succès !");

                // ✅ Redirect back and REFRESH the offers list
                goBackAndRefresh();
            }
        }
    }
    private void goBackAndRefresh() {
        try {
            System.out.println("✅ Refreshing F_D_ConsulterOffresRepresentant.fxml...");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/F_D_ConsulterOffresRepresentant.fxml"));
            Parent root = loader.load();

            ConsulterOffresRepresentantController controller = loader.getController();

            // ✅ Pass entreprise details when returning
            if (controller != null && currentOffre != null) {
                EntrepriseService entrepriseService = new EntrepriseService();
                Entreprise entreprise = entrepriseService.getById(currentOffre.getId_entreprise());

                if (entreprise != null) {
                    controller.setEntreprise(entreprise);
                    System.out.println("✅ Entreprise restored in ConsulterOffresRepresentant: " + entreprise.getNom_entreprise());
                } else {
                    System.out.println("❌ Error: Entreprise not found after deleting offer!");
                }
            }

            // ✅ Close current stage before opening the new one
            Stage currentStage = (Stage) goBackButton.getScene().getWindow();
            currentStage.close();

            // ✅ Open the refreshed stage
            Stage newStage = new Stage();
            newStage.setScene(new Scene(root));
            newStage.show();

        } catch (IOException e) {
            System.out.println("❌ Error: Could not load F_D_ConsulterOffresRepresentant.fxml!");
            e.printStackTrace();
        }
    }


    private Entreprise getEntrepriseFromOffer() {
        if (currentOffre != null) {
            EntrepriseService entrepriseService = new EntrepriseService();
            return entrepriseService.getById(currentOffre.getId_entreprise()); // ✅ Retrieve full entreprise details
        }
        return null;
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
