package controllers.auth;
import javafx.scene.layout.AnchorPane;
import utils.UI.SceneSwitch;

import java.io.IOException;

public class Parent_Login_SignUp {

    @javafx.fxml.FXML
    private AnchorPane Router;

    public void initialize() {
        try {
            SceneSwitch.switchScene(Router, "/interfaces/auth/Login.fxml");
        }catch (IOException e){
            e.printStackTrace();
        }
    }
}
