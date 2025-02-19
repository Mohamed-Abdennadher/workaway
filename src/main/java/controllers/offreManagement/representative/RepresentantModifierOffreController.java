package controllers.offreManagement.representative;

import entities.Offre;
import enums.Type_contrat;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import service.OfferService;

import java.time.LocalDateTime;


public class RepresentantModifierOffreController {

    @FXML
    private TextField titreField, salaireField, localisationField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private ComboBox<Type_contrat> contratComboBox;
    @FXML
    private DatePicker datePubField, dateExpField;

    private Offre currentOffre;
    private OfferService offerService = new OfferService();
    private RepresentantOffreDetailsController parentController;

    @FXML
    public void initialize() {
        contratComboBox.getItems().setAll(Type_contrat.values());
    }

    public void setOffreDetails(Offre offre, RepresentantOffreDetailsController parentController) {
        this.currentOffre = offre;
        this.parentController = parentController;

        // Pré-remplir les champs avec les informations existantes
        titreField.setText(offre.getTitre_offre());
        descriptionField.setText(offre.getDescription());
        salaireField.setText(String.valueOf(offre.getSalaire()));
        contratComboBox.setValue(offre.getType_contrat());
        localisationField.setText(offre.getLocalisation());
        datePubField.setValue(offre.getDate_pub().toLocalDate());
        dateExpField.setValue(offre.getDate_exp().toLocalDate());
    }

    @FXML
    private void handleModifier() {
        if (titreField.getText().isEmpty() || descriptionField.getText().isEmpty() || salaireField.getText().isEmpty() ||
                contratComboBox.getValue() == null || localisationField.getText().isEmpty() ||
                datePubField.getValue() == null || dateExpField.getValue() == null) {
            showAlert("Erreur", "Veuillez remplir tous les champs.", Alert.AlertType.ERROR);
            return;
        }

        float salaire;
        try {
            salaire = Float.parseFloat(salaireField.getText());
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Le salaire doit être un nombre.", Alert.AlertType.ERROR);
            return;
        }

        // Mise à jour des valeurs de l'offre
        currentOffre.setTitre_offre(titreField.getText());
        currentOffre.setDescription(descriptionField.getText());
        currentOffre.setSalaire(salaire);
        currentOffre.setType_contrat(contratComboBox.getValue());
        currentOffre.setLocalisation(localisationField.getText());
        currentOffre.setDate_pub(LocalDateTime.of(datePubField.getValue(), currentOffre.getDate_pub().toLocalTime()));
        currentOffre.setDate_exp(LocalDateTime.of(dateExpField.getValue(), currentOffre.getDate_exp().toLocalTime()));

        // Mise à jour en base de données
        offerService.modifier(currentOffre);

        showAlert("Succès", "L'offre a été modifiée avec succès !", Alert.AlertType.INFORMATION);

        // Rafraîchir les détails de l'offre et fermer la fenêtre
        parentController.refreshOffreDetails(currentOffre);
        closeWindow();
    }

    @FXML
    private void handleAnnuler() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) titreField.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }


}
