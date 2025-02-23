package controllers.auth;
import controllers.BaseWindow;
import entities.User;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import service.AuthService;
import utils.FormValidation;
import utils.UI.NodeAnimation;
import utils.UI.SceneSwitch;

import java.io.IOException;

public class SignUp {

    AuthService authService = AuthService.getInstance();

    private boolean valid = false;
    @javafx.fxml.FXML
    private PasswordField confirmPasswordInput;
    @javafx.fxml.FXML
    private StackPane continueRegisterBTN;
    @javafx.fxml.FXML
    private Hyperlink loginBTN;
    @javafx.fxml.FXML
    private Label emailError;
    @javafx.fxml.FXML
    private Label passwordError;
    @javafx.fxml.FXML
    private AnchorPane SignUpAnchorPane;
    @javafx.fxml.FXML
    private Label confirmPasswordError;
    @javafx.fxml.FXML
    private PasswordField passwordInput;
    @javafx.fxml.FXML
    private TextField emailInput;
    @javafx.fxml.FXML
    private TextArea bioInput;
    @javafx.fxml.FXML
    private Label nameError;
    @javafx.fxml.FXML
    private Button registerBTN;
    @javafx.fxml.FXML
    private TextField surnameInput;
    @javafx.fxml.FXML
    private Label ageError;
    @javafx.fxml.FXML
    private Label phoneNumberError;
    @javafx.fxml.FXML
    private TextField nameInput;
    @javafx.fxml.FXML
    private Label surnameError;
    @javafx.fxml.FXML
    private TextField phoneNumberInput;
    @javafx.fxml.FXML
    private TextField ageInput;
    @javafx.fxml.FXML
    private AnchorPane signUpPane2;


    public Label getEmailError() {
        return emailError;
    }

    public void setEmailError(Label emailError) {
        this.emailError = emailError;
    }

    public Label getPasswordError() {
        return passwordError;
    }

    public void setPasswordError(Label passwordError) {
        this.passwordError = passwordError;
    }

    public Label getConfirmPasswordError() {
        return confirmPasswordError;
    }

    public void setConfirmPasswordError(Label confirmPasswordError) {
        this.confirmPasswordError = confirmPasswordError;
    }

    public PasswordField getPasswordInput() {
        return passwordInput;
    }

    public void setPasswordInput(PasswordField passwordInput) {
        this.passwordInput = passwordInput;
    }

    public TextField getEmailInput() {
        return emailInput;
    }

    public void setEmailInput(TextField emailInput) {
        this.emailInput = emailInput;
    }

    public PasswordField getConfirmPasswordInput() {
        return confirmPasswordInput;
    }

    public void setConfirmPasswordInput(PasswordField confirmPasswordInput) {
        this.confirmPasswordInput = confirmPasswordInput;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
        System.out.println(valid);
    }


    public void initialize(){
        NodeAnimation.FadeInEffect(SignUpAnchorPane);
        NodeAnimation.FadeInEffect(signUpPane2);
    }

