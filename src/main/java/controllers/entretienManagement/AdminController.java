package controllers.entretienManagement;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import service.EntretienService;

import java.util.List;

public class AdminController {

    private final EntretienService entretienService = new EntretienService();

    @FXML
    private ListView<String> entretienListView;

    @FXML
    private Button refreshButton;

    @FXML
    public void initialize() {
        loadAllEntretiens();
    }

    @FXML
    private void loadAllEntretiens() {
        entretienListView.getItems().clear();
        List<String> entretiens = entretienService.getAllEntretiensForAdmin();

        if (entretiens.isEmpty()) {
            entretienListView.getItems().add("Aucun entretien trouvé.");
            return;
        }

        entretienListView.getItems().addAll(entretiens);
    }
}
