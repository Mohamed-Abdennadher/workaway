package controllers.candidatureManagement.representative;

import entities.Candidature;
import entities.User;
import entities.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import service.ServiceCandidature;
import utils.UI.SceneSwitch;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;

public class ajouterCandidature {

    @FXML
    private TextField idCvField;

    @FXML
    private TextField filePathField;

    @FXML
    private Button ajouterButton;

    @FXML
    private AnchorPane rootPane;

    private File selectedFile;
    private final ServiceCandidature serviceCandidature = new ServiceCandidature();
    private final User loggedInUser = UserSession.getInstance().getUser();
    private int offerId; // ✅ Store the offer ID to track application

    // ✅ Set offer ID before opening this form
    public void setOfferId(int offerId) {
        this.offerId = offerId;
    }

    @FXML
    void chooseFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un fichier CV");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.docx", "*.txt")
        );
        selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            filePathField.setText(selectedFile.getAbsolutePath());
        }
    }

    @FXML
    void ajouterCandidature(ActionEvent event) {
        if (!validateInput()) {
            return;
        }

        try {
            int idCv = Integer.parseInt(idCvField.getText());
            byte[] fileContent = Files.readAllBytes(selectedFile.toPath());

            // ✅ Get the user ID (String)
            String userId = loggedInUser.getId();

            // ✅ Save the candidature with user ID
            Candidature candidature = new Candidature(userId, idCv, fileContent);
            serviceCandidature.ajouter(candidature);

            // ✅ Now allow user to join the offer
            serviceCandidature.joinOffer(userId, offerId);

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Candidature ajoutée avec succès !");
            ajouterButton.setDisable(true);
            ajouterButton.setText("Déjà postulé");

            // ✅ Redirect to applied offers list
            SceneSwitch.switchScene(rootPane, "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml");

        } catch (IOException | SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'ajout de la candidature : " + e.getMessage());
        }
    }



    @FXML
    void annuler(ActionEvent event) throws IOException {
        // ✅ Ensure user is NOT added to the offer if they cancel
        SceneSwitch.switchScene(rootPane, "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml");
    }

    private boolean validateInput() {
        if (idCvField.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez saisir l'ID du CV.");
            return false;
        }

        if (selectedFile == null) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez choisir un fichier CV.");
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
