package controllers.offreManagement.representative;

import controllers.entrepriseManagement.representative.RepresentantPageController;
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

public class AddOffreController {

    @FXML
    private TextField titreField, salaireField, localisationField, nbrEmployesField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private ComboBox<Type_contrat> contratComboBox;
    @FXML
    private DatePicker datePubField, dateExpField;

    private OfferService offerService = new OfferService();
    private Entreprise entreprise; // Store the Entreprise object instead of just the ID
    @FXML
    private VBox addOffrePage;
    @FXML
    private AnchorPane rootPane;

    @FXML
    public void initialize() {
        contratComboBox.getItems().setAll(Type_contrat.values());
    }

    // ✅ Receive Entreprise details from previous page
    public void setEntrepriseDetails(Entreprise entreprise) {
        this.entreprise = entreprise;
        System.out.println("✅ Entreprise received: " + entreprise.getNom_entreprise() + " (ID: " + entreprise.getId_entreprise() + ")");
    }

    @FXML
    private void handleAjouter() {
        // ✅ Validate inputs before saving
        if (!validateInputs()) {
            return;
        }

        // ✅ Convert validated inputs
        float salaire = Float.parseFloat(salaireField.getText());
        int nbrEmployes = Integer.parseInt(nbrEmployesField.getText());

        // ✅ Debug: Check entreprise ID before inserting
        if (entreprise == null || entreprise.getId_entreprise() <= 0) {
            showAlert("Erreur", "ID de l'entreprise invalide. Veuillez vérifier.", Alert.AlertType.ERROR);
            return;
        }

        System.out.println("✅ Entreprise ID used for Offer = " + entreprise.getId_entreprise());

        // ✅ Create new offer
        Offre newOffre = new Offre();
        newOffre.setTitre_offre(titreField.getText());
        newOffre.setDescription(descriptionField.getText());
        newOffre.setSalaire(salaire);
        newOffre.setType_contrat(contratComboBox.getValue());
        newOffre.setLocalisation(localisationField.getText());
        newOffre.setDate_pub(datePubField.getValue().atStartOfDay());
        newOffre.setDate_exp(dateExpField.getValue().atStartOfDay());
        newOffre.setNbr_employes_requis(nbrEmployes);
        newOffre.setId_entreprise(entreprise.getId_entreprise()); // ✅ Assign entreprise ID

        // ✅ Save offer to database
        offerService.ajouter(newOffre);

        showAlert("Succès", "Offre ajoutée avec succès !", Alert.AlertType.INFORMATION);

        // ✅ Navigate back to Representant Page
        goBackToRepresentantPage();
    }

    @FXML
    private void handleAnnuler() {
        goBackToRepresentantPage();
    }

    // ✅ Use SceneSwitch for smooth navigation
    private void goBackToRepresentantPage() {
        try {
            System.out.println("✅ Returning to Representant Page...");

            // ✅ Ensure rootPane is correctly set
            if (rootPane == null) {
                System.out.println("❌ Error: rootPane is NULL!");
                return;
            }

            // ✅ Switch scene and pass entreprise details
            RepresentantPageController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"
            );

            // ✅ Pass entreprise details if available
            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise);
                System.out.println("✅ Entreprise data passed back: " + entreprise.getNom_entreprise());
            } else {
                System.out.println("❌ Error: Entreprise data is NULL when going back!");
            }

        } catch (IOException e) {
            showAlert("Erreur", "Échec du retour à la page du représentant.", Alert.AlertType.ERROR);
            System.out.println("❌ Error: Unable to return to Representant Page!");
            e.printStackTrace();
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

    /**
     * ✅ Displays an alert message.
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
