package controllers.auth;
import controllers.BaseWindow;
import entities.Skill;
import entities.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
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
import service.EventService;
import utils.FormValidation;
import utils.TwilioApi;
import utils.UI.NodeAnimation;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
    @javafx.fxml.FXML
    private ComboBox<Skill> SkillsSelection;  // Specify type Skill
    @javafx.fxml.FXML
    private ListView<Skill> SkillBox;
    @javafx.fxml.FXML
    private AnchorPane skillsPane;

    private User user =new User();

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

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

//    public boolean validateSkills(){
//        // Retrieve and set selected skills
//    };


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
        if(validateEmail(null) && validatePassword(null) && validateConfirmPassword(null)){
            user.setEmail(emailInput.getText());
            user.setPassword(passwordInput.getText());
            SignUp signup2 = SceneSwitch.switchScene((Pane) SignUpAnchorPane.getParent(),"/interfaces/auth/SignUp2.fxml");
            signup2.setUser(user);
        }else{
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("invalid inputs");
            alert.show();
        }

    }

    public void onBackToRegister1Click(MouseEvent mouseEvent) throws IOException {
        NodeAnimation.FadeOutEffect(signUpPane2);
        SignUp  signUp= SceneSwitch.switchScene((Pane) signUpPane2.getParent(),"/interfaces/auth/SignUp.fxml");
    }


    public void onContinueToVerifyClick(MouseEvent mouseEvent) throws IOException {
            try{
                //enable for sms api
                //TwilioApi.sendVerificationCode(user.getPhoneNumber());
                user.setSkills(SkillBox.getItems());
                VerifyUser verifyUser = SceneSwitch.switchScene((Pane) skillsPane.getParent(),"/interfaces/auth/User_Verification_Page.fxml");
                verifyUser.setUser(user);
            }catch (Exception e){
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText(e.getMessage());
                alert.show();
            }
    }

    public void setUpCompetences(){
        EventService eventService = new EventService();

        List<Skill> allSkills = eventService.getAllSkills();
        ObservableList<Skill> skillsObservableList = FXCollections.observableArrayList(allSkills);
        SkillsSelection.setItems(skillsObservableList);

        // Display only the skill name in SkillsSelection
        SkillsSelection.setCellFactory(param -> new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });

        SkillsSelection.setButtonCell(new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });

        // Add the selected skill to SkillBox when selected
        SkillsSelection.setOnAction(event -> {
            Skill selectedSkill = SkillsSelection.getValue();
            if (selectedSkill != null && !SkillBox.getItems().contains(selectedSkill)) {
                SkillBox.getItems().add(selectedSkill);
            }
        });

        // Display only skill names in SkillBox
        SkillBox.setCellFactory(param -> new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });
    }


    public void onContinueToCompetencesClick(MouseEvent mouseEvent) throws IOException {
        if (validateAge(null) && validateName(null) && validatePhoneNumber(null) && validateSurname(null)){
            user.setAge(Integer.parseInt(ageInput.getText()));
            user.setPhoneNumber(phoneNumberInput.getText());
            user.setSurname(surnameInput.getText());
            user.setBio(bioInput.getText());
            user.setName(nameInput.getText());
            SignUp signup3 = SceneSwitch.switchScene((Pane) signUpPane2.getParent(),"/interfaces/auth/SignUp3.fxml");
            signup3.setUser(user);
            signup3.setUpCompetences();
        }
        else{
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("invalid inputs");
            alert.show();
        }

    }
}
