package controllers.offreManagement.admin;

import controllers.offreManagement.user.OffreDetailsController;
import entities.Entreprise;
import entities.Offre;
import enums.Type_contrat;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import service.OfferService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.time.LocalDate;

public class ModifierOffreController {

    @FXML
    private TextField titreField, salaireField, localisationField, nbrEmployesField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private ComboBox<Type_contrat> contratComboBox;
    @FXML
    private DatePicker datePubField, dateExpField;
    @FXML
    private VBox modifierOffrePage;
    @FXML
    private AnchorPane rootPane;

    private OfferService offerService = new OfferService();
    private Offre currentOffre;
    private OffreDetailsController offreDetailsController;
    private Entreprise currentEntreprise;

    @FXML
    public void initialize() {
        contratComboBox.getItems().setAll(Type_contrat.values());
    }

    // ✅ Charger les détails de l'offre
    public void setOffreDetails(Offre offre, Entreprise entreprise, OffreDetailsController parentController) {
        this.currentOffre = offre;
        this.currentEntreprise = entreprise;
        this.offreDetailsController = parentController;

        // ✅ Fill input fields with existing values
        titreField.setText(offre.getTitre_offre());
        descriptionField.setText(offre.getDescription());
        salaireField.setText(String.valueOf(offre.getSalaire()));
        contratComboBox.setValue(offre.getType_contrat());
        localisationField.setText(offre.getLocalisation());
        datePubField.setValue(offre.getDate_pub().toLocalDate());
        dateExpField.setValue(offre.getDate_exp().toLocalDate());
        nbrEmployesField.setText(String.valueOf(offre.getNbr_employes_requis()));
    }

    @FXML
    private void handleModifier() throws IOException {
        // ✅ Validate input fields
        if (!validateInputs()) {
            return;
        }

        // ✅ Convert validated inputs
        float salaire = Float.parseFloat(salaireField.getText());
        int nbrEmployes = Integer.parseInt(nbrEmployesField.getText());

        // ✅ Update offer details
        currentOffre.setTitre_offre(titreField.getText());
        currentOffre.setDescription(descriptionField.getText());
        currentOffre.setSalaire(salaire);
        currentOffre.setType_contrat(contratComboBox.getValue());
        currentOffre.setLocalisation(localisationField.getText());
        currentOffre.setDate_pub(datePubField.getValue().atStartOfDay());
        currentOffre.setDate_exp(dateExpField.getValue().atStartOfDay());
        currentOffre.setNbr_employes_requis(nbrEmployes);

        // ✅ Save modifications to the database
        offerService.modifier(currentOffre);

        // ✅ Fetch the updated offer from the database
        Offre updatedOffre = offerService.getById(currentOffre.getId_offre());

        // ✅ Show success message
        showAlert("Succès", "Offre modifiée avec succès !", Alert.AlertType.INFORMATION);

        // ✅ Refresh offer details in the previous page
        if (offreDetailsController != null) {
            offreDetailsController.refreshOffreDetails(updatedOffre);
        }

        // ✅ Automatically return to the previous page with updated data
        OffreDetailsController controller = SceneSwitch.switchScene(
                rootPane, "/interfaces/offreManagement/B_D_OffreDetails.fxml"
        );

        if (updatedOffre != null && currentEntreprise != null) {
            controller.setOffreDetails(updatedOffre, currentEntreprise);
        } else {
            System.out.println("❌ Failed to load updated offer details!");
        }
    }

    @FXML
    private void handleAnnuler() throws IOException {
        // ✅ Switch back to the offer details page
        OffreDetailsController controller = SceneSwitch.switchScene(
                rootPane, "/interfaces/offreManagement/B_D_OffreDetails.fxml"
        );

        // ✅ Ensure the offer is not lost when returning
        if (currentOffre != null) {
            controller.setOffreDetails(currentOffre, currentEntreprise);
        } else {
            System.out.println("❌ Offre is NULL when returning!");
        }
    }

    /**
     * ✅ **Validates all inputs before saving.**
     */
    private boolean validateInputs() {
        if (titreField.getText().isEmpty() || descriptionField.getText().isEmpty() || salaireField.getText().isEmpty()
                || contratComboBox.getValue() == null || localisationField.getText().isEmpty()
                || datePubField.getValue() == null || dateExpField.getValue() == null
                || nbrEmployesField.getText().isEmpty()) {

            showAlert("Erreur", "Tous les champs doivent être remplis.", Alert.AlertType.ERROR);
            return false;
        }

        // ✅ Salaire must be a number and cannot be negative
        float salaire;
        try {
            salaire = Float.parseFloat(salaireField.getText());
            if (salaire < 0) {
                showAlert("Erreur", "Le salaire ne peut pas être négatif.", Alert.AlertType.ERROR);
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Le salaire doit être un nombre valide.", Alert.AlertType.ERROR);
            return false;
        }

        // ✅ Nombre d'employés requis must be a positive integer (at least 1)
        int nbrEmployes;
        try {
            nbrEmployes = Integer.parseInt(nbrEmployesField.getText());
            if (nbrEmployes < 1) {
                showAlert("Erreur", "Le nombre d'employés requis doit être d'au moins 1.", Alert.AlertType.ERROR);
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Le nombre d'employés doit être un entier valide.", Alert.AlertType.ERROR);
            return false;
        }

        // ✅ Date publication must be today or later, and before date expiration
        LocalDate today = LocalDate.now();
        LocalDate datePub = datePubField.getValue();
        LocalDate dateExp = dateExpField.getValue();

        if (datePub.isBefore(today)) {
            showAlert("Erreur", "La date de publication doit être aujourd'hui ou une date future.", Alert.AlertType.ERROR);
            return false;
        }

        if (dateExp.isBefore(datePub)) {
            showAlert("Erreur", "La date d'expiration doit être après la date de publication.", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
