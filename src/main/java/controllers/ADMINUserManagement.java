package controllers;

import entities.Evenement;
import entities.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import service.UserServise;
import utils.FormValidation;
import utils.UI.ConfirmationDialog;

import java.time.LocalDateTime;
import java.util.List;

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
    private Label activeOutputUser;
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

    private UserServise userServise = UserServise.getInstance();
    @javafx.fxml.FXML
    private Label disabledText;
    @javafx.fxml.FXML
    private Pane nonDisabledPane;
    private User selectedUser;
    @javafx.fxml.FXML
    private Button disableBTN;
    @javafx.fxml.FXML
    private Label dateInputError;


    public void initialize() {
        dateInputError.setVisible(false);

        userDetailsPane.setVisible(false);
        noUserSelectedLabel.setVisible(true);
        disableDateInput.setVisible(false);
        disableBTN.setVisible(false);
        List<User> userList = userServise.findAll();
        ObservableList<User> updatableUsersList = FXCollections.observableArrayList(userList);
        usersListView.setItems(updatableUsersList);
        usersListView.setCellFactory(_ -> new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label nameLabel = new Label(user.getName());
                    Label surnameLabel = new Label(user.getSurname());

                    // Style: Add spacing and align labels properly
                    HBox hBox = new HBox(20, nameLabel, surnameLabel); // 20px spacing
                    setGraphic(hBox);
                }
            }
        });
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
        System.out.println(selectedUser);
        noUserSelectedLabel.setVisible(false);
        userDetailsPane.setVisible(true);

        nameOutput.setText(selectedUser.getName());
        surnameOutput.setText(selectedUser.getSurname());
        ageOutput.setText(String.valueOf(selectedUser.getAge()));
        bioOutput.setText(selectedUser.getBio());
        emailOutput.setText(selectedUser.getEmail());
        phoneOutput.setText(selectedUser.getPhoneNumber());

        if (selectedUser.isDisabled()) {
            userDisabledPane.setVisible(true);
            disabledOutput.setText(selectedUser.getTimeDisabled().toString());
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
        boolean valid = !disableDateInput.getEditor().getText().isEmpty() && disableInput.isSelected();
        System.out.println(valid);
        if (valid) {
            boolean confirm = ConfirmationDialog.confirm("Confirmation", "You are going to disable user" + selectedUser.getName(), "Yes");
            System.out.println(confirm);
            if (confirm) {

                    userServise.disableUser(selectedUser, disableDateInput.getValue().atStartOfDay());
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

    public void onEnableBTNClick(ActionEvent actionEvent) {
        boolean confirm = ConfirmationDialog.confirm("Confirmation", "You are going to disable user" + selectedUser.getName(), "Yes");
        if (confirm) {
                userServise.enableUser(selectedUser);
                System.out.println("enabled");
                userDisabledPane.setVisible(false);
                nonDisabledPane.setVisible(true);
        }

    }
}
