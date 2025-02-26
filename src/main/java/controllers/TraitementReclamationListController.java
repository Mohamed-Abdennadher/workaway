package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.control.ButtonType;
import entities.TraitementReclamation;
import service.TraitementReclamationService;
import javafx.scene.control.Label;
import java.time.LocalDateTime;
import java.util.List;
import java.net.URL;
import javafx.stage.Stage;

public class TraitementReclamationListController {

    @FXML
    private ListView<HBox> traitementListView;  // Vérifiez que le type est ListView<HBox> pour ajouter des boutons à chaque ligne

    @FXML
    private Button ajouterButton;

    @FXML
    private Button retourButton;  // Ajouter le bouton Retour

    private final TraitementReclamationService traitementService = new TraitementReclamationService();

    @FXML
    public void initialize() {
        System.out.println("TraitementReclamationListController INITIALISÉ !");
        if (traitementListView == null) {
            System.out.println("❌ ERREUR : traitementListView est NULL !");
        } else {
            System.out.println("✅ traitementListView est initialisé.");
        }
        loadTraitements();
    }


    // Charger et afficher les traitements existants
    public void loadTraitements() {
        try {
            List<TraitementReclamation> traitements = traitementService.getAll();
            traitementListView.getItems().clear();

            for (TraitementReclamation traitement : traitements) {
                HBox hbox = createTraitementItem(traitement);
                traitementListView.getItems().add(hbox);
            }
        } catch (Exception e) {
            showError("Erreur lors du chargement des traitements", e.getMessage());
        }
    }

    // Créer un élément HBox pour chaque traitement (avec boutons Modifier et Supprimer)
    private HBox createTraitementItem(TraitementReclamation traitement) {
        HBox hbox = new HBox(10);

        // Affichage des informations du traitement
        Label commentaireLabel = new Label("Commentaire: " + traitement.getCommentaire());
        Button modifyButton = new Button("Modifier");
        Button deleteButton = new Button("Supprimer");

        // Action Modifier
        modifyButton.setOnAction(e -> modifierTraitement(traitement));

        // Action Supprimer
        deleteButton.setOnAction(e -> supprimerTraitement(traitement));

        hbox.getChildren().addAll(commentaireLabel, modifyButton, deleteButton);
        return hbox;
    }

    @FXML
    private void modifierTraitement(TraitementReclamation traitement) {
        try {
            // Charger la vue de modification
            System.out.println("🔄 Chargement de TraitementModification.fxml...");
            URL fxmlUrl = getClass().getResource("/TraitementModification.fxml"); // Assurez-vous que ce fichier existe

            if (fxmlUrl == null) {
                System.out.println("❌ ERREUR : TraitementModification.fxml introuvable !");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            System.out.println("✅ Chargement réussi !");

            // Passer le traitement à modifier et la référence du controller
            TraitementModificationController controller = loader.getController();
            controller.setTraitementToModify(traitement, this);  // Passer le controller de la liste des traitements

            // Ouvrir une nouvelle fenêtre pour la modification
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier le Traitement");
            stage.show();

        } catch (Exception e) {
            System.out.println("❌ ERREUR : Impossible de charger TraitementModification.fxml !");
            e.printStackTrace();
        }
    }


    // Fonction pour supprimer un traitement
    private void supprimerTraitement(TraitementReclamation traitement) {
        try {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirmation de suppression");
            confirmation.setHeaderText("Voulez-vous vraiment supprimer ce traitement ?");
            confirmation.setContentText("Traitement ID: " + traitement.getIdT());

            if (confirmation.showAndWait().get() == ButtonType.OK) {
                traitementService.delete(traitement.getIdT());
                loadTraitements(); // Recharge la liste après la suppression
            }
        } catch (Exception e) {
            showError("Erreur de suppression", e.getMessage());
        }
    }

    // Ajouter un traitement (peut être appelé via un formulaire d'ajout)
    @FXML
    private void ajouterTraitement() {
        try {
            TraitementReclamation newTraitement = new TraitementReclamation(
                    0, // ID temporaire
                    1, // id_r (réclamation)
                    1, // id_u (utilisateur, temporaire)
                    "Nouveau commentaire", // commentaire
                    LocalDateTime.now() // Utiliser LocalDateTime ici
            );
            traitementService.create(newTraitement);
            loadTraitements(); // Recharge la liste après l'ajout
            showSuccess("Traitement ajouté avec succès !");
        } catch (Exception e) {
            showError("Erreur lors de l'ajout du traitement", e.getMessage());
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

    // Méthode pour le bouton Retour
    @FXML
    private void retourAccueil() {
        try {
            // Charger la scène du menu principal ou une autre scène
            System.out.println("🔄 Retour au menu principal...");
            URL fxmlUrl = getClass().getResource("/MainMenu.fxml"); // Changez le fichier FXML selon votre structure

            if (fxmlUrl == null) {
                System.out.println("❌ ERREUR : Impossible de charger MainMenu.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            System.out.println("✅ Chargement réussi !");

            // Récupérer la scène et la changer
            Stage stage = (Stage) retourButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Menu Principal");
            stage.show();

        } catch (Exception e) {
            System.out.println("❌ ERREUR : Impossible de charger le menu principal !");
            e.printStackTrace();
        }
    }

}
