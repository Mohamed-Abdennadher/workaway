package controllers.entretienManagement;

import entities.Entreprise;
import entities.Entretien;
import entities.User;
import entities.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import service.EntrepriseService;
import service.EntretienService;
import service.UserServise;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static utils.UI.AlertHelper.showAlert;

public class EntretienController {

    private final EntrepriseService entrepriseService = new EntrepriseService();
    private final UserServise userService = new UserServise();
    private final EntretienService entretienService = new EntretienService();

    @FXML
    private ListView<String> entretienListView;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<LocalTime> timePicker;

    @FXML
    private ComboBox<String> entretienTypeComboBox;

    @FXML
    private Button scheduleButton, refreshButton;
    @FXML
    private Button deleteButton;

    @FXML
    public void initialize() {
        timePicker.getItems().addAll(
                LocalTime.of(9, 0), LocalTime.of(10, 0),
                LocalTime.of(11, 0), LocalTime.of(14, 0),
                LocalTime.of(15, 0), LocalTime.of(16, 0)
        );
        timePicker.setValue(LocalTime.of(9, 0));

        entretienTypeComboBox.getItems().addAll("Présentiel", "En ligne");
        entretienTypeComboBox.setValue("Présentiel");

        loadInterviews();
    }

    @FXML
    private void scheduleEntretien() {
        String selectedItem = entretienListView.getSelectionModel().getSelectedItem();

        if (selectedItem == null || datePicker.getValue() == null || timePicker.getValue() == null || entretienTypeComboBox.getValue() == null) {
            showAlert("Erreur", "Veuillez sélectionner un utilisateur, une offre, une date et une heure !");
            return;
        }

        String[] parts = selectedItem.split(" \\| ");
        if (parts.length < 2) {
            showAlert("Erreur", "Format de la liste invalide !");
            return;
        }

        String userName = parts[0].split(": ")[1].trim();

        if (!parts[1].contains("Offre: ")) {
            showAlert("Format invalide", "Impossible d'extraire l'ID de l'offre !");
            return;
        }

        int offerId;
        try {
            offerId = Integer.parseInt(parts[1].split(": ")[1].trim());
        } catch (NumberFormatException e) {
            showAlert("Erreur", "L'ID de l'offre n'est pas valide !");
            return;
        }

        LocalDateTime selectedDateTime = LocalDateTime.of(datePicker.getValue(), timePicker.getValue());
        String entretienType = entretienTypeComboBox.getValue();

        Entretien entretien = new Entretien(userName, offerId, selectedDateTime, entretienType);
        entretien.setStatus("Scheduled");

        boolean added = entretienService.ajouterEntretien(entretien);

        if (!added) {
            // 🚨 Show alert if entretien already exists
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Entretien Existant");
            alert.setHeaderText("Cet utilisateur a déjà un entretien prévu pour cette offre.");
            alert.setContentText("Voulez-vous modifier l'entretien existant ?");

            if (alert.showAndWait().get() == ButtonType.OK) {
                modifyExistingEntretien(userName, offerId, selectedDateTime, entretienType);
            }
        }

        // ✅ Ensure list updates after adding or modifying
        loadInterviews();
    }

    // ✅ Modify existing entretien and update list
    private void modifyExistingEntretien(String userName, int offerId, LocalDateTime newDateTime, String newType) {
        Entretien entretien = entretienService.getEntretienByUserAndOffer(userName, offerId);
        if (entretien != null) {
            entretien.setDateEntretien(newDateTime);
            entretien.setType(newType);
            entretienService.modifierEntretien(entretien);
            loadInterviews(); // ✅ Refresh the list after modifying
        } else {
            showAlert("Erreur", "Impossible de modifier l'entretien existant.");
        }
    }



    @FXML
    private void loadInterviews() {
        entretienListView.getItems().clear();

        User loggedInUser = UserSession.getInstance().getUser();
        if (loggedInUser == null) {
            showAlert("Erreur", "Aucun utilisateur connecté.");
            return;
        }

        Entreprise entreprise = entrepriseService.getByUserId(loggedInUser.getId());
        if (entreprise == null) {
            showAlert("Erreur", "L'utilisateur ne représente pas une entreprise.");
            return;
        }

        List<Entretien> entretiens = entretienService.getUsersForEntretien(entreprise.getId_entreprise());

        if (entretiens.isEmpty()) {
            entretienListView.getItems().add("Aucun entretien prévu.");
            return;
        }

        for (Entretien entretien : entretiens) {
            if (entretien.getUserName() == null || entretien.getUserName().trim().isEmpty()) {
                continue;
            }

            // ✅ Convert placeholder date back to "Non défini" in UI
            String date = (entretien.getDateEntretien() != null && !entretien.getDateEntretien().toLocalDate().toString().equals("2000-01-01"))
                    ? entretien.getDateEntretien().toLocalDate().toString()
                    : "Non défini";

            String time = (entretien.getDateEntretien() != null && !entretien.getDateEntretien().toLocalTime().toString().equals("00:00:00"))
                    ? entretien.getDateEntretien().toLocalTime().toString()
                    : "Non défini";

            String type = (entretien.getType() != null) ? entretien.getType() : "Non défini";

            String item = "Utilisateur: " + entretien.getUserName() +
                    " | Offre: " + entretien.getOfferId() +
                    " | Statut: " + entretien.getStatus() +
                    " | Type: " + type +
                    " | Date: " + date +
                    " | Heure: " + time;

            entretienListView.getItems().add(item);
        }
    }







    @FXML
    private void supprimerEntretien() {
        String selectedItem = entretienListView.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {
            showAlert("Erreur", "Veuillez sélectionner un entretien à supprimer !");
            return;
        }

        String[] parts = selectedItem.split(" \\| ");
        if (parts.length < 3) {
            showAlert("Erreur", "Format incorrect de l'entretien sélectionné !");
            return;
        }

        String userName = parts[0].split(": ")[1].trim();

        int offerId;
        try {
            offerId = Integer.parseInt(parts[1].split(": ")[1].trim());
        } catch (NumberFormatException e) {
            showAlert("Erreur", "L'ID de l'offre n'est pas valide !");
            return;
        }

        // ✅ Show confirmation alert before deleting
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmer la Suppression");
        alert.setHeaderText("Voulez-vous vraiment supprimer cet entretien ?");
        alert.setContentText("Cette action est irréversible.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            entretienService.supprimerEntretien(userName, offerId);
            loadInterviews(); // ✅ Refresh the list after deletion
        }
    }



    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }



}
