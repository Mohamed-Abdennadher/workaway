package controllers.userManagement.user;

import controllers.UI.FollowCard;
import controllers.UI.PostCard;
import entities.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import service.UserFeedServise;
import service.UserService;
import utils.UI.LoadingIndicator;
import utils.UI.SceneSwitch;
import utils.UI.UserListViewCellDesign;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HomePage {
    @javafx.fxml.FXML
    private VBox FeedPage;
    private UserFeedServise userFeedService = UserFeedServise.getInstance();
    @javafx.fxml.FXML
    private StackPane loadingStack;
    @javafx.fxml.FXML
    private ScrollPane scrollPane;
    @javafx.fxml.FXML
    private VBox followFeed;
    @javafx.fxml.FXML
    private Button FollowBTN;
    @javafx.fxml.FXML
    private AnchorPane homePage;

    public void initialize() {
        LoadingIndicator loadingAnimation = new LoadingIndicator(10, Color.PURPLE, 2, 1);
        loadingAnimation.start();
        loadingStack.getChildren().add(loadingAnimation.loadingArc);
        loadingStack.setVisible(true);

        VBox.setVgrow(FeedPage, Priority.ALWAYS);
        scrollPane.fitToWidthProperty();


        List<Entreprise> entList = UserService.getInstance().readFollowing(UserSession.getInstance().getUser().getId());

        if (entList!=null) {
            ObservableList<Entreprise> observableEntList = FXCollections.observableArrayList(entList);
            for (Entreprise ent : observableEntList) {
                FollowCard followCard = SceneSwitch.addScene(followFeed,"/interfaces/UI/FollowCard.fxml");
                assert followCard != null;
                followCard.setEntEmail(ent.getEmail_contact());
                followCard.setEntName(ent.getNom_entreprise());

            }
        }
        else {
            Label label = new Label("Follow some Entreprises that interest you");
            label.setWrapText(true);
            followFeed.getChildren().add(label);
        }


        CompletableFuture.runAsync(() ->{

                    List<PostOfferCard> feed= userFeedService.fetchFeedByUser(UserSession.getInstance().getUser());
                    System.out.println(feed);
                    // Use Platform.runLater to ensure UI update happens on the JavaFX Application Thread
                    Platform.runLater(() -> {
                        FeedPage.getChildren().clear();
                        // Clear the old feed from the UI before displaying new one
                        if (!feed.isEmpty()) {
                            for (PostOfferCard postOffer : feed) {
                                PostCard postcard = SceneSwitch.addScene(FeedPage,"/interfaces/UI/PostCard.fxml");
                                assert postcard != null;
                                postcard.setEntEmail(postOffer.getEntrepriseName());
                                postcard.setTitle(postOffer.getTitle());
                                postcard.setDescription(postOffer.getDescription());
                                postcard.setPostDate(postOffer.getDatePub().toString());
                                postcard.setEntName(postOffer.getEntrepriseName());
                            }
                        } else {
                            Label label = new Label("Follow some Entreprises that interest you to get their latest events and job offers... ");
                            label.setWrapText(true);
                            FeedPage.getChildren().add(label);
                        }

                        // Hide the loading spinner once data is loaded
                        loadingStack.setVisible(false);
                    });
                });


        }

    @javafx.fxml.FXML


    public void onFollowBTNClick(ActionEvent actionEvent) throws IOException {
        //SceneSwitch.switchScene((Pane) homePage.getParent(), "/interfaces/entrepriseManagement/B_A_AdminPage.fxml");
    }
}