    public void onRegisterClick(ActionEvent actionEvent) {
        valid =validatePhoneNumber(null) && validateAge(null) && validateName(null) && validateSurname(null) && validateEmail(null)&& validatePassword(null)&&validateConfirmPassword(null);

        System.out.println(valid);
        if (valid) {
            User user = new User();
            user.setName(nameInput.getText());
            user.setSurname(surnameInput.getText());
            user.setAge(Integer.valueOf(ageInput.getText()));
            user.setEmail(emailInput.getText());
            user.setPassword(passwordInput.getText());
            user.setPhoneNumber(phoneNumberInput.getText());
            user.setBio(bioInput.getText());
            try{
                authService.registerUser(user);
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Register Successful");
                alert.show();
                Stage stage =SceneSwitch.setWindow("/interfaces/Base_Window.fxml", "Dashboard", BaseWindow.width,BaseWindow.height);
                SceneSwitch.closeWindow(signUpPane2.getScene().getWindow());
                stage.setOnCloseRequest(event->{
                    event.consume();
                    authService.quitApp();
                    stage.close();
                });

                stage.show();

            }catch (Exception e){
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText(e.getMessage());
                alert.show();
            }
        }
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("form not valid");
            alert.show();
        }
    }

    @Deprecated
    public boolean validateName(KeyEvent keyEvent) {
        if (FormValidation.isRequired(nameInput.getText())) {
            nameError.setVisible(false);
            return true;
        }else {
            nameError.setVisible(true);
            nameError.setText("Name is required");
            return false;
        }
    }

    @Deprecated
    public boolean validateSurname(KeyEvent keyEvent) {
        if (FormValidation.isRequired(surnameInput.getText())) {
            surnameError.setVisible(false);
            return true;
        }else {
            surnameError.setVisible(true);
            surnameError.setText("Name is required");
            return false;
        }
    }

    @javafx.fxml.FXML
    public boolean validateEmail(KeyEvent keyEvent) {
        if (FormValidation.isValidEmail(emailInput.getText())) {
            emailError.setVisible(false);
            return true;
        }
        else{
            emailError.setVisible(true);
            emailError.setText("Enter a valid email address");
            emailInput.requestFocus();
            return false;
        }
    }

    @javafx.fxml.FXML
    public boolean validatePassword(KeyEvent keyEvent) {
        if (FormValidation.isRequired(passwordInput.getText())) {
            String strength;
            switch (FormValidation.PasswordStrength(passwordInput.getText())){
                case 5:
                {
                    strength ="🔥 Very Strong";
                    break;
                }
                case 4:
                {
                    strength="✅ Strong";
                    break;
                }
                case 3:
                {
                    strength="⚠️ Medium";
                    break;
                }
                case 2:
                {
                    strength="❌ Weak";
                    break;
                }
                default:
                {
                    strength= "🚫 Very Weak";
                }
            }
            passwordError.setVisible(true);
            passwordError.setText(strength);
            return (FormValidation.PasswordStrength(passwordInput.getText()) >= 3);
        }
        return false;
    }

    @javafx.fxml.FXML
    public boolean validateConfirmPassword(KeyEvent keyEvent) {
        if (!confirmPasswordInput.getText().equals(passwordInput.getText())) {
            confirmPasswordError.setVisible(true);
            confirmPasswordError.setText("password mismatch");
            return false;
        }else {
            confirmPasswordError.setVisible(false);
            return true;
        }

    }

    @Deprecated
    public boolean validateAge(KeyEvent keyEvent) {
        if (FormValidation.isValidAge(Integer.valueOf(ageInput.getText()))) {
            ageError.setVisible(false);
            return true;
        }else {
            ageError.setVisible(true);
            ageError.setText("Age not valid");
            return false;
        }
    }


    @Deprecated
    public boolean validatePhoneNumber(KeyEvent keyEvent) {
        if (FormValidation.isValidPhoneNumber(phoneNumberInput.getText())) {
            phoneNumberError.setVisible(false);
            return true;
        }else {
            phoneNumberError.setVisible(true);
            phoneNumberError.setText("phone number not valid");
            return false;

        }
    }

    @javafx.fxml.FXML
    public void routeToLogin(ActionEvent actionEvent)throws IOException {
        NodeAnimation.FadeOutEffect(SignUpAnchorPane);
        SceneSwitch.switchScene( (Pane) SignUpAnchorPane.getParent(), "/interfaces/auth/Login.fxml");
    }

    public void onContinueRegistelClick(MouseEvent mouseEvent) throws IOException {
        SignUp signup2 = SceneSwitch.switchScene((Pane) SignUpAnchorPane.getParent(),"/interfaces/auth/SignUp2.fxml");

        signup2.setEmailInput(emailInput);
        signup2.setPasswordInput(passwordInput);
        signup2.setConfirmPasswordInput(confirmPasswordInput);
        signup2.setEmailError(emailError);
        signup2.setPasswordError(passwordError);
        signup2.setConfirmPasswordError(confirmPasswordError);
    }

    public void onBackToRegister1Click(MouseEvent mouseEvent) throws IOException {
        NodeAnimation.FadeOutEffect(signUpPane2);
        SignUp  signUp= SceneSwitch.switchScene((Pane) signUpPane2.getParent(),"/interfaces/auth/SignUp.fxml");

    }
}
