package controllers;

import controllers.auth.Parent_Login_SignUp;
import entities.User;
import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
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
import service.EntrepriseService;
import utils.UI.SceneSwitch;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import utils.UserDevice;


import java.io.IOException;
import java.util.Set;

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
    @FXML
    private Button buttonEn1;
    @FXML
    private Button ButtonCalendar;

    public void initialize() throws IOException {
        SceneSwitch.switchScene(MiniProfileCont,"/interfaces/MiniProfileContainer.fxml");
        SceneSwitch.addScene(mainRouter, "/interfaces/userManagement/HomePageUser.fxml");
        hideGoCvForUser();
    }

    private void hideGoCvForUser() {
        User loggedInUser = UserSession.getInstance().getUser();
        Set<Role> roles = loggedInUser.getRoles();

        if (roles.contains(Role.USER)) {
            if (buttonCV != null) {
                buttonCV.setVisible(false);
            }
        }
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
    public void onGestionEntrepriseClick(ActionEvent event) throws IOException {

        User loggedInUser = UserSession.getInstance().getUser();
        Set<Role> roles = loggedInUser.getRoles();
        EntrepriseService entrepriseService = new EntrepriseService();

        if (roles.contains(Role.ADMIN)) {

            SceneSwitch.switchScene(mainRouter, "/interfaces/entrepriseManagement/B_A_AdminPage.fxml");

        } else if (roles.contains(Role.REPRESENTATIVE)) {

            Entreprise entreprise = entrepriseService.getByUserId(loggedInUser.getId());

            if (entreprise != null) {
                System.out.println("✅ Entreprise found: " + entreprise.getNom_entreprise());


                RepresentantPageController controller = SceneSwitch.switchScene(
                        mainRouter,
                        "/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"
                );


                if (controller != null) {
                    controller.setEntrepriseDetails(entreprise);
                } else {
                    System.out.println("❌ Controller is NULL! Cannot pass entreprise details.");
                }
            } else {
                System.out.println("❌ No entreprise found for this user. Redirecting to User Page.");

                SceneSwitch.switchScene(mainRouter, "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml");
            }

        } else if (roles.contains(Role.USER)) {

            SceneSwitch.switchScene(mainRouter, "/interfaces/offreManagement/I_A_UtilisateurOffres.fxml");

        } else {

            utils.UI.AlertHelper.showAlert("Erreur", "Rôle non reconnu.", javafx.scene.control.Alert.AlertType.ERROR);
        }
    }





    @FXML
    public void Go_visa(ActionEvent actionEvent) throws IOException {
        User loggedInUser = UserSession.getInstance().getUser();
        Set<Role> roles = loggedInUser.getRoles();

        if (roles.contains(Role.ADMIN) || roles.contains(Role.REPRESENTATIVE)) {
            SceneSwitch.switchScene(mainRouter, "/interfaces/visaManagement/afficherVisa.fxml");
        } else {

            SceneSwitch.switchScene(mainRouter, "/interfaces/visaManagement/ajouterVisa.fxml");
        }

    }

    @FXML
    public void Go_cv(ActionEvent actionEvent) throws IOException {
        User loggedInUser = UserSession.getInstance().getUser();
        Set<Role> roles = loggedInUser.getRoles();

        if (roles.contains(Role.ADMIN) || roles.contains(Role.REPRESENTATIVE)) {
            SceneSwitch.switchScene(mainRouter, "/interfaces/candidatureManagement/afficherCandidature.fxml");
        } else {
            SceneSwitch.switchScene(mainRouter, "/interfaces/candidatureManagement/ajouterCandidature.fxml");
        }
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


    @FXML
    public void Go_ent(ActionEvent actionEvent) throws IOException {
        User loggedInUser = UserSession.getInstance().getUser();
        Set<Role> roles = loggedInUser.getRoles();

        if (roles.contains(Role.ADMIN)) {
            // Redirect to Admin Interface
            SceneSwitch.switchScene(mainRouter, "/interfaces/AdminView.fxml");
        } else if (roles.contains(Role.REPRESENTATIVE)) {
            // Redirect to Representative Interface
            SceneSwitch.switchScene(mainRouter, "/interfaces/Entretien.fxml");
        } else if (roles.contains(Role.USER)) {
            // Redirect Users to see their interview responses
            SceneSwitch.switchScene(mainRouter, "/interfaces/UserEntretien.fxml");
        } else {
            // Show alert for unauthorized access
            utils.UI.AlertHelper.showAlert("Accès refusé", "Vous n'avez pas accès à cette fonctionnalité.", javafx.scene.control.Alert.AlertType.ERROR);
        }
    }


}
