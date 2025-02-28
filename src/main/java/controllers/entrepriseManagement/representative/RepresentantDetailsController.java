package controllers.entrepriseManagement.representative;

import entities.Entreprise;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import service.UserServise;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.Optional;

public class RepresentantDetailsController {

    private Entreprise entreprise;
    private final EntrepriseService entrepriseService = new EntrepriseService();
    private final UserServise userService = UserServise.getInstance();

    @FXML
    private Label labelNomEntreprise, labelEmail, labelTelephone, labelSecteur, labelAdresse,
            labelSiteWeb, labelDescription;

    @FXML
    private AnchorPane rootPane;
    @FXML
    private VBox representantDetailsPage;


    public void setEntrepriseDetails(Entreprise entreprise) {

        this.entreprise = entrepriseService.getById(entreprise.getId_entreprise());


        if (this.entreprise != null) {
            labelNomEntreprise.setText("Nom: " + this.entreprise.getNom_entreprise());
            labelEmail.setText("Email: " + this.entreprise.getEmail_contact());
            labelTelephone.setText("Téléphone: " + this.entreprise.getTel_contact());
            labelSecteur.setText("Secteur: " + this.entreprise.getSecteur_activite());
            labelAdresse.setText("Adresse: " + this.entreprise.getAdresse());
            labelSiteWeb.setText("Site Web: " + this.entreprise.getSite_web());
            labelDescription.setText("Description: " + this.entreprise.getDescription());
        } else {
            showAlert("Erreur", "Entreprise introuvable après la modification.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleModifier() {
        try {
            System.out.println("✅ Opening RepresentantEditEntreprise.fxml...");

            RepresentantEditEntrepriseController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/entrepriseManagement/G_A_RepresentantEditEntreprise.fxml"
            );

            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
                System.out.println("✅ Entreprise details passed: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Error: Entreprise data is NULL!");
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Unable to load RepresentantEditEntreprise.fxml!");
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            System.out.println("✅ Returning to Representant Page...");

            RepresentantPageController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"
            );

            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
                System.out.println("✅ Entreprise data passed back: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Error: Entreprise data is NULL when going back!");
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Unable to return to Representant Page!");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSupprimer() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmation");
        confirmAlert.setHeaderText("Suppression de l'entreprise");
        confirmAlert.setContentText("Êtes-vous sûr de vouloir supprimer cette entreprise ? Cette action est irréversible.");

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            User loggedInUser = UserSession.getInstance().getUser();


            entrepriseService.supprimer(entreprise.getId_entreprise());


            userService.updateUserRole(loggedInUser.getId(), Role.USER);
            loggedInUser.getRoles().clear();
            loggedInUser.getRoles().add(Role.USER);


            showAlert("Succès", "Entreprise supprimée avec succès. Vous allez être redirigé vers la page principale.", Alert.AlertType.INFORMATION);


            returnToUserOfferPage();
        }
    }

    private void returnToUserOfferPage() {
        try {
            System.out.println("✅ Redirecting to User Offer Page...");

            if (rootPane == null) {
                System.out.println("❌ Error: rootPane is NULL!");
                return;
            }

            SceneSwitch.switchScene(rootPane, "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml");

        } catch (IOException e) {
            showAlert("Erreur", "Échec du retour à la page principale.", Alert.AlertType.ERROR);
            System.out.println("❌ Error: Unable to return to User Offer Page!");
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
