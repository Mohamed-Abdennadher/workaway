package org.example;

import controllers.BaseWindow;
import controllers.auth.Parent_Login_SignUp;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import service.AuthService;
import utils.UI.SceneSwitch;

import java.io.IOException;

public class MainFX extends Application {

    public static void main(String[] args) {
        launch(args);
    }


    @Override
    public void start(Stage stage) throws IOException {
            if (AuthService.getInstance().autoAuthenticate()!=null){
                stage = SceneSwitch.setWindow("/interfaces/Base_Window.fxml","Dashboard", BaseWindow.width,BaseWindow.height);
                Stage finalStage = stage;
                stage.setOnCloseRequest(event ->{
                        event.consume(); // Prevents the default closing
                        AuthService.getInstance().quitApp();
                        finalStage.close();
                });
                stage.show();
            }
            else {
                System.out.println(Parent_Login_SignUp.width + " " +Parent_Login_SignUp.height);
                stage =SceneSwitch.setWindow("/interfaces/auth/Parent_Login_SignUp.fxml",null, Parent_Login_SignUp.width,Parent_Login_SignUp.height);
                System.out.println(stage==null);
                stage.initStyle(StageStyle.UNDECORATED);
                stage.show();

            }
    }

}
