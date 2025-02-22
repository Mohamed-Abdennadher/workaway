package controllers.auth;
import entities.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import service.AuthService;
import utils.UI.SceneSwitch;
import utils.UserDevice;

import java.io.IOException;

public class Parent_Login_SignUp {
        public static double width = UserDevice.screenWidth*0.68;
        public static double height = UserDevice.screenHeight*0.68;

    @javafx.fxml.FXML
    private Pane Router;

    public void initialize() {
            System.out.println("Parent Login_SignUp");
            SceneSwitch.addScene(Router, "/interfaces/auth/Login.fxml");
    }


}
