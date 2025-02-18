package test;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import models.Reclamation;
import services.ReclamationService;
import services.TraitementReclamationService;
import models.TraitementReclamation;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class TraitementFormController {

    @FXML
    private TextArea commentaireField;

    @FXML
    private Button submitButton;

    private TraitementReclamationService traitementService = new TraitementReclamationService();
    private ReclamationService recService = new ReclamationService();  // Initialize recService

    private Reclamation reclamation;  // Stocker la réclamation sélectionnée
    private int userId = 1;  // Utilisateur par défaut (ID utilisateur 1)

    // Méthode pour définir la réclamation à traiter
    public void setReclamation(Reclamation reclamation, int userId) {
        this.reclamation = reclamation;
        this.userId = userId;  // Assign passed user ID
    }

    @FXML
    private void submitTraitement() {
        try {
            String commentaire = commentaireField.getText();

            // Vérification si le commentaire est vide
            if (commentaire == null || commentaire.trim().isEmpty()) {
                showError("Erreur", "Le commentaire ne peut pas être vide !");
                return;
            }

            // Créez un objet TraitementReclamation avec les données du formulaire
            TraitementReclamation traitement = new TraitementReclamation(
                    0,  // ID temporaire
                    reclamation.getId(),  // Assurez-vous que "reclamation" est défini ailleurs dans votre code
                    userId,  // Utilisateur par défaut
                    commentaire,
                    LocalDateTime.now()  // Date actuelle pour le traitement
            );

            // Log the treatment details
            System.out.println("Traitement Details:");
            System.out.println("Reclamation ID: " + traitement.getIdR());
            System.out.println("User ID: " + traitement.getIdU());
            System.out.println("Commentaire: " + traitement.getCommentaire());
            System.out.println("Date Traitement: " + traitement.getDateTraitement());

            // Appelez la méthode pour ajouter le traitement
            traitementService.create(traitement);

            // Update the reclamation's status to "Résolu"
            recService.updateStatut(reclamation.getId()); // Update the status to "Resolved"

            // Affiche un message de succès
            showSuccess("Traitement ajouté avec succès et réclamation marquée comme résolue !");
        } catch (Exception e) {
            showError("Erreur lors de l'ajout du traitement", e.getMessage());
            e.printStackTrace();  // Print the exception to the console
        }
    }

    // Afficher un message de succès
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Afficher un message d'erreur
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
