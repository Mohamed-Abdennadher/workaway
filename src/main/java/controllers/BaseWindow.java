package controllers;

import controllers.auth.Parent_Login_SignUp;
import controllers.entrepriseManagement.representative.RepresentantStatistiquesController;
import entities.Offre;
import entities.User;
import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import entities.UserSession;
import enums.Role;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import service.AuthService;
import service.EntrepriseService;
import service.OfferService;
import service.UserService;
import utils.UI.NodeAnimation;
import utils.UI.PlaySound;
import utils.UI.SceneSwitch;
import javafx.fxml.FXML;
import utils.UserDevice;
import utils.WebSocketConnection;


import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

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
    private HBox usersListBTN;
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
    @javafx.fxml.FXML
    private Pane notificationCont;
    @javafx.fxml.FXML

    private Label notifTitle;
    @javafx.fxml.FXML
    private Label notifContent;

    @javafx.fxml.FXML
    private AnchorPane subMenuUsers;
    @javafx.fxml.FXML
    private VBox userVBox;

    private User user = UserSession.getInstance().getUser();
    @FXML
    private HBox statsBTN;
    @FXML
    private Button buttonEn1;
    @FXML
    private Button ButtonCalendar;
    @FXML
    private HBox UserManagementBTN;
    @FXML
    private Button buttonRec;


    public AnchorPane getMainRouter() {
        return mainRouter;
    }

    private void handleMessage(String message) {
        notificationCont.setVisible(true);
        NodeAnimation.FadeInEffect(notificationCont);
        System.out.println("Processing received message: " + message);

        String[] parts = message.split("\\|");
        if (parts[0].equals("users")) {
            User user = UserService.getInstance().findById(parts[2]);

            if ("INSERT".equals(parts[1])) {
                notifTitle.setText("New User Joined!");
                notifContent.setText(user.getName() + " " + user.getSurname() + " has joined the app!");
            } else if ("DELETE".equals(parts[1])) {
                notifTitle.setText("User Left the App");
                notifContent.setText("A user has removed their account from the app!");
            }
        }
        if (parts[0].equals("offre")) {
            OfferService offerService = new OfferService();
            Offre offre = offerService.getById(Integer.valueOf(parts[2]));
            notifTitle.setText("New Offre Added!");
            notifContent.setText(offre.getTitre_offre()+ "   " + offre.getType_contrat());
        }
        PlaySound.throwSound("/assets/audio/notif.wav");

        Executors.newSingleThreadScheduledExecutor().schedule(() ->
                        Platform.runLater(() -> NodeAnimation.FadeOutEffect(notificationCont)),
                4, TimeUnit.SECONDS
        );
    }
    public void initialize() throws IOException {
        subMenuUsers.setVisible(false);
        System.out.println(user.getRoles());
        notificationCont.setVisible(false);
        if (user.getRoles().contains(Role.ADMIN)){
            HomeBTN.setVisible(false);
            System.out.println("admin works");
            SceneSwitch.addScene(mainRouter, "/interfaces/userManagement/ADMIN_User_Management.fxml");
        }
        else if (user.getRoles().contains(Role.USER)){
            System.out.println("user works");
            SceneSwitch.addScene(mainRouter, "/interfaces/userManagement/HomePageUser.fxml");
            userVBox.setVisible(false);

        }else{
            RepresentantStatistiquesController repCont =SceneSwitch.addScene(mainRouter, "/interfaces/entrepriseManagement/representantStatistics.fxml");
        }
        System.out.println("nothing works");

        SceneSwitch.switchScene(MiniProfileCont,"/interfaces/MiniProfileContainer.fxml");

        try {
            WebSocketConnection ws = WebSocketConnection.getInstance();
            ws.connect();

            ws.setMessageListener(new WebSocketConnection.MessageListener() {
                @Override
                public void onMessageReceived(String message) {
                    // Handle the message received
                    System.out.println("Received message: " + message);
                    // You can update the UI or handle the message as needed
                    Platform.runLater(() -> {
                        handleMessage(message); // Ensure UI update happens on the JavaFX thread
                    });
                }
            });
            // Keep the program running to receive messages
            Thread.sleep(200); // Adjust the time as needed
        } catch (Exception e) {
            e.printStackTrace();
        }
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
    public void onLogOutBTNClick(Event event) throws IOException, URISyntaxException {
        AuthService.getInstance().logOff();
        WebSocketConnection.getInstance().disconnect();

        Stage stage =SceneSwitch.setWindow("/interfaces/auth/Parent_Login_SignUp.fxml","Login", Parent_Login_SignUp.width,Parent_Login_SignUp.height);

        SceneSwitch.closeWindow(mainRouter.getScene().getWindow());
        stage.initStyle(StageStyle.UNDECORATED);
        stage.show();
    }

    @FXML
    public void onHomeClick(Event event) throws IOException {
        if (user.getRoles().contains(Role.USER)) {
            SceneSwitch.switchScene(mainRouter, "/interfaces/userManagement/homePageUser.fxml");
        }
        if (user.getRoles().contains(Role.REPRESENTATIVE)) {
            RepresentantStatistiquesController repCont = SceneSwitch.switchScene(mainRouter, "/interfaces/entrepriseManagement/representantStatistics.fxml");
            repCont.setPreviousPage("Base");
        }
    }



    @FXML
    public void Go_Calendar(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/eventManagement/Calendar.fxml");

    }


    @FXML
    public void onStatsBTNClick(MouseEvent mouseEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter,"/interfaces/userManagement/statisticsUser.fxml");
    }

    @FXML
    public void onUsersListBTNClick(MouseEvent mouseEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/userManagement/ADMIN_User_Management.fxml");
    }

    @FXML
    public void onUserManagementBTNClick(MouseEvent mouseEvent) {
        subMenuUsers.setVisible(!subMenuUsers.isVisible());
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

    @FXML
    public void Go_Rec(ActionEvent actionEvent) throws IOException {

        SceneSwitch.switchScene(mainRouter, "/interfaces/ReclamationList.fxml");

    }
}