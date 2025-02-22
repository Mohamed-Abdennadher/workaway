package controllers.offreManagement.representative;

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
import java.util.Optional;

public class RepresentantModifierOffreController {

    @FXML
    private TextField titreField, salaireField, localisationField, nbrEmployesField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private ComboBox<Type_contrat> contratComboBox;
    @FXML
    private DatePicker datePubField, dateExpField;
    @FXML
    private Button modifierButton, annulerButton;
    @FXML
    private VBox modifierOffrePage;
    @FXML
    private AnchorPane rootPane;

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

        // ✅ Pré-remplissage des champs avec les informations existantes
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
        // ✅ Vérification des champs obligatoires
        if (!validateInputs()) {
            return;
        }

        // ✅ Convert validated inputs
        float salaire = Float.parseFloat(salaireField.getText());
        int nbrEmployes = Integer.parseInt(nbrEmployesField.getText());
        LocalDate datePub = datePubField.getValue();
        LocalDate dateExp = dateExpField.getValue();

        // ✅ Demande de confirmation avant modification
        Optional<ButtonType> confirmation = showAlert("Confirmation", "Voulez-vous vraiment modifier cette offre ?", Alert.AlertType.CONFIRMATION);
        if (confirmation.isEmpty() || confirmation.get() != ButtonType.OK) return;

        // ✅ Mise à jour des valeurs de l'offre
        currentOffre.setTitre_offre(titreField.getText());
        currentOffre.setDescription(descriptionField.getText());
        currentOffre.setSalaire(salaire);
        currentOffre.setType_contrat(contratComboBox.getValue());
        currentOffre.setLocalisation(localisationField.getText());
        currentOffre.setDate_pub(datePub.atStartOfDay());
        currentOffre.setDate_exp(dateExp.atStartOfDay());
        currentOffre.setNbr_employes_requis(nbrEmployes);

        // ✅ Mise à jour en base de données
        offerService.modifier(currentOffre);

        // ✅ Affichage du message de succès
        showAlert("Succès", "L'offre a été modifiée avec succès !", Alert.AlertType.INFORMATION);

        // ✅ Retourner à la page des détails de l'offre après mise à jour
        returnToOffreDetailsPage();
    }

    @FXML
    private void handleAnnuler() {
        returnToOffreDetailsPage();
    }

    /**
     * ✅ Vérifie la validité des champs avant la mise à jour.
     */
    private boolean validateInputs() {
        if (titreField.getText().isEmpty() || descriptionField.getText().isEmpty() || salaireField.getText().isEmpty()
                || contratComboBox.getValue() == null || localisationField.getText().isEmpty()
                || datePubField.getValue() == null || dateExpField.getValue() == null
                || nbrEmployesField.getText().isEmpty()) {

            showAlert("Erreur", "Tous les champs doivent être remplis.", Alert.AlertType.ERROR);
            return false;
        }

        // ✅ Vérification du salaire (doit être un nombre positif)
        try {
            float salaire = Float.parseFloat(salaireField.getText());
            if (salaire < 0) {
                showAlert("Erreur", "Le salaire doit être un nombre positif.", Alert.AlertType.ERROR);
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Le salaire doit être un nombre valide.", Alert.AlertType.ERROR);
            return false;
        }

        // ✅ Vérification du nombre d'employés requis
        try {
            int nbrEmployes = Integer.parseInt(nbrEmployesField.getText());
            if (nbrEmployes < 1) {
                showAlert("Erreur", "Le nombre d'employés requis doit être d'au moins 1.", Alert.AlertType.ERROR);
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Le nombre d'employés doit être un entier valide.", Alert.AlertType.ERROR);
            return false;
        }

        // ✅ Vérification des dates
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

    /**
     * ✅ Affiche une alerte de confirmation ou d'erreur.
     */
    private Optional<ButtonType> showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        return alert.showAndWait();
    }

    /**
     * ✅ Retourne à la page des détails de l'offre après modification.
     */
    private void returnToOffreDetailsPage() {
        try {
            System.out.println("✅ Returning to RepresentantOffreDetails.fxml...");

            RepresentantOffreDetailsController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/offreManagement/G_B_RepresentantOffreDetails.fxml"
            );

            if (controller != null) {
                controller.setOffreDetails(currentOffre);
                System.out.println("✅ Offer details updated and returned: " + currentOffre.getTitre_offre());
            } else {
                System.out.println("❌ Error: Controller is NULL while returning!");
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Could not load RepresentantOffreDetails.fxml!");
            e.printStackTrace();
        }
    }
}
