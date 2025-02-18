package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import entities.Reclamation;
import service.ReclamationService;

import java.net.URL;
import java.util.List;

public class ReclamationListController {

    @FXML
    private ScrollPane scrollPane; // ScrollPane pour scroller

    @FXML
    private VBox reclamationListVBox;

    @FXML
    private Button retourButton;

    private final ReclamationService recService = new ReclamationService();

    @FXML
    public void initialize() {
        System.out.println("✅ ReclamationListController INITIALISÉ !");

        if (scrollPane == null) {
            System.out.println("❌ ERREUR : scrollPane est NULL !");
        } else {
            System.out.println("✅ scrollPane détecté.");
            scrollPane.setFitToWidth(true);
        }

        if (reclamationListVBox == null) {
            System.out.println("❌ ERREUR : reclamationListVBox est NULL !");
        } else {
            System.out.println("✅ reclamationListVBox détecté.");
        }

        loadReclamations();
    }

    private void loadReclamations() {
        try {
            List<Reclamation> reclamations = recService.getAll();
            reclamationListVBox.getChildren().clear();

            for (Reclamation rec : reclamations) {
                VBox reclamationItem = createReclamationItem(rec);
                reclamationListVBox.getChildren().add(reclamationItem);
            }

        } catch (Exception e) {
            System.out.println("❌ ERREUR lors du chargement des réclamations !");
            e.printStackTrace();
        }
    }

    private VBox createReclamationItem(Reclamation rec) {
        VBox vbox = new VBox(10);
        vbox.setStyle("-fx-background-color: #e6d6ef; -fx-padding: 15; -fx-border-radius: 10; -fx-background-radius: 10;");
        vbox.setPrefWidth(700);

        Label idLabel = new Label("ID: " + rec.getId());
        idLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #4B1091;");

        Label titreLabel = new Label("Titre: " + rec.getTitre());
        titreLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #4B1091;");

        Label descriptionLabel = new Label("Description: " + rec.getDescription());
        descriptionLabel.setStyle("-fx-text-fill: #2D0C59;");
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMaxWidth(680);

        Label statutLabel = new Label("Statut: " + rec.getStatut());
        statutLabel.setStyle("-fx-text-fill: #4B1091;");

        Label dateLabel = new Label("Date: " + rec.getDate_creation().toString());
        dateLabel.setStyle("-fx-text-fill: #4B1091;");

        HBox buttonBox = new HBox(10);

        Button modifyButton = new Button("Modifier");
        modifyButton.setStyle("-fx-background-color: #4B1091; -fx-text-fill: white; -fx-border-radius: 5;");
        modifyButton.setOnAction(e -> modifierReclamation(rec));

        Button deleteButton = new Button("Supprimer");
        deleteButton.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-border-radius: 5;");
        deleteButton.setOnAction(e -> supprimerReclamation(rec));

        Button traiterButton = new Button("Traiter");
        traiterButton.setStyle("-fx-background-color: #388e3c; -fx-text-fill: white; -fx-border-radius: 5;");
        traiterButton.setOnAction(e -> traiterReclamation(rec));  // Ajout de l'action pour traiter la réclamation

        buttonBox.getChildren().addAll(modifyButton, deleteButton, traiterButton);

        vbox.getChildren().addAll(idLabel, titreLabel, descriptionLabel, statutLabel, dateLabel, buttonBox);
        return vbox;
    }

    private void modifierReclamation(Reclamation rec) {
        try {
            System.out.println("🔄 Chargement de ReclamationView.fxml...");
            URL fxmlUrl = getClass().getResource("/ReclamationView.fxml");

            if (fxmlUrl == null) {
                System.out.println("❌ ERREUR : ReclamationView.fxml introuvable !");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            System.out.println("✅ Chargement réussi !");

            ReclamationController controller = loader.getController();
            controller.setReclamationToEdit(rec);

            Stage stage = (Stage) reclamationListVBox.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier Réclamation");
            stage.show();
        } catch (Exception e) {
            System.out.println("❌ ERREUR : Impossible de charger ReclamationView.fxml !");
            e.printStackTrace();
        }
    }

    private void supprimerReclamation(Reclamation rec) {
        try {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirmation de suppression");
            confirmation.setHeaderText("Voulez-vous vraiment supprimer cette réclamation ?");
            confirmation.setContentText("Réclamation ID: " + rec.getId() + " - " + rec.getTitre());

            if (confirmation.showAndWait().get() == ButtonType.OK) {
                System.out.println("🗑 Suppression de la réclamation ID: " + rec.getId());
                recService.delete(rec.getId());
                loadReclamations();
                System.out.println("✅ Suppression réussie !");
            }
        } catch (Exception e) {
            System.out.println("❌ ERREUR : Échec de la suppression !");
            e.printStackTrace();
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Erreur de suppression");
            errorAlert.setHeaderText("Échec de la suppression");
            errorAlert.setContentText("Impossible de supprimer la réclamation. Erreur : " + e.getMessage());
            errorAlert.showAndWait();
        }
    }

    private void traiterReclamation(Reclamation rec) {
        try {
            System.out.println("🔄 Chargement de TraitementForm.fxml...");
            URL fxmlUrl = getClass().getResource("/TraitementForm.fxml");

            if (fxmlUrl == null) {
                System.out.println("❌ ERREUR : TraitementForm.fxml introuvable !");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            System.out.println("✅ Chargement réussi !");

            // Pass the reclamation and userId to the form controller
            TraitementFormController controller = loader.getController();
            controller.setReclamation(rec, 1);  // Assuming userId is 1 for testing

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Ajouter un traitement");
            stage.show();
        } catch (Exception e) {
            System.out.println("❌ ERREUR : Impossible de charger TraitementForm.fxml !");
            e.printStackTrace();
        }
    }


    @FXML
    public void retourAccueil() {
        try {
            System.out.println("🔄 Chargement de MainMenu.fxml...");
            URL fxmlUrl = getClass().getResource("/MainMenu.fxml");

            if (fxmlUrl == null) {
                System.out.println("❌ ERREUR : MainMenu.fxml introuvable !");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            System.out.println("✅ Chargement réussi !");

            Stage stage = (Stage) retourButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Menu Principal");
            stage.show();
        } catch (Exception e) {
            System.out.println("❌ ERREUR : Impossible de charger MainMenu.fxml !");
            e.printStackTrace();
        }
    }
}
