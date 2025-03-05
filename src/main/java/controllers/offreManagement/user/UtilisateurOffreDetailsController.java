package controllers.offreManagement.user;

import controllers.candidatureManagement.representative.ajouterCandidature;
import entities.Entreprise;
import entities.Offre;
import entities.User;
import entities.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import service.OfferService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.sql.SQLException;

public class UtilisateurOffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation,
            labelDatePub, labelDateExp, labelEntrepriseNom, labelNbrEmployes;

    @FXML
    private Button joinButton;

    private Offre currentOffre;
    private boolean isJoined = false;
    @FXML
    private AnchorPane rootPane;

    private String previousPage;

    private final OfferService offerService = new OfferService();
    private final User loggedInUser = UserSession.getInstance().getUser();

    public void setOffreDetails(Offre offre, Entreprise entreprise) {
        this.currentOffre = offre;

        labelTitre.setText("Titre: " + offre.getTitre_offre());
        labelDescription.setText("Description: " + offre.getDescription());
        labelSalaire.setText("Salaire: " + offre.getSalaire());
        labelTypeContrat.setText("Type: " + offre.getType_contrat());
        labelLocalisation.setText("Localisation: " + offre.getLocalisation());
        labelDatePub.setText("Publiée le: " + offre.getDate_pub());
        labelDateExp.setText("Expire le: " + offre.getDate_exp());
        labelNbrEmployes.setText("Nombre d'employés requis: " + offre.getNbr_employes_requis());

        if (entreprise != null) {
            labelEntrepriseNom.setText("Entreprise: " + entreprise.getNom_entreprise());
        } else {
            labelEntrepriseNom.setText("Entreprise: Inconnue");
        }

        try {
            isJoined = offerService.isUserJoined(loggedInUser.getId(), currentOffre.getId_offre());
            updateJoinButton();
        } catch (SQLException e) {
            System.out.println("❌ Error checking join status: " + e.getMessage());
        }
    }

    @FXML
    private void toggleJoin() {
        try {
            if (!isJoined) {
                // ✅ Open ajouterCandidature.fxml using SceneSwitch
                ajouterCandidature controller = SceneSwitch.switchScene(rootPane, "/interfaces/candidatureManagement/ajouterCandidature.fxml");

                if (controller != null) {
                    controller.setOfferId(currentOffre.getId_offre());  // ✅ Pass the offer ID
                } else {
                    System.out.println("❌ Failed to load ajouterCandidature.fxml");
                }
            } else {
                // ✅ Unjoin offer
                offerService.unjoinOffer(loggedInUser.getId(), currentOffre.getId_offre());
                isJoined = false;
                updateJoinButton();
            }

        } catch (IOException | SQLException e) {
            System.out.println("❌ Error handling join/unjoin: " + e.getMessage());
        }
    }

    private void updateJoinButton() {
        joinButton.setText(isJoined ? "Unjoin" : "Join");
    }
    @FXML
    public void setPreviousPage(String previousPage) {
        this.previousPage = previousPage;
    }

    @FXML
    private void goBack() throws IOException {
        if (previousPage != null) {
            SceneSwitch.switchScene(rootPane, previousPage); // Return to the stored page
        } else {
            SceneSwitch.switchScene(rootPane, "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml"); // Default fallback
        }
    }

}
