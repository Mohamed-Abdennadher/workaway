package controllers.entrepriseManagement.user;

import controllers.entrepriseManagement.admin.EditEntrepriseController;
import entities.Entreprise;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.EntrepriseService;
import service.UserService;
import service.WhatsAppService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EntrepriseDetailsController {

    @FXML
    private Label labelNomEntreprise, labelEmail, labelTelephone, labelSecteur, labelAdresse, labelSiteWeb, labelDescription;
    User user = UserSession.getInstance().getUser();
    private Entreprise entreprise;
    private final EntrepriseService entrepriseService = new EntrepriseService();
    private final UserService userService = UserService.getInstance();

    @FXML
    private VBox entrepriseDetailsPage;
    @FXML
    private AnchorPane entrepriseDetailsPagee;
    @FXML
    private Button followBTN;
    @FXML
    private Button unfollowBTN;

    public void setEntrepriseDetails(Entreprise entreprise) {
        if (entreprise == null) {
            System.out.println("❌ No entreprise data received!");
            return;
        }
        this.entreprise = entreprise;
        labelNomEntreprise.setText("Nom: " + entreprise.getNom_entreprise());
        labelEmail.setText("Email: " + entreprise.getEmail_contact());
        labelTelephone.setText("Téléphone: " + entreprise.getTel_contact());
        labelSecteur.setText("Secteur: " + entreprise.getSecteur_activite());
        labelAdresse.setText("Adresse: " + entreprise.getAdresse());
        labelSiteWeb.setText("Site Web: " + entreprise.getSite_web());
        labelDescription.setText("Description: " + entreprise.getDescription());
        if (user.getRoles().contains(Role.USER)) {
            System.out.println(user.getFollowing());
            if (user.getFollowing().stream().anyMatch(e -> e.getId_entreprise() == entreprise.getId_entreprise())) {
                followBTN.setVisible(false);
                unfollowBTN.setVisible(true);
            } else {
                followBTN.setVisible(true);
                unfollowBTN.setVisible(false);
            }
        }else {
            followBTN.setVisible(false);
            unfollowBTN.setVisible(false);
        }
    }

    @FXML
    private void handleModifier() throws IOException {

        EditEntrepriseController controller = SceneSwitch.switchScene(
                (AnchorPane) entrepriseDetailsPagee.getParent(),
                "/interfaces/entrepriseManagement/C_A_EditEntreprise.fxml"
        );


        if (entreprise != null) {
            controller.setEntrepriseDetails(entreprise);
        } else {
            System.out.println("❌ Entreprise object is NULL, cannot pass details.");
        }
    }

    @FXML
    private void handleSupprimer() throws IOException, SQLException {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "⚠️ Voulez-vous vraiment supprimer cette entreprise ? Cette action est irréversible.",
                ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation de Suppression");
        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            String representantId = entreprise.getId_user();
            UserService userService = UserService.getInstance();

            if (representantId != null) {
                // Update the role of the representative to a normal user
                boolean roleUpdated = userService.updateUserRole(representantId, Role.USER);
                System.out.println("✅ Role change DB update result: " + roleUpdated);

                User updatedUser = UserSession.getInstance().getUser();
                System.out.println("✅ Session Updated: " + updatedUser.getRoles());

                if (!updatedUser.getRoles().contains(Role.REPRESENTATIVE)) {
                    System.out.println("✅ Role correctly removed from user.");
                } else {
                    System.out.println("❌ ERROR: User still has REPRESENTATIVE role!");
                    showAlert("Erreur", "Problème lors de la suppression du rôle.", Alert.AlertType.ERROR);
                    return;
                }
            } else {
                System.out.println("❌ Aucun représentant trouvé pour cette entreprise.");
            }

            // Delete the company
            entrepriseService.supprimer(entreprise.getId_entreprise());
            System.out.println("✅ Entreprise supprimée avec succès !");

            // Send WhatsApp notification
            WhatsAppService whatsAppService = new WhatsAppService();
            String message = "⚠️ [Suppression] Votre entreprise '" + entreprise.getNom_entreprise() + "' a été supprimée.\n"
                    + "❌ Motif : Cette suppression a été effectuée pour non-respect de nos politiques.\n"
                    + "📌 Si vous pensez qu'il s'agit d'une erreur, veuillez contacter notre support.";

            whatsAppService.sendWhatsAppMessage(entreprise.getTel_contact(), message);

            // Display success alert
            showAlert("Succès", "L'entreprise a été supprimée et son représentant a été rétrogradé à utilisateur.", Alert.AlertType.INFORMATION);

            // Redirect to the admin page
            SceneSwitch.switchScene(entrepriseDetailsPagee, "/interfaces/entrepriseManagement/B_A_AdminPage.fxml");
        }
    }



    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FXML
    private void goBack() throws IOException {
        SceneSwitch.switchScene(entrepriseDetailsPagee, "/interfaces/entrepriseManagement/B_A_AdminPage.fxml");
    }

    @FXML


    public void onFollowBTNClick(ActionEvent actionEvent) {
            System.out.println(followBTN.getText());
                System.out.println("unfollow");
                UserService.getInstance().follow(UserSession.getInstance().getUser(), entreprise);
                followBTN.setVisible(true);
                unfollowBTN.setVisible(false);
                System.out.println("Unfollowed: " + entreprise.getNom_entreprise());
        }

    @FXML
    public void onUnfollowBTNClick(ActionEvent actionEvent) {
        UserService.getInstance().unfollow(UserSession.getInstance().getUser(), entreprise);
        followBTN.setVisible(false);
        unfollowBTN.setVisible(true);
        System.out.println("Followed: " + entreprise.getNom_entreprise());
    }
}
