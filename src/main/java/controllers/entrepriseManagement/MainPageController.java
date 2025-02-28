package controllers.entrepriseManagement;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import utils.UI.SceneSwitch;
import java.io.IOException;

public class MainPageController {

    @FXML
    private AnchorPane baseContainer;

    @FXML
    private void goToAdminPage(ActionEvent event) throws IOException {
        SceneSwitch.switchScene((AnchorPane) baseContainer.getParent(), "/interfaces/entrepriseManagement/B_A_AdminPage.fxml");
    }

    @FXML
    private void goToUtilisateurPage(ActionEvent event) throws IOException {

        SceneSwitch.switchScene((AnchorPane) baseContainer.getParent(), "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml");
    }

    @FXML
    private void handleAncienRepresentant(ActionEvent event) throws IOException {
        SceneSwitch.switchScene((AnchorPane) baseContainer.getParent(), "/interfaces/entrepriseManagement/E_CheckEntreprise.fxml");
    }

    @FXML
    private void handleNouvelleRepresentant(ActionEvent event) throws IOException {
        SceneSwitch.switchScene((AnchorPane) baseContainer.getParent(), "/interfaces/entrepriseManagement/D_AddEntreprise.fxml");
    }

}
