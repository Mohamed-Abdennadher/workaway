package controllers.offreManagement.user;

import entities.Entreprise;
import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;

public class UtilisateurOffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation, labelDatePub, labelDateExp, labelEntrepriseNom;
    @FXML
    private Button joinButton;

    private Offre currentOffre;
    private boolean isJoined = false;

    public void setOffreDetails(Offre offre, Entreprise entreprise) {
        this.currentOffre = offre;

        labelTitre.setText("Titre: " + offre.getTitre_offre());
        labelDescription.setText("Description: " + offre.getDescription());
        labelSalaire.setText("Salaire: " + offre.getSalaire());
        labelTypeContrat.setText("Type: " + offre.getType_contrat());
        labelLocalisation.setText("Localisation: " + offre.getLocalisation());
        labelDatePub.setText("Publiée le: " + offre.getDate_pub());
        labelDateExp.setText("Expire le: " + offre.getDate_exp());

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
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/I_A_UtilisateurOffres.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) joinButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
