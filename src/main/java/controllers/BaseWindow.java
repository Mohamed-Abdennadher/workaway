package controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import utils.UI.SceneSwitch;

public class BaseWindow {

    @javafx.fxml.FXML
    private AnchorPane mainRouter;

    public void initialize(){
        SceneSwitch.addScene(mainRouter,"/Profile_Details.fxml");

    }

}
