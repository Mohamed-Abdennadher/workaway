package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;
import entities.TraitementReclamation;
import service.TraitementReclamationService;

public class TraitementModificationController {

    @FXML
    private TextArea commentaireField;

    @FXML
    private Button submitButton;

    @FXML
    private TextArea messageTextArea;

    private TraitementReclamation traitement;
    private final TraitementReclamationService traitementService = new TraitementReclamationService();

    private TraitementReclamationListController traitementListController;


    public void setTraitementToModify(TraitementReclamation traitement, TraitementReclamationListController listController) {
        this.traitement = traitement;
        this.traitementListController = listController;
        commentaireField.setText(traitement.getCommentaire());
    }


    @FXML
    private void submitModification() {
        try {
            String commentaire = commentaireField.getText();

            // Vérification si le commentaire est vide
            if (commentaire == null || commentaire.trim().isEmpty()) {
                afficherErreur("Erreur", "Le commentaire ne peut pas être vide !");
                return;
            }


            traitement.setCommentaire(commentaire);
            traitementService.update(traitement);


            afficherSucces("Traitement modifié avec succès !");


            traitementListController.loadTraitements();

        } catch (Exception e) {
            afficherErreur("Erreur lors de la modification du traitement", e.getMessage());
        }
    }


    private void afficherSucces(String message) {
        messageTextArea.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        messageTextArea.setText("✅ " + message);
    }


    private void afficherErreur(String titre, String message) {
        messageTextArea.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        messageTextArea.setText("❌ " + titre + " :\n" + message);
    }
}
