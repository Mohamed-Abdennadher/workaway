package controllers;

import entities.User;
import entities.UserSession;
import javafx.event.Event;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import utils.UI.ImageConverter;
import utils.UI.SceneSwitch;

import java.io.IOException;

public class MiniProfileCont {
    @javafx.fxml.FXML
    private Label profileName;
    @javafx.fxml.FXML
    private Label profileSurname;
    @javafx.fxml.FXML
    private HBox profileCont;
    @javafx.fxml.FXML
    private ImageView profilePicCont;

    private User user = UserSession.getInstance().getUser();

    @javafx.fxml.FXML
    public void onProfileContClick(Event event) throws IOException {
        SceneSwitch.switchScene((AnchorPane)((AnchorPane)((BorderPane)profileCont.getParent().getParent().getParent()).getCenter()).getChildren().getFirst(), "/interfaces/userManagement/Profile_Details.fxml");
    }
    public void initialize() {
        if(user.getProfilePhoto()!=null){
            this.profilePicCont.setImage(ImageConverter.convertToImage(UserSession.getInstance().getUser().getProfilePhoto()));

        }
        else{
            this.profilePicCont.setImage(new Image("/assets/images/profilePic.png"));
        }
        profilePicCont.setFitWidth(50);
        profilePicCont.setFitHeight(50);
        profilePicCont.setPreserveRatio(false); // Forces the image to fill the given dimensions
        profilePicCont.setCache(true);
        profileName.setText(UserSession.getInstance().getUser().getName());
        profileSurname.setText(UserSession.getInstance().getUser().getSurname());
        Circle clip = new Circle(25, 25, 25); // CenterX, CenterY, Radius
        profilePicCont.setClip(clip);
    }
}
