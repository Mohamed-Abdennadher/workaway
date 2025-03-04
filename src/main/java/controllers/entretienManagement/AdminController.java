package controllers.entretienManagement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import service.EntretienService;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AdminController {

    private final EntretienService entretienService = new EntretienService();

    @FXML
    private ListView<String> entretienListView;

    @FXML
    private Button refreshButton;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> sortComboBox;

    private ObservableList<String> allEntretiens = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Initialize sorting options
        sortComboBox.getItems().addAll("Date: Croissante", "Date: Décroissante");
        sortComboBox.setOnAction(event -> sortEntretiens());

        loadAllEntretiens();

        // Enable real-time search
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterEntretiens(newValue));
    }
    @FXML
    private void loadAllEntretiens() {
        entretienListView.getItems().clear();
        List<String> entretiens = entretienService.getAllEntretiensForAdmin();

        if (entretiens.isEmpty()) {
            entretienListView.getItems().add("Aucun entretien trouvé.");
            return;
        }

        allEntretiens.setAll(entretiens);
        entretienListView.setItems(allEntretiens);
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

    private void sortEntretiens() {
        String selectedSort = sortComboBox.getValue();
        if (selectedSort == null) return;

        Comparator<String> comparator = Comparator.comparing(entretien -> {
            String datePart = entretien.split("\\| Date: ")[1].split("\\|")[0].trim();
            return datePart.equals("Non défini") ? "" : datePart;
        });

        if (selectedSort.equals("Date: Décroissante")) {
            comparator = comparator.reversed();
        }

        List<String> sortedList = allEntretiens.stream().sorted(comparator).collect(Collectors.toList());
        entretienListView.setItems(FXCollections.observableArrayList(sortedList));
    }
}
