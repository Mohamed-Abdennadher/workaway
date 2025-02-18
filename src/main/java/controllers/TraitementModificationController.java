package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import entities.TraitementReclamation;
import service.TraitementReclamationService;

public class TraitementModificationController {

    @FXML
    private TextArea commentaireField;  // Le champ pour modifier le commentaire

    @FXML
    private Button submitButton;  // Le bouton pour soumettre les modifications

    private TraitementReclamation traitement;  // Le traitement à modifier
    private final TraitementReclamationService traitementService = new TraitementReclamationService();

    // Référence à la liste des traitements dans le TraitementReclamationListController
    private TraitementReclamationListController traitementListController;

    // Méthode pour initialiser les informations du traitement
    public void setTraitementToModify(TraitementReclamation traitement, TraitementReclamationListController listController) {
        this.traitement = traitement;
        this.traitementListController = listController;  // Passer la référence du controller de la liste des traitements
        // Afficher les détails actuels dans les champs
        commentaireField.setText(traitement.getCommentaire());
    }

    // Méthode appelée lors du clic sur "Soumettre"
    @FXML
    private void submitModification() {
        try {
            String commentaire = commentaireField.getText();

            // Vérification si le commentaire est vide
            if (commentaire == null || commentaire.trim().isEmpty()) {
                showError("Erreur", "Le commentaire ne peut pas être vide !");
                return;
            }

            // Mettre à jour le traitement avec le nouveau commentaire
            traitement.setCommentaire(commentaire);
            traitementService.update(traitement); // Met à jour le traitement dans la base de données

            // Afficher un message de succès
            showSuccess("Traitement modifié avec succès !");

            // Recharger la liste des traitements après modification
            traitementListController.loadTraitements();  // Appeler la méthode de la liste des traitements pour la recharger

        } catch (Exception e) {
            showError("Erreur lors de la modification du traitement", e.getMessage());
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
