package controllers;

import controllers.entrepriseManagement.representative.RepresentantPageController;
import entities.Entreprise;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import service.EntrepriseService;
import utils.UI.SceneSwitch;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;


import java.io.IOException;
import java.util.Set;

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
    public void onProfileContClick(Event event) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/userManagement/Profile_Details.fxml");
    }
    @FXML
    public void Go_visa(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/visaManagement/ajouterVisa.fxml");
    }

    public void Go_cv(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene(mainRouter, "/interfaces/candidatureManagement/ajouterCandidature.fxml");
    }


}
