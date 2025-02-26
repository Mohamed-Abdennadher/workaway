package controllers.entrepriseManagement.representative;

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

public class RepresentantDetailsController {

    private Entreprise entreprise;
    private EntrepriseService entrepriseService = new EntrepriseService();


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



    // Method to set entreprise details
    public void setEntrepriseDetails(Entreprise entreprise) {
        // Fetch latest entreprise details from the database
        this.entreprise = entrepriseService.getById(entreprise.getId_entreprise());

        // Update UI with fresh data
        if (this.entreprise != null) {
            labelNomEntreprise.setText("Nom: " + this.entreprise.getNom_entreprise());
            labelEmail.setText("Email: " + this.entreprise.getEmail_contact());
            labelTelephone.setText("Téléphone: " + this.entreprise.getTel_contact());
            labelSecteur.setText("Secteur: " + this.entreprise.getSecteur_activite());
            labelAdresse.setText("Adresse: " + this.entreprise.getAdresse());
            labelSiteWeb.setText("Site Web: " + this.entreprise.getSite_web());
        } else {
            showAlert("Erreur", "Entreprise introuvable après la modification.", javafx.scene.control.Alert.AlertType.ERROR);
        }
    }


    @FXML
    private void handleModifier() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/G_A_RepresentantEditEntreprise.fxml"));
            Parent root = loader.load();

            RepresentantEditEntrepriseController controller = loader.getController();
            controller.setEntrepriseDetails(entreprise); // Send entreprise details

            Stage stage = (Stage) labelNomEntreprise.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"));
            Parent root = loader.load();

            RepresentantPageController controller = loader.getController();
            controller.setEntrepriseDetails(entreprise); // ✅ Ensure entreprise data is passed back

            Stage stage = (Stage) labelNomEntreprise.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
    @FXML
    private void handleSupprimer() {
        // Show confirmation alert
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation");
        confirmAlert.setHeaderText("Suppression de l'entreprise");
        confirmAlert.setContentText("Êtes-vous sûr de vouloir supprimer cette entreprise ? Cette action est irréversible.");

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Delete the entreprise
            entrepriseService.supprimer(entreprise.getId_entreprise());

            showAlert("Succès", "Entreprise supprimée avec succès. Vous allez être redirigé vers la page principale.", Alert.AlertType.INFORMATION);

            // Redirect to the Main Page
            returnToMainPage();
        }
    }

    // ✅ Redirect user to Main Page after deletion
    private void returnToMainPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/A_MainPage.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) labelNomEntreprise.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
