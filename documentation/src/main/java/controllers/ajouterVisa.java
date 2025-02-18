package controllers;

import entity.Visa;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import service.ServiceVisa;

import java.io.File;
import java.io.IOException;
import java.util.Date;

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
        File file = fileChooser.showOpenDialog(new Stage());
        if (file != null) {
            filePathField.setText(file.getAbsolutePath());
        }
    }

    @FXML
    void ajouterVisa(ActionEvent event) {
        String typeDoc = typeDocField.getText();
        String filePath = filePathField.getText();
        String lienPaiement = lienPaiementField.getText();

        if (typeDoc.isEmpty() || filePath.isEmpty() || lienPaiement.isEmpty()) {
            System.out.println("Tous les champs doivent être remplis !");
            return;
        }

        // Conversion du fichier en tableau de bytes (simplifiée pour l'exemple)
        byte[] fichier = filePath.getBytes();

        // Crée l'objet Visa
        Visa visa = new Visa(typeDoc, fichier, dateUpload, lienPaiement, "PENDING");

        // Ajout dans la base de données
        serviceVisa.ajouter(visa);
        System.out.println("Visa ajouté avec succès !");

        // Charger la page afficherVisa.fxml
        afficherVisa(event);
    }

    @FXML
    void annuler(ActionEvent event) {
        System.out.println("Ajout annulé.");
    }

    @FXML
    void afficherVisa(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/afficherVisa.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) typeDocField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste des Visas");
            stage.show();
        } catch (IOException e) {
            System.out.println("Erreur lors du chargement de la page afficherVisa : " + e.getMessage());
        }
    }
}
