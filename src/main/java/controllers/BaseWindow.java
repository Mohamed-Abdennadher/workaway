package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import utils.UI.SceneSwitch;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;


import java.io.IOException;
public class BaseWindow {

    @javafx.fxml.FXML
    public Button buttonCV;
    @javafx.fxml.FXML
    public Button ButtonVisa;
    @javafx.fxml.FXML
    private AnchorPane mainRouter;
    @javafx.fxml.FXML
    private Button ButtonEvent_0;
    @javafx.fxml.FXML
    private Button ButtonFormation_0;
    @javafx.fxml.FXML
    private Button userNavBTN;
    @javafx.fxml.FXML
    private Button gestionEtrepriseBTN;

    public void initialize(){
        SceneSwitch.addScene(mainRouter,"/ADMIN_User_Management.fxml");
    }


    @javafx.fxml.FXML
    public void GoEvent_0(ActionEvent actionEvent) throws IOException {

        SceneSwitch.switchScene(mainRouter,"/AffichageEvents.fxml");


    }

    @javafx.fxml.FXML
    public void GoFormation_0(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter,"/AffichageFormations.fxml");


    }

    @javafx.fxml.FXML
    public void onUserNavBTNClick(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter,"/ADMIN_User_Management.fxml");
    }

    @FXML
    public void onGestionEntrepriseClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/A_MainPage.fxml"));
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
        SceneSwitch.switchScene(mainRouter,"/ajouterVisa.fxml");
    }

    public void Go_cv(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter,"/ajouterCandidature.fxml");
    }
}
