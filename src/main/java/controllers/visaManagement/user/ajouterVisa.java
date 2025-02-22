package controllers.visaManagement.user;

import entities.Visa;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import service.ServiceVisa;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

public class ajouterVisa {

    @FXML
    private TextField typeDocField;

    @FXML
    private TextField filePathField;

    @FXML
    private TextField lienPaiementField;

    @FXML
    private Label dateUploadLabel;

    private Date dateUpload;

    private final ServiceVisa serviceVisa = new ServiceVisa();

    // Liste des types de documents valides
    private static final List<String> VALID_TYPES = List.of("passport", "visa", "id_card");

    @FXML
    public void initialize() {
        // Génère automatiquement la date d'upload
        dateUpload = new Date();
        dateUploadLabel.setText(dateUpload.toString());
    }

    @FXML
    void chooseFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un fichier");

        // Filtrer uniquement les fichiers .txt et .pdf
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Fichiers Texte", "*.txt"),
                new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf")
        );

        File file = fileChooser.showOpenDialog(new Stage());
        if (file != null) {
            filePathField.setText(file.getAbsolutePath());
        }
    }

    @FXML
    void ajouterVisa(ActionEvent event) {
        String typeDoc = typeDocField.getText().trim().toLowerCase();
        String filePath = filePathField.getText().trim();
        String lienPaiement = lienPaiementField.getText().trim();

        // Vérification que les champs ne sont pas vides
        if (typeDoc.isEmpty() || filePath.isEmpty() || lienPaiement.isEmpty()) {
            showAlert("Erreur", "Tous les champs doivent être remplis !");
            return;
        }

        // Vérification du type de document
        if (!VALID_TYPES.contains(typeDoc)) {
            showAlert("Erreur", "Le type de document doit être : passport, visa ou id_card.");
            return;
        }

        // Vérification du fichier uploadé
        if (!isValidFile(filePath)) {
            showAlert("Erreur", "Le fichier doit être au format .txt ou .pdf.");
            return;
        }

        // Vérification que le lien commence par "https://"
        if (!isValidHttpsLink(lienPaiement)) {
            showAlert("Erreur", "Le lien de paiement doit commencer par https://");
            return;
        }

        // Conversion du fichier en tableau de bytes (simplifiée)
        byte[] fichier = filePath.getBytes();

        // Création de l'objet Visa
        Visa visa = new Visa(typeDoc, fichier, dateUpload, lienPaiement, "PENDING");

        // Ajout dans la base de données
        serviceVisa.ajouter(visa);
        showAlert("Succès", "Visa ajouté avec succès !", Alert.AlertType.INFORMATION);

        // Charger la page afficherVisa.fxml
        afficherVisa(event);
    }

    @FXML
    void annuler(ActionEvent event) {
        showAlert("Information", "Ajout annulé.");
    }

    @FXML
    void afficherVisa(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/visaManagement/afficherVisa.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) typeDocField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste des Visas");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors du chargement de la page afficherVisa : " + e.getMessage());
        }
    }

    // Vérifie si le fichier est un .txt ou un .pdf
    private boolean isValidFile(String filePath) {
        return filePath.endsWith(".txt") || filePath.endsWith(".pdf");
    }

    // Vérifie si le lien de paiement commence par "https://"
    private boolean isValidHttpsLink(String link) {
        return link.startsWith("https://");
    }

    // Méthode pour afficher une alerte
    private void showAlert(String title, String content) {
        showAlert(title, content, Alert.AlertType.ERROR);
    }

    private void showAlert(String title, String content, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
