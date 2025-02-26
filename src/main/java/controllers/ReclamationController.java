package controllers;

import entities.User;
import entities.utilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.ReclamationService;
import entities.Reclamation;

import java.net.URL;

public class ReclamationController {

    @FXML
    private Label userIdLabel;
    @FXML
    private Label reclamationIdLabel;
    @FXML
    private TextField titreField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private Spinner<Integer> avisSpinner;
    @FXML
    private Label messageLabel;
    @FXML
    private VBox afterAddButtons;
    @FXML
    private Button validerModificationButton;
    @FXML
    private Button ajouterButton;

    private ReclamationService recService = new ReclamationService();
    private utilisateur currentUser;
    private Reclamation reclamationToEdit;

    @FXML
    public void initialize() {
        // Initialiser le spinner
        SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 3);
        avisSpinner.setValueFactory(valueFactory);

        // Simuler un utilisateur connecté
        currentUser = new utilisateur(1, "Test User", "test@example.com", "password", "client");
        userIdLabel.setText("User ID : " + currentUser.getId_u());

        // Masquer le bouton de validation des modifications au début
        validerModificationButton.setVisible(false);
    }

    @FXML
    public void ajouterReclamation() {
        try {
            if (reclamationToEdit != null) {
                validerModification();
                return;
            }

            String titre = titreField.getText();
            String description = descriptionField.getText();
            int avis = avisSpinner.getValue();

            if (titre.isEmpty() || description.isEmpty()) {
                throw new Exception("Tous les champs sont obligatoires !");
            }

            Reclamation rec = new Reclamation(currentUser, titre, description, "En attente", avis);
            recService.create(rec);

            messageLabel.setText("Réclamation ajoutée avec succès !");
            messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            reclamationIdLabel.setText("Réclamation ID : " + rec.getId());

            // Réinitialiser les champs
            titreField.clear();
            descriptionField.clear();
            avisSpinner.getValueFactory().setValue(3);

            afterAddButtons.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Erreur : " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
    @FXML
    public void annulerReclamation() {
        retourMenu();  // Appelle la méthode existante pour retourner au menu principal
    }


    @FXML
    public void validerModification() {
        try {
            String titre = titreField.getText();
            String description = descriptionField.getText();
            int avis = avisSpinner.getValue();

            if (titre.isEmpty() || description.isEmpty()) {
                throw new Exception("Tous les champs sont obligatoires !");
            }

            // Mettre à jour la réclamation
            reclamationToEdit.setTitre(titre);
            reclamationToEdit.setDescription(description);
            reclamationToEdit.setAvis(avis);
            recService.update(reclamationToEdit);

            messageLabel.setText("Modification enregistrée avec succès !");
            messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

            retourListeReclamations();  // Rediriger vers la liste des réclamations

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Erreur lors de la modification : " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    public void retourMenu() {
        changerScene("/MainMenu.fxml", "Menu principal");
    }

    @FXML
    public void allerConsulterReclamations() {
        changerScene("/ReclamationList.fxml", "Liste des Réclamations");
    }

    private void changerScene(String fxmlFile, String title) {
        try {
            System.out.println("📂 Tentative de chargement : " + fxmlFile);

            URL fxmlUrl = getClass().getResource(fxmlFile);
            if (fxmlUrl == null) {
                System.out.println("❌ ERREUR : " + fxmlFile + " introuvable !");
                return;
            }

            System.out.println("✅ " + fxmlFile + " trouvé, chargement en cours...");

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            System.out.println("✅ Chargement de " + fxmlFile + " réussi !");

            Stage stage = (Stage) titreField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();
        } catch (Exception e) {
            System.out.println("❌ ERREUR : Problème lors du chargement de " + fxmlFile);
            e.printStackTrace();
        }
    }


    public void setReclamationToEdit(Reclamation rec) {
        this.reclamationToEdit = rec;
        titreField.setText(rec.getTitre());
        descriptionField.setText(rec.getDescription());
        avisSpinner.getValueFactory().setValue(rec.getAvis());
        reclamationIdLabel.setText("Réclamation ID : " + rec.getId());

        ajouterButton.setVisible(false);
        validerModificationButton.setVisible(true);  // Afficher le bouton de validation
    }

    private void retourListeReclamations() {
        changerScene("/ReclamationList.fxml", "Liste des Réclamations");
    }
}
