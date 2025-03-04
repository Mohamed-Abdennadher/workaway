    package controllers.entretienManagement;

    import entities.Entreprise;
    import entities.Entretien;
    import entities.User;
    import entities.UserSession;
    import javafx.collections.FXCollections;
    import javafx.collections.ObservableList;
    import javafx.fxml.FXML;
    import javafx.scene.control.*;
    import service.EntrepriseService;
    import service.EntretienService;
    import service.UserService;

    import java.time.LocalDate;
    import java.time.LocalDateTime;
    import java.time.LocalTime;
    import java.util.Comparator;
    import java.util.List;
    import java.util.stream.Collectors;

    import static utils.UI.AlertHelper.showAlert;

    public class EntretienController {

        private final EntrepriseService entrepriseService = new EntrepriseService();
        private final UserService userService = new UserService();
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
        private ComboBox<String> sortComboBox; // ✅ Correct - specify the type

        @FXML
        private TextField searchField;


        private ObservableList<String> allEntretiens = FXCollections.observableArrayList();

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

            // Initialize sorting options
            sortComboBox.getItems().addAll("Date: Croissante", "Date: Décroissante");
            sortComboBox.setOnAction(event -> sortEntretiens());

            loadInterviews();

            // Enable real-time search
            searchField.textProperty().addListener((observable, oldValue, newValue) -> filterEntretiens(newValue));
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

            allEntretiens.setAll(entretiens.stream().map(this::formatEntretien).collect(Collectors.toList()));
            entretienListView.setItems(allEntretiens);
        }

        private String formatEntretien(Entretien entretien) {
            String date = (entretien.getDateEntretien() != null) ? entretien.getDateEntretien().toLocalDate().toString() : "Non défini";
            String time = (entretien.getDateEntretien() != null) ? entretien.getDateEntretien().toLocalTime().toString() : "Non défini";
            String type = (entretien.getType() != null) ? entretien.getType() : "Non défini";

            return "Utilisateur: " + entretien.getUserName() +
                    " | Entreprise: " + entretien.getOfferId() + // Adjust if needed
                    " | Statut: " + entretien.getStatus() +
                    " | Type: " + type +
                    " | Date: " + date +
                    " | Heure: " + time;
        }

        private void filterEntretiens(String searchText) {
            if (searchText == null || searchText.isEmpty()) {
                entretienListView.setItems(allEntretiens);
                return;
            }

            List<String> filteredList = allEntretiens.stream()
                    .filter(entretien -> entretien.toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());

            entretienListView.setItems(FXCollections.observableArrayList(filteredList));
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

        private void sortEntretiens() {
            String selectedSort = (String) sortComboBox.getValue(); // ✅ Cast explicitly
            if (selectedSort == null) return;

            Comparator<String> comparator = Comparator.comparing(entretien -> {
                String[] parts = entretien.split("\\| Date: ");
                if (parts.length < 2) return ""; // Handle cases where format is incorrect
                String datePart = parts[1].split("\\|")[0].trim();
                return datePart.equals("Non défini") ? "" : datePart;
            });

            if (selectedSort.equals("Date: Décroissante")) {
                comparator = comparator.reversed();
            }

            List<String> sortedList = allEntretiens.stream().sorted(comparator).collect(Collectors.toList());
            entretienListView.setItems(FXCollections.observableArrayList(sortedList));
        }


    }
