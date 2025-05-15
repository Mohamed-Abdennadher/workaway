package controllers.visaManagement.user;

import entities.UserSession;
import entities.Visa;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import service.ServiceVisa;
import utils.UI.SceneSwitch;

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
    private static final List<String> VALID_TYPES = List.of("passport", "visa", "id_card");

    @FXML
    public void initialize() {
        dateUpload = new Date();
        dateUploadLabel.setText(dateUpload.toString());
    }

    @FXML
    void chooseFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un fichier");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Fichiers Texte", "*.txt"),
                new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"),
                new FileChooser.ExtensionFilter("Tous les fichiers", ".")
        );

        File file = fileChooser.showOpenDialog(new Stage());
        if (file != null) {
            filePathField.setText(file.getAbsolutePath());
        }
    }

    @FXML
    void ajouterVisa(ActionEvent event) {
        String idUser = UserSession.getInstance().getUser().getId();
        String typeDoc = typeDocField.getText().trim().toLowerCase();
        String filePath = filePathField.getText().trim();
        String lienPaiement = lienPaiementField.getText().trim();

        if (typeDoc.isEmpty() || filePath.isEmpty() || lienPaiement.isEmpty()) {
            showAlert("Erreur", "Tous les champs doivent être remplis !");
            return;
        }

        if (!VALID_TYPES.contains(typeDoc)) {
            showAlert("Erreur", "Le type de document doit être : passport, visa ou id_card.");
            return;
        }

        if (!isValidFile(filePath)) {
            showAlert("Erreur", "Le fichier doit être au format .txt ou .pdf.");
            return;
        }

        if (!isValidHttpsLink(lienPaiement)) {
            showAlert("Erreur", "Le lien de paiement doit commencer par https://");
            return;
        }

        // ✅ Check if user already added all documents
        if (serviceVisa.aDejaAjouteTousLesDocuments(idUser)) {
            showAlert("Information", "Vous avez déjà ajouté les trois types de documents !");
            switchScene(event);
            return;
        }

        // ✅ Check if the user has already added this type
        if (serviceVisa.aDejaAjouteType(idUser, typeDoc)) {
            showAlert("Erreur", "Vous avez déjà ajouté un " + typeDoc + " !");
            return;
        }

        // ✅ Add the visa only once
        byte[] fichier = filePath.getBytes();
        Visa visa = new Visa(typeDoc, fichier, dateUpload, lienPaiement, "PENDING", idUser);

        serviceVisa.ajouter(visa);
        showAlert("Succès", "Document ajouté avec succès !", Alert.AlertType.INFORMATION);

        // ✅ Ensure data refresh happens correctly
        switchScene(event);
    }



    private void switchScene(ActionEvent event) {
        try {
            AnchorPane container = (AnchorPane) ((Node) event.getSource()).getScene().lookup("#rootAnchorPane");

            if (container != null) {
                container.getChildren().clear(); // ✅ Ensure old data is removed
                SceneSwitch.switchScene(container, "/interfaces/visaManagement/affichervisauser.fxml");
            } else {
                showAlert("Erreur", "Impossible de charger la nouvelle scène : AnchorPane introuvable !");
            }
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors du changement de page : " + e.getMessage());
        }
    }








    @FXML
    void annuler(ActionEvent event) {
        showAlert("Information", "Ajout annulé.");
    }
/*
    @FXML

    void afficherVisa(ActionEvent event) {
        try {
            String idUser = UserSession.getInstance().getUser().getId(); // ✅ Récupération de l'UUID de l'utilisateur connecté
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/visaManagement/affichervisauser.fxml"));
            Parent root = loader.load();

            // ✅ Charger uniquement les documents de cet utilisateur
            AfficherVisaUser controller = loader.getController();
            controller.afficherVisasParUtilisateur(idUser);

            Stage stage = (Stage) typeDocField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste de mes Visas");
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors du chargement de la page afficherVisauser : " + e.getMessage());
        }
    }*/

    private boolean isValidFile(String filePath) {
        return filePath.endsWith(".txt") || filePath.endsWith(".pdf");
    }

    private boolean isValidHttpsLink(String link) {
        return link.startsWith("https://");
    }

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
