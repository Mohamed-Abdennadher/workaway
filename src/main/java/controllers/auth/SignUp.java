package controllers.auth;
import entities.User;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import service.AuthService;
import utils.FormValidation;
import utils.UI.SceneSwitch;
import java.io.IOException;

public class SignUp {

    AuthService authService = AuthService.getInstance();
    @javafx.fxml.FXML
    private TextArea bioInput;
    @javafx.fxml.FXML
    private TextField surnameInput;
    @javafx.fxml.FXML
    private TextField nameInput;
    @javafx.fxml.FXML
    private TextField emailInput;
    @javafx.fxml.FXML
    private PasswordField confirmPasswordInput;
    @javafx.fxml.FXML
    private PasswordField passwordInput;


    @javafx.fxml.FXML
    private Label nameError;
    @javafx.fxml.FXML
    private Label ageError;
    @javafx.fxml.FXML
    private Label emailError;
    @javafx.fxml.FXML
    private Label confirmPasswordError;
    @javafx.fxml.FXML
    private Label surnameError;
    @javafx.fxml.FXML
    private Label passwordError;

    private boolean valid = false;
    @javafx.fxml.FXML
    private AnchorPane SignUpAnchorPane;
    @javafx.fxml.FXML
    private Label phoneNumberError;
    @javafx.fxml.FXML
    private TextField phoneNumberInput;
    @javafx.fxml.FXML
    private TextField ageInput;
    @javafx.fxml.FXML
    private Button registerBTN;
    @javafx.fxml.FXML
    private Hyperlink loginBTN;

    public void setValid(boolean valid) {
        this.valid = valid;
        System.out.println(valid);
    }

    @javafx.fxml.FXML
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
                SceneSwitch.openWindow("/interfaces/Base_Window.fxml", "Dashboard");
                SceneSwitch.closeWindow(SignUpAnchorPane.getScene().getWindow());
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

    @javafx.fxml.FXML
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

    @javafx.fxml.FXML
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
            return (FormValidation.PasswordStrength(passwordInput.getText()) > 3);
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

    @javafx.fxml.FXML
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


    @javafx.fxml.FXML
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
        SceneSwitch.switchScene((AnchorPane) SignUpAnchorPane.getParent(), "/interfaces/auth/Login.fxml");
    }
}
