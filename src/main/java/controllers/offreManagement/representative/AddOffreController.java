package controllers.offreManagement.representative;

import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import entities.Offre;
import enums.Type_contrat;
import service.OfferService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.io.IOException;
import java.time.LocalDateTime;

public class AddOffreController {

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
    private Entreprise entreprise; //  Store the Entreprise object instead of just the ID

    @FXML
    public void initialize() {
        contratComboBox.getItems().setAll(Type_contrat.values());
    }

    // Receive Entreprise details from previous page
    public void setEntrepriseDetails(Entreprise entreprise) {
        this.entreprise = entreprise;
        System.out.println("✅ Entreprise received: " + entreprise.getNom_entreprise() + " (ID: " + entreprise.getId_entreprise() + ")");
    }

    @FXML
    private void handleAjouter() {
        // Validate input fields
        if (titreField.getText().isEmpty() || descriptionField.getText().isEmpty() || salaireField.getText().isEmpty() ||
                contratComboBox.getValue() == null || localisationField.getText().isEmpty() ||
                datePubField.getValue() == null || dateExpField.getValue() == null ||
                nbrEmployesField.getText().isEmpty()) {

            showAlert("Erreur", "Veuillez remplir tous les champs obligatoires.", Alert.AlertType.ERROR);
            return;
        }

        // Ensure salary and number of employees are numeric
        float salaire;
        int nbrEmployes;
        try {
            salaire = Float.parseFloat(salaireField.getText());
            nbrEmployes = Integer.parseInt(nbrEmployesField.getText());
        } catch (NumberFormatException e) {
            showAlert("Erreur", "Le salaire et le nombre d'employés doivent être des nombres.", Alert.AlertType.ERROR);
            return;
        }

        // Debug: Print Entreprise ID before inserting the offer
        if (entreprise == null || entreprise.getId_entreprise() <= 0) {
            showAlert("Erreur", "ID de l'entreprise invalide. Veuillez vérifier.", Alert.AlertType.ERROR);
            return;
        }

        System.out.println("✅ Entreprise ID used for Offer = " + entreprise.getId_entreprise());

        // Create new offer
        Offre newOffre = new Offre();
        newOffre.setTitre_offre(titreField.getText());
        newOffre.setDescription(descriptionField.getText());
        newOffre.setSalaire(salaire);
        newOffre.setType_contrat(contratComboBox.getValue());
        newOffre.setLocalisation(localisationField.getText());
        newOffre.setDate_pub(LocalDateTime.of(datePubField.getValue().getYear(), datePubField.getValue().getMonth(), datePubField.getValue().getDayOfMonth(), 0, 0));
        newOffre.setDate_exp(LocalDateTime.of(dateExpField.getValue().getYear(), dateExpField.getValue().getMonth(), dateExpField.getValue().getDayOfMonth(), 0, 0));
        newOffre.setNbr_employes_requis(nbrEmployes);
        newOffre.setId_entreprise(entreprise.getId_entreprise()); // ✅ Assign entreprise ID

        // Save offer to database
        offerService.ajouter(newOffre);

        showAlert("Succès", "Offre ajoutée avec succès !", Alert.AlertType.INFORMATION);

        // ✅ Return to previous page with Entreprise details
        goBackToRepresentantPage();
    }

    @FXML
    private void handleAnnuler() {
        goBackToRepresentantPage();
    }

    // ✅ Navigate back to RepresentantPage and pass Entreprise details
    private void goBackToRepresentantPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"));
            Parent root = loader.load();

            RepresentantPageController controller = loader.getController();

            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise); // ✅ Pass entreprise details
            } else {
                System.out.println("❌ Controller or Entreprise is NULL in goBackToRepresentantPage()");
            }

            Stage stage = (Stage) titreField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
