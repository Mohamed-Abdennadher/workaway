package controllers.reclamationManagement;

import entities.Reclamation;
import entities.User;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.ReclamationService;
import service.UserSessionManager;
import utils.UI.SceneSwitch;

public class ReclamationController {
    @FXML
    private Label userIdLabel;
    @FXML
    private TextField titreField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private Spinner<Integer> avisSpinner;
    @FXML
    private Label messageLabel;
    @FXML
    private Button validerButton;
    @FXML
    private VBox formReclamation;
    @FXML
    private AnchorPane ajout;

    private final ReclamationService recService = new ReclamationService();
    private User currentUser;

    @FXML
    public void initialize() {
        System.out.println("✅ Initialisation du contrôleur ReclamationController...");

        // ✅ Load the current user from UserSessionManager
        this.currentUser = UserSessionManager.getInstance().getCurrentUser();

        if (this.currentUser != null) {
            userIdLabel.setText("Utilisateur : " + currentUser.getName());
            System.out.println("✅ Utilisateur actif chargé : " + currentUser.getName());
        } else {
            System.out.println("❌ ERREUR : Aucun utilisateur trouvé !");
            userIdLabel.setText("⚠️ Aucun utilisateur connecté !");
        }

        // ✅ Initialize the Avis Spinner (rating system)
        avisSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 3));
    }



    @FXML
    public void ajouterReclamation(ActionEvent event) {
        if (currentUser == null) {
            showMessage("Erreur : Aucun utilisateur connecté !", "red");
            return;
        }

        String titre = titreField.getText().trim();
        String description = descriptionField.getText().trim();
        int avis = avisSpinner.getValue();

        if (titre.isEmpty() || description.isEmpty()) {
            showMessage("Tous les champs sont obligatoires !", "red");
            return;
        }

        try {
            Reclamation rec = new Reclamation(currentUser, titre, description, "En attente", avis);
            recService.create(rec);
            showMessage("Réclamation ajoutée avec succès !", "green");

            System.out.println("✅ Réclamation ajoutée : " + rec.getTitre());

            // ✅ Retour à la liste des réclamations
            try {
                retourListe();
            } catch (IOException e) {
                showMessage("Erreur lors du changement de page !", "red");
                e.printStackTrace();
            }

        } catch (SQLException e) {
            showMessage("Erreur lors de l'ajout : " + e.getMessage(), "red");
            e.printStackTrace();
        }
    }


    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + color + ";");
    }

    @FXML
    public void retourListe() throws IOException {
        SceneSwitch.switchScene(ajout, "/interfaces/ReclamationList.fxml");
    }

}
