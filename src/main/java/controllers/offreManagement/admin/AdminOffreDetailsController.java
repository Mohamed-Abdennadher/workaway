package controllers.offreManagement.admin;

import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.io.IOException;
import service.EntrepriseService;
import entities.Entreprise;

public class AdminOffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation, labelDatePub, labelDateExp;

    private Offre currentOffre;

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

    // ✅ Return to the previous page
    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/B_A_AdminConsulterOffres.fxml"));
            Parent root = loader.load();

            AdminConsulterOffresController controller = loader.getController();

            // Ensure the entreprise details are passed back and offers are reloaded
            if (controller != null && currentOffre != null) {
                EntrepriseService entrepriseService = new EntrepriseService();
                Entreprise entreprise = entrepriseService.getById(currentOffre.getId_entreprise());

                if (entreprise != null) {
                    controller.setEntreprise(entreprise);  // ✅ Pass entreprise details
                    controller.loadOffres();  // ✅ Reload offers
                } else {
                    System.out.println("❌ Entreprise not found when going back!");
                }
            }

            // ✅ Close the current stage
            Stage currentStage = (Stage) labelTitre.getScene().getWindow();
            currentStage.close();

            // ✅ Open the refreshed stage
            Stage newStage = new Stage();
            newStage.setScene(new Scene(root));
            newStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

