package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.AuthService;

import java.io.IOException;

public class MainFX extends Application {

    public static void main(String[] args) {
        launch(args);
    }


    @Override
    public void start(Stage primaryStage) {

        try{
            FXMLLoader loader ;
            if (AuthService.getInstance().autoAuthenticate()!=null){
                loader = new FXMLLoader(getClass().getResource("/interfaces/Base_Window.fxml"));
                primaryStage.setTitle("Workaway");
            }else{
                loader = new FXMLLoader(getClass().getResource("/interfaces/auth/Parent_Login_SignUp.fxml"));
                primaryStage.setTitle("Login");
            }
            Parent root = loader.load();
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setOnCloseRequest(event -> {
                event.consume(); // Prevent default close action
                AuthService.getInstance().logOff();
                primaryStage.close();
            });
            primaryStage.show();
        }catch (IOException e){
            System.out.println(e.getMessage());
        }
    }

}
