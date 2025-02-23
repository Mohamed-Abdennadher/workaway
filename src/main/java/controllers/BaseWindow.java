package controllers;

import entities.User;
import entities.UserSession;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import utils.UI.ImageConverter;
import utils.UI.SceneSwitch;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import utils.UserDevice;


import java.io.IOException;
public class BaseWindow {

    public static double width = UserDevice.screenWidth*0.75;
    public static double height = UserDevice.screenHeight*0.8;

    private User user = UserSession.getInstance().getUser();
    @javafx.fxml.FXML
    public Button buttonCV;
    @javafx.fxml.FXML
    public Button ButtonVisa;
    @javafx.fxml.FXML
    public AnchorPane mainRouter;
    @javafx.fxml.FXML
    private Button ButtonEvent_0;
    @javafx.fxml.FXML
    private Button ButtonFormation_0;
    @javafx.fxml.FXML
    private Button userNavBTN;
    @javafx.fxml.FXML
    private Button gestionEtrepriseBTN;
    @FXML
    private HBox upperPane;

    public void initialize() throws IOException {
        SceneSwitch.switchScene(upperPane,"/interfaces/MiniProfileContainer.fxml");
        SceneSwitch.addScene(mainRouter, "/interfaces/userManagement/ADMIN_User_Management.fxml");

    }



    @javafx.fxml.FXML
    public void GoEvent_0(ActionEvent actionEvent) throws IOException {

        SceneSwitch.switchScene(mainRouter, "/interfaces/eventManagement/AffichageEvents.fxml");


    }

    @javafx.fxml.FXML
    public void GoFormation_0(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/formationManagement/AffichageFormations.fxml");


    }

    @javafx.fxml.FXML
    public void onUserNavBTNClick(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/userManagement/ADMIN_User_Management.fxml");
    }

    @FXML
    public void onGestionEntrepriseClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/A_MainPage.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void Go_visa(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/visaManagement/ajouterVisa.fxml");
    }

    @FXML
    public void Go_cv(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/candidatureManagement/ajouterCandidature.fxml");
    }
}
