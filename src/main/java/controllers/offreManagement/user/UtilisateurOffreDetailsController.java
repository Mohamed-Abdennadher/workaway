package controllers.offreManagement.user;

import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import utils.UI.SceneSwitch;
import java.io.IOException;

public class UtilisateurOffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation,
            labelDatePub, labelDateExp, labelEntrepriseNom, labelNbrEmployes; // ✅ Added new label

    @FXML
    private Button joinButton;

    private Offre currentOffre;
    private boolean isJoined = false;
    @FXML
    private AnchorPane rootPane;

    public void setOffreDetails(Offre offre, Entreprise entreprise) {
        this.currentOffre = offre;

        labelTitre.setText("Titre: " + offre.getTitre_offre());
        labelDescription.setText("Description: " + offre.getDescription());
        labelSalaire.setText("Salaire: " + offre.getSalaire());
        labelTypeContrat.setText("Type: " + offre.getType_contrat());
        labelLocalisation.setText("Localisation: " + offre.getLocalisation());
        labelDatePub.setText("Publiée le: " + offre.getDate_pub());
        labelDateExp.setText("Expire le: " + offre.getDate_exp());
        labelNbrEmployes.setText("Nombre d'employés requis: " + offre.getNbr_employes_requis()); // ✅ Added this line

        if (entreprise != null) {
            labelEntrepriseNom.setText("Entreprise: " + entreprise.getNom_entreprise());
        } else {
            labelEntrepriseNom.setText("Entreprise: Inconnue");
        }
    }

    @FXML
    private void toggleJoin() {
        isJoined = !isJoined;
        joinButton.setText(isJoined ? "Unjoin" : "Join");
    }

    @FXML
    private void goBack() throws IOException {
        // ✅ Find the closest AnchorPane parent
        AnchorPane parentPane = findParentAnchorPane(joinButton);

        // ✅ Switch the scene within the correct parent container
        UtilisateurOffresController controller = SceneSwitch.switchScene(
                parentPane, "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml"
        );

        // ✅ If necessary, refresh the offers list
        if (controller != null) {
            controller.initialize(); // Reload the list of offers
        } else {
            System.out.println("❌ Failed to load UtilisateurOffresController!");
        }
    }

    /**
     * ✅ Finds the closest AnchorPane in the parent hierarchy.
     */
    private AnchorPane findParentAnchorPane(javafx.scene.Node node) {
        while (node != null && !(node instanceof AnchorPane)) {
            node = node.getParent();
        }
        return (AnchorPane) node;
    }
}
