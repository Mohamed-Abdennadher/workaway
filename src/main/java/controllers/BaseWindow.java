package controllers;

import entities.UserSession;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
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
    @FXML
    private Label profileName;
    @FXML
    private Label profileSurname;
    @FXML
    private HBox profileCont;
    @FXML
    private ImageView profilePicCont;
    @FXML
    private Button ButtonCalendar;

    public void initialize(){
        SceneSwitch.addScene(mainRouter, "/interfaces/userManagement/ADMIN_User_Management.fxml");
        profileName.setText(UserSession.getInstance().getUser().getName());
        profileSurname.setText(UserSession.getInstance().getUser().getSurname());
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
    public void onProfileContClick(Event event) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/userManagement/Profile_Details.fxml");
    }
    @FXML
    public void Go_visa(ActionEvent actionEvent) throws IOException {
        String userInfo = UserSession.getInstance().getUser().toString().toLowerCase();
        System.out.println("DEBUG: User Info: " + userInfo);

        if (userInfo.contains("admin") || userInfo.contains("representant")) {

            SceneSwitch.switchScene(mainRouter, "/interfaces/visaManagement/afficherVisa.fxml");
        } else {

            SceneSwitch.switchScene(mainRouter, "/interfaces/visaManagement/ajouterVisa.fxml");
        }
    }

    @FXML
    public void Go_cv(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/candidatureManagement/ajouterCandidature.fxml");

    }


    @FXML
    public void Go_Calendar(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/eventManagement/Calendar.fxml");

    }


}
