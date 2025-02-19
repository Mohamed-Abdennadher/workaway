package controllers.visaManagement.admin;

import entities.Visa;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import service.ServiceVisa;

public class decisionVisa {

    @FXML
    private Button approveButton;

    @FXML
    private Button rejectButton;

    private final ServiceVisa serviceVisa = new ServiceVisa();
    private Visa visa;

    public void setVisa(Visa visa) {
        this.visa = visa;
    }

    @FXML
    private void approuverVisa() {
        if (visa != null) {
            visa.setStatus("APPROVED");
            serviceVisa.modifier(visa);
            fermerFenetre();
        }
    }

    @FXML
    private void rejeterVisa() {
        if (visa != null) {
            visa.setStatus("REJECTED");
            serviceVisa.modifier(visa);
            fermerFenetre();
        }
    }

    private void fermerFenetre() {
        Stage stage = (Stage) approveButton.getScene().getWindow();
        stage.close();
    }
}
