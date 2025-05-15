package controllers.userManagement.admin;

import entities.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import service.UserService;
import utils.FormValidation;
import utils.UI.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ADMINUserManagement {
    @javafx.fxml.FXML
    private Button enableBTN;
    @javafx.fxml.FXML
    private RadioButton disableInput;
    @javafx.fxml.FXML
    private AnchorPane ADMINUserManagementPane;
    @javafx.fxml.FXML
    private Label nameOutput;
    @javafx.fxml.FXML
    private ListView<User> usersListView;
    @javafx.fxml.FXML
    private Label activeOutput;
    @javafx.fxml.FXML
    private Pane userDetailsPane;
    @javafx.fxml.FXML
    private DatePicker disableDateInput;
    @javafx.fxml.FXML
    private Label surnameOutput;
    @javafx.fxml.FXML
    private Label disabledOutput;
    @javafx.fxml.FXML
    private Label ageOutput;
    @javafx.fxml.FXML
    private Label phoneOutput;
    @javafx.fxml.FXML
    private Label noUserSelectedLabel;
    @javafx.fxml.FXML
    private Label emailOutput;
    @javafx.fxml.FXML
    private Pane userDisabledPane;
    @javafx.fxml.FXML
    private Label bioOutput;

    private UserService userService = UserService.getInstance();
    @javafx.fxml.FXML
    private Label disabledText;
    @javafx.fxml.FXML
    private Pane nonDisabledPane;
    private User selectedUser;
    @javafx.fxml.FXML
    private Button disableBTN;
    @javafx.fxml.FXML
    private Label dateInputError;
    @javafx.fxml.FXML
    private Label loadingLabel;
    @javafx.fxml.FXML
    private StackPane loadingStack;
    @javafx.fxml.FXML
    private ImageView imageOutput;
    @javafx.fxml.FXML
    private StackPane imageStack;
    @javafx.fxml.FXML
    private Label totalUsersOutput;

    @FXML
    private TextField searchField;



    public void initialize() {
        // Initial UI setup
        dateInputError.setVisible(false);
        userDetailsPane.setVisible(false);
        noUserSelectedLabel.setVisible(true);
        disableDateInput.setVisible(false);
        disableBTN.setVisible(false);
        loadingLabel.setVisible(true);

        // Set up loading animation
        LoadingIndicator loadingAnimation = new LoadingIndicator(10, Color.PURPLE, 2, 1);
        loadingAnimation.start();
        loadingStack.getChildren().add(loadingAnimation.loadingArc);
        loadingStack.setVisible(true);

        // Initialize search field listener first (on JavaFX thread)
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (usersListView.getItems() != null) {
                filterUsersByName(newValue, FXCollections.observableArrayList(usersListView.getItems()));
            }
        });

        // Run background task to fetch users
        CompletableFuture.runAsync(() -> {
            try {
                // Background operations
                List<User> userList = userService.findAll();
                long activeUsers = userService.getActiveUsers();

                // Debug output
                System.out.println("activeUsers: " + activeUsers);
                System.out.println("Task finished in background thread!");

                // Create observable list from results
                ObservableList<User> updatableUsersList = FXCollections.observableArrayList(userList);

                // Update UI on JavaFX thread
                Platform.runLater(() -> {
                    try {
                        // Update list view
                        usersListView.setItems(updatableUsersList);
                        usersListView.setCellFactory(_ -> new UserListViewCellDesign());

                        // Update statistics
                        totalUsersOutput.setText(String.valueOf(updatableUsersList.size()));
                        activeOutput.setText(String.valueOf(activeUsers));

                        // Hide loading indicators
                        loadingLabel.setVisible(false);
                        loadingStack.setVisible(false);
                    } catch (Exception e) {
                        System.err.println("Error updating UI: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                System.err.println("Error loading users: " + e.getMessage());
                e.printStackTrace();

                // Show error on JavaFX thread
                Platform.runLater(() -> {
                    loadingLabel.setText("Error loading users");
                    loadingStack.setVisible(false);
                });
            }
        });
    }

    private void filterUsersByName(String searchText, ObservableList<User> fullUserList) {
        if (searchText == null || searchText.trim().isEmpty()) {
            usersListView.setItems(fullUserList);
            return;
        }

        String lowerCaseFilter = searchText.toLowerCase();

        List<User> filteredUsers = fullUserList.stream()
                .filter(user -> user.getName().toLowerCase().contains(lowerCaseFilter))
                .toList();

        usersListView.setItems(FXCollections.observableArrayList(filteredUsers));
    }


    @javafx.fxml.FXML
    public void onDisableInputClick(ActionEvent actionEvent) {
        if (disableInput.isSelected()) {
            disableDateInput.setVisible(true);
            disableBTN.setVisible(true);
            disableDateInput.requestFocus();
            disableBTN.setVisible(true);
        }else {
            disableDateInput.setVisible(false);
            disableBTN.setVisible(false);

        }
    }

    @javafx.fxml.FXML
    public void onUserInListClick(javafx.scene.input.MouseEvent mouseEvent) {
        dateInputError.setVisible(false);
        selectedUser = (User) usersListView.getSelectionModel().getSelectedItem();

        Platform.runLater(()->{
            if (selectedUser != null) {
                showUserDetails(selectedUser);
            }
            else {
                noUserSelectedLabel.setVisible(true);
            }
        });

    }


    public void showUserDetails(User selectedUser) {
        userDetailsPane.setVisible(true);

        NodeAnimation.FadeInEffect(userDetailsPane);
        System.out.println(selectedUser);
        noUserSelectedLabel.setVisible(false);
        if (selectedUser.getProfilePhoto() != null) {
            imageOutput.setImage(ImageConverter.convertToImage(selectedUser.getProfilePhoto()));
            imageOutput.setFitWidth(100);
            imageOutput.setFitHeight(100);
            imageOutput.setPreserveRatio(true);
        }else {
            imageOutput.setImage(new Image("/assets/images/profilePic.png"));
        }
        Circle clip = new Circle(50, 50, 50); // CenterX, CenterY, Radius
        imageStack.setClip(clip);
        nameOutput.setText(selectedUser.getName());
        surnameOutput.setText(selectedUser.getSurname());
        ageOutput.setText(String.valueOf(selectedUser.getAge()));
        bioOutput.setText(selectedUser.getBio());
        emailOutput.setText(selectedUser.getEmail());
        phoneOutput.setText(selectedUser.getPhoneNumber());

        if (selectedUser.isDisabled()) {
            userDisabledPane.setVisible(true);
            disabledOutput.setText(selectedUser.getTimeDisabled().toString());
            nonDisabledPane.setVisible(false);
        }
        else {
            userDisabledPane.setVisible(false);
            nonDisabledPane.setVisible(true);
            disableBTN.setVisible(false);
            disableDateInput.setVisible(false);
            disableInput.setSelected(false);
        }


    }

    @javafx.fxml.FXML
    public void onDisableBTNClick(ActionEvent actionEvent) {
        FormValidation.isRequired(disableDateInput.getEditor().getText());
        boolean valid = !disableDateInput.getEditor().getText().isEmpty() && disableInput.isSelected() && disableDateInput.getValue().atStartOfDay().isAfter(LocalDateTime.now());
        System.out.println(valid);
        if (valid) {
            boolean confirm = ConfirmationDialog.confirm("Confirmation", "You are going to disable user" + selectedUser.getName(), "Yes");
            System.out.println(confirm);
            if (confirm) {

                userService.disableUser(selectedUser, disableDateInput.getValue().atStartOfDay());
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirmation");
                alert.setHeaderText("user diabled until" + disableDateInput.getEditor().getText());

                nonDisabledPane.setVisible(false);
                userDisabledPane.setVisible(true);
                userDisabledPane.setVisible(true);
                disabledOutput.setText(selectedUser.getTimeDisabled().toString());

            }

        }else{
            dateInputError.setVisible(true);
            dateInputError.setText("Please enter a valid date");
            dateInputError.requestFocus();
        }
    }

    @javafx.fxml.FXML
    public void onEnableBTNClick(ActionEvent actionEvent) {
        boolean confirm = ConfirmationDialog.confirm("Confirmation", "You are going to disable user" + selectedUser.getName(), "Yes");
        if (confirm) {
            userService.enableUser(selectedUser);
            System.out.println("enabled");
            userDisabledPane.setVisible(false);
            nonDisabledPane.setVisible(true);
        }

    }
}
