package controllers.entrepriseManagement.user;

import controllers.entrepriseManagement.admin.EditEntrepriseController;
import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import service.EntrepriseService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;
import java.util.Optional;

public class EntrepriseDetailsController {

    @FXML
    private Label labelNomEntreprise;
    @FXML
    private Label labelEmail;
    @FXML
    private Label labelTelephone;
    @FXML
    private Label labelSecteur;
    @FXML
    private Label labelAdresse;
    @FXML
    private Label labelSiteWeb;

    private Entreprise entreprise;
    private EntrepriseService entrepriseService = new EntrepriseService();

    // Method to set the entreprise details (called from AdminPageController)
    public void setEntrepriseDetails(Entreprise entreprise) {
        this.entreprise = entreprise;
        labelNomEntreprise.setText("Nom: " + entreprise.getNom_entreprise());
        labelEmail.setText("Email: " + entreprise.getEmail_contact());
        labelTelephone.setText("Téléphone: " + entreprise.getTel_contact());
        labelSecteur.setText("Secteur: " + entreprise.getSecteur_activite());
        labelAdresse.setText("Adresse: " + entreprise.getAdresse());
        labelSiteWeb.setText("Site Web: " + entreprise.getSite_web());
    }

    @FXML
    private void handleModifier() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/C_A_EditEntreprise.fxml"));
            Parent root = loader.load();

            EditEntrepriseController controller = loader.getController();
            controller.setEntrepriseDetails(entreprise); // Send entreprise data to edit page

            Stage stage = (Stage) labelNomEntreprise.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleSupprimer() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment supprimer cette entreprise ?", ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation de Suppression");
        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            entrepriseService.supprimer(entreprise.getId_entreprise());
            goBack();
        }
    }



    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/B_A_AdminPage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) labelNomEntreprise.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
