//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package controllers.reclamationManagement;

import entities.Reclamation;
import entities.TraitementReclamation;
import java.time.LocalDateTime;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.VBox;
import service.ReclamationService;
//import service.SMSService;
import service.TraitementReclamationService;

public class TraitementFormController {
    @FXML
    private VBox traitementForm;
    @FXML
    private TextArea commentaireField;
    @FXML
    private Button submitButton;
    @FXML
    private Button retourButton;
    private TraitementReclamationService traitementService = new TraitementReclamationService();
    private ReclamationService recService = new ReclamationService();
    private Reclamation reclamation;
    private String userId;
    private ReclamationListController parentController;

    public TraitementFormController() {
    }

    public void setReclamation(Reclamation reclamation, String userId, ReclamationListController parentController) {
        this.reclamation = reclamation;
        this.userId = userId;
        this.parentController = parentController;
    }

    @FXML
    public void initialize() {
        System.out.println("✅ TraitementFormController chargé avec succès !");
    }



    @FXML
    private void retournerAuFormulaireAjout() {
        if (this.parentController != null) {
            this.parentController.afficherFormulaireAjout();
        }

    }

    private void showSuccess(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText((String)null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText((String)null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
