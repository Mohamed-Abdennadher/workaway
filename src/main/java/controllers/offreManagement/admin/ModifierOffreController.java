package controllers.offreManagement.admin;

import controllers.offreManagement.user.OffreDetailsController;
import entities.Offre;
import enums.Type_contrat;
import service.OfferService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;


public class ModifierOffreController {

    @FXML
    private TextField titreField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private TextField salaireField;
    @FXML
    private ComboBox<Type_contrat> contratComboBox;
    @FXML
    private TextField localisationField;
    @FXML
    private DatePicker datePubField;
    @FXML
    private DatePicker dateExpField;
    @FXML
    private TextField nbrEmployesField;

    private OfferService offerService = new OfferService();
    private Offre currentOffre;
    private OffreDetailsController offreDetailsController;

    @FXML
    public void initialize() {
        contratComboBox.getItems().setAll(Type_contrat.values());
    }

    // ✅ Charger les détails de l'offre
    public void setOffreDetails(Offre offre, OffreDetailsController parentController) {
        this.currentOffre = offre;
        this.offreDetailsController = parentController; // ✅ Stocker le contrôleur parent

        // Pré-remplir les champs avec les données existantes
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
    private void handleModifier() {
        if (titreField.getText().isEmpty() || descriptionField.getText().isEmpty() || salaireField.getText().isEmpty() ||
                contratComboBox.getValue() == null || localisationField.getText().isEmpty() ||
                datePubField.getValue() == null || dateExpField.getValue() == null ||
                nbrEmployesField.getText().isEmpty()) {

            showAlert("Erreur", "Veuillez remplir tous les champs obligatoires.", Alert.AlertType.ERROR);
            return;
        }

        float salaire;
        int nbrEmployes;
        try {
            salaire = Float.parseFloat(salaireField.getText());
            nbrEmployes = Integer.parseInt(nbrEmployesField.getText());
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Le salaire et le nombre d'employés doivent être des nombres.", Alert.AlertType.ERROR);
            return;
        }

        // Mettre à jour l'offre
        currentOffre.setTitre_offre(titreField.getText());
        currentOffre.setDescription(descriptionField.getText());
        currentOffre.setSalaire(salaire);
        currentOffre.setType_contrat(contratComboBox.getValue());
        currentOffre.setLocalisation(localisationField.getText());
        currentOffre.setDate_pub(datePubField.getValue().atStartOfDay());
        currentOffre.setDate_exp(dateExpField.getValue().atStartOfDay());
        currentOffre.setNbr_employes_requis(nbrEmployes);

        // ✅ Sauvegarde en base de données
        offerService.modifier(currentOffre);

        showAlert("Succès", "Offre modifiée avec succès !", Alert.AlertType.INFORMATION);

        // ✅ Rafraîchir les détails de l'offre dans la page précédente
        if (offreDetailsController != null) {
            offreDetailsController.refreshOffreDetails(currentOffre);
        }

        // ✅ Fermer la fenêtre après modification
        Stage stage = (Stage) titreField.getScene().getWindow();
        stage.close();
    }


    @FXML
    private void handleAnnuler() {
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
