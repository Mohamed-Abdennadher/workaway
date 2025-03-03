package controllers.userManagement.user;

import controllers.UI.FollowCard;
import controllers.UI.PostCard;
import entities.Entreprise;
import entities.PostOfferCard;
import entities.User;
import entities.UserSession;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import service.UserFeedServise;
import service.UserService;
import utils.UI.LoadingIndicator;
import utils.UI.SceneSwitch;
import utils.UI.UserListViewCellDesign;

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


        CompletableFuture.supplyAsync(() -> userFeedService.fetchFeedByUser())
                .thenAccept(feed -> {
                    // Update the UI on the JavaFX Application Thread
                    Platform.runLater(() -> {
                        if (!feed.isEmpty()) {
                            ObservableList<PostOfferCard> observableFeed = FXCollections.observableArrayList(feed);
                            for (PostOfferCard postOffer : observableFeed) {
                                PostCard postcard = SceneSwitch.addScene(FeedPage,"/interfaces/UI/PostCard.fxml");
                                assert postcard != null;
                                postcard.setEntEmail(postOffer.getEntrepriseName());
                                postcard.setTitle(postOffer.getTitle());
                                postcard.setDescription(postOffer.getDescription());
                                postcard.setPostDate(postOffer.getDatePub().toString());
                                postcard.setEntName(postOffer.getEntrepriseName());
                            }
                        }
                        else{
                            Label label = new Label("Follow some Entreprises that interest you to get their latest events and job offers... ");
                            label.setWrapText(true);
                            FeedPage.getChildren().add(label);
                        }

                            loadingStack.setVisible(false);
                    });
                })
                .exceptionally(ex -> {
                    // Handle any exceptions
                    ex.printStackTrace();
                    return null;
                });


        }
    }

