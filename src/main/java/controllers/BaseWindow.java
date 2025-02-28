package controllers;

import controllers.auth.Parent_Login_SignUp;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import service.AuthService;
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
    @FXML
    private Pane MiniProfileCont;
    @FXML
    private HBox logOutBTN;
    @FXML
    private HBox HomeBTN;

    private User user = UserSession.getInstance().getUser();

    public void initialize() throws IOException {
        if (user.getRoles().contains(Role.ADMIN)){
            SceneSwitch.addScene(mainRouter, "/interfaces/userManagement/ADMIN_User_Management.fxml");
        }
        else if (user.getRoles().contains(Role.USER)){
            SceneSwitch.addScene(mainRouter, "/interfaces/userManagement/HomePageUser.fxml");
        }
        SceneSwitch.switchScene(MiniProfileCont,"/interfaces/MiniProfileContainer.fxml");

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

    public void Go_cv(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/candidatureManagement/ajouterCandidature.fxml");
    }

    @FXML
    public void onLogOutBTNClick(Event event) throws IOException {
        AuthService.getInstance().logOff();
        Stage stage =SceneSwitch.setWindow("/interfaces/auth/Parent_Login_SignUp.fxml","Login", Parent_Login_SignUp.width,Parent_Login_SignUp.height);

        SceneSwitch.closeWindow(mainRouter.getScene().getWindow());
        stage.initStyle(StageStyle.UNDECORATED);
        stage.show();
    }

    @FXML
    public void onHomeClick(Event event) throws IOException {
        SceneSwitch.switchScene(mainRouter,"/interfaces/userManagement/homePageUser.fxml");
    }


    @FXML
    public void Go_Calendar(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/eventManagement/Calendar.fxml");

    }


}
