package controllers.auth;
import controllers.BaseWindow;
import entities.User;
import javafx.event.Event;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.AuthService;
import service.UserService;
import utils.UI.NodeAnimation;
import utils.UI.SceneSwitch;
import utils.WebSocketConnection;

import java.io.IOException;
import java.net.URISyntaxException;

public class ResetPassword {

    private String email=null;
    private String code=null;
    private AuthService authService=AuthService.getInstance();
    private UserService userService=UserService.getInstance();
    @javafx.fxml.FXML
    private TextField email_field;
    @javafx.fxml.FXML
    private TextField digit5;
    @javafx.fxml.FXML
    private Hyperlink backLogin;
    @javafx.fxml.FXML
    private Label emailError;
    @javafx.fxml.FXML
    private Button sendBTN;
    @javafx.fxml.FXML
    private TextField digit1;
    @javafx.fxml.FXML
    private Label sendCodeMessage;
    @javafx.fxml.FXML
    private TextField digit2;
    @javafx.fxml.FXML
    private TextField digit3;
    @javafx.fxml.FXML
    private Button Login_btn;
    @javafx.fxml.FXML
    private TextField digit4;
    @javafx.fxml.FXML
    private HBox digitsBox;
    @javafx.fxml.FXML
    private VBox resetPassPage;

    public void initialize() {
        NodeAnimation.FadeInEffect(resetPassPage);
        digitsBox.setVisible(false);
        Login_btn.setDisable(true);
    }

    @javafx.fxml.FXML
    public void onBackLoginClick(ActionEvent actionEvent) throws IOException {
        NodeAnimation.FadeOutEffect(resetPassPage);
        SceneSwitch.switchScene((Pane) resetPassPage.getParent(), "/interfaces/auth/Login.fxml");
    }

    @javafx.fxml.FXML
    public void onSendCodeClick(ActionEvent actionEvent) {
        System.out.println("send clicked");
        this.email=email_field.getText();
        User user = userService.findByEmail(email_field.getText());
        System.out.println(user);
        if (user != null) {
            if (!user.isDisabled()){
                this.code = authService.sendVerificationCode(user.getEmail());
                setupTextFieldValidation();
                digitsBox.setVisible(true);
                Login_btn.setDisable(false);
            }
            else{
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("account disabled");
                alert.setHeaderText("Your account has been disabled until : " + user.getTimeDisabled().toString());
            }
        } else{
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("user not found");
            alert.setHeaderText("there is no account registered with this email");
            alert.show();
        }
    }

    @javafx.fxml.FXML
    public void validateEmail(Event event) {
        String regex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        if(!email_field.getText().matches(regex)){
            emailError.setVisible(true);
            emailError.setText("Enter a valid email address");
            email_field.requestFocus();
        }
        else{
            emailError.setVisible(false);
        }
    }

    @javafx.fxml.FXML
    public void Login_click(ActionEvent actionEvent) throws IOException {
        String userCode ="" +digit1.getText() + digit2.getText() + digit3.getText() + digit4.getText() + digit5.getText();
        if (userCode != null) {
            if(code.equals(userCode)){
                authService.authenticateWithEmailCode(this.email);
                Stage stage = SceneSwitch.setWindow("/interfaces/Base_Window.fxml", "Dashboard", BaseWindow.width,BaseWindow.height);
                SceneSwitch.closeWindow(resetPassPage.getParent().getScene().getWindow());
                stage.setOnCloseRequest(event->{
                    authService.quitApp();
                    try {
                        WebSocketConnection.getInstance().disconnect();
                    } catch (URISyntaxException e) {
                        throw new RuntimeException(e);
                    }
                    stage.close();
                });
                stage.show();
            }else{
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("False credentials");
                alert.setHeaderText("You have entered an invalid code");
                alert.show();
            }
        }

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


}
