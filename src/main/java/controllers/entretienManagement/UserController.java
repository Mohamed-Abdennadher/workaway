package controllers.entretienManagement;


import javafx.fxml.FXML;
import javafx.scene.control.*;
import service.EntretienService;
import entities.UserSession;
import java.util.List;

public class UserController {

    private final EntretienService entretienService = new EntretienService();

    @FXML
    private ListView<String> entretienListView;

    @FXML
    private Button refreshButton;

    @FXML
    public void initialize() {
        loadUserEntretiens();
    }

    @FXML
    private void loadUserEntretiens() {
        entretienListView.getItems().clear();

        String userId = UserSession.getInstance().getUser().getId();
        List<String> entretiens = entretienService.getEntretiensForUser(userId);

        if (entretiens.isEmpty()) {
            entretienListView.getItems().add("Aucun entretien trouvé.");
        } else {
            entretienListView.getItems().addAll(entretiens);
        }
    }
}
