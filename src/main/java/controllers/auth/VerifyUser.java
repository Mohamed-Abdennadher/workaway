package controllers.auth;

import controllers.BaseWindow;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import service.AuthService;
import service.UserService;
import utils.TwilioApi;
import utils.UI.SceneSwitch;
import utils.WebSocketConnection;

import java.io.IOException;
import java.net.URISyntaxException;

public class VerifyUser {
    @javafx.fxml.FXML
    private TextField digit5;
    @javafx.fxml.FXML
    private TextField digit1;
    @javafx.fxml.FXML
    private TextField digit2;
    @javafx.fxml.FXML
    private TextField digit3;
    @javafx.fxml.FXML
    private TextField digit4;
    @javafx.fxml.FXML
    private Button registerBTN;
    @javafx.fxml.FXML
    private AnchorPane VerifyPane;

    private User user;
    private AuthService authService = AuthService.getInstance();
    @javafx.fxml.FXML
    private Label errorLabel;

    public void setUser(User user) {
        this.user = user;
    }

    public void initialize(){
        errorLabel.setVisible(false);
        setupTextFieldValidation();
    }

    private void setupTextFieldValidation() {
        // Add input validation and auto-move behavior to each TextField
        restrictToSingleDigit(digit1, digit2);
        restrictToSingleDigit(digit2, digit3);
        restrictToSingleDigit(digit3, digit4);
        restrictToSingleDigit(digit4, digit5);
        restrictToSingleDigit(digit5, null); // No next field for digit5
    }

    private void restrictToSingleDigit(TextField currentField, TextField nextField) {
        // Restrict input to one character
        currentField.lengthProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.intValue() > 1) {
                currentField.setText(currentField.getText().substring(0, 1));
            }
        });

        // Allow only numeric input
        currentField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) { // Only digits allowed
                currentField.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // Auto-move to the next field after input
        currentField.setOnKeyTyped(event -> {
            if (currentField.getText().length() == 1 && nextField != null) {
                nextField.requestFocus();
            }
        });
    }

    @javafx.fxml.FXML
    public void onRegisterClick(ActionEvent actionEvent) throws IOException {

        String code ="" + digit1.getText() + digit2.getText() + digit3.getText() + digit4.getText() + digit5.getText();
        //String status = TwilioApi.VerificationCheckCode(user.getPhoneNumber(), code);
        String status = "approved";
        System.out.println(status);
        switch (status){
            case "approved" : {
                UserSession userSession = authService.registerUser(user);
                if(!user.getSkills().isEmpty()){
                    UserService.getInstance().setUserSkills(userSession.getUser(), user.getSkills());
                }
                System.out.println(UserService.getInstance().addUserRole(userSession.getUser(),Role.USER));
                UserService.getInstance().verifyUser(userSession.getUser());
                Stage stage =SceneSwitch.setWindow("/interfaces/Base_Window.fxml", "Dashboard", BaseWindow.width,BaseWindow.height);
                SceneSwitch.closeWindow(VerifyPane.getScene().getWindow());
                stage.setOnCloseRequest(event->{
                    event.consume();
                    authService.quitApp();
                    try {
                        WebSocketConnection.getInstance().disconnect();
                    } catch (URISyntaxException e) {
                        throw new RuntimeException(e);
                    }
                    stage.close();
                });
                stage.show();
                break;
            }
            case "pending" : {
                errorLabel.setVisible(true);
                errorLabel.setText("Invalid Code. Please try again");
                break;
            }
            case "expired" : {
                errorLabel.setVisible(true);
                errorLabel.setText("The Code message has expired. Please resend for another Code");
                break;
            }
        }
    }
    public void onResendClick(MouseEvent mouseEvent) {
        try{
            TwilioApi.sendVerificationCode(user.getPhoneNumber());
            setupTextFieldValidation();
        }
        catch(Exception e){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText(e.getMessage());
            alert.show();
        }

    }



}
