package controllers.userManagement.user;

import com.fasterxml.jackson.databind.util.JSONPObject;
import controllers.auth.Parent_Login_SignUp;
import entities.User;
import entities.UserSession;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import service.UserService;
import utils.FaceRecognitionAPI;
import utils.FormValidation;
import utils.UI.ImageConverter;
import utils.UI.NodeAnimation;
import utils.UI.SceneSwitch;
import utils.UI.ConfirmationDialog;
import utils.UserDevice;
import utils.WebSocketConnection;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;


public class ProfileDetails {


    private User user = UserSession.getInstance().getUser();

    private boolean valid = true;
    @javafx.fxml.FXML
    private TextArea bioInput;
    @javafx.fxml.FXML
    private Label nameError;
    @javafx.fxml.FXML
    private Button updateAccountBTN;
    @javafx.fxml.FXML
    private Hyperlink removeAccountBTN;
    @javafx.fxml.FXML
    private Label ageError;
    @javafx.fxml.FXML
    private Label emailError;
    @javafx.fxml.FXML
    private Label phoneNumberError;
    @javafx.fxml.FXML
    private ImageView imageInput;
    @javafx.fxml.FXML
    private TextField nameInput;
    @javafx.fxml.FXML
    private TextField emailInput;
    @javafx.fxml.FXML
    private Label surnameError;
    @javafx.fxml.FXML
    private TextField ageInput;
    @javafx.fxml.FXML
    private TextField surnameInput;
    @javafx.fxml.FXML
    private TextField phoneNumberInput;
    @javafx.fxml.FXML
    private StackPane cameraInput;
    @javafx.fxml.FXML
    private AnchorPane profilePane;
    @javafx.fxml.FXML
    private StackPane imagePane;
    @javafx.fxml.FXML
    private TextField confirmPasswordInput;
    @javafx.fxml.FXML
    private TextField passwordInput;
    @javafx.fxml.FXML
    private Label confirmPasswordError;
    @javafx.fxml.FXML
    private Label passwordError;
    @javafx.fxml.FXML
    private Label imageError;


    public void initialize() {

        cameraInput.setOpacity(0);
        System.out.println(user);
        // This runs when the FXML file is loaded
        nameInput.setText(user.getName());
        surnameInput.setText(user.getSurname());
        bioInput.setText(user.getBio());
        phoneNumberInput.setText(user.getPhoneNumber());
        ageInput.setText(String.valueOf(user.getAge()));
        emailInput.setText(user.getEmail());
        if (user.getProfilePhoto()!= null) {
            imageInput.setImage(ImageConverter.convertToImage(user.getProfilePhoto()));
            imageInput.setFitWidth(120);
            imageInput.setFitHeight(120);
            imageInput.setPreserveRatio(true);
        }else {
            imageInput.setImage(new Image("/assets/images/defaultProfilePic.jpg"));
        }
        Circle clip = new Circle(35, 35, 35); // CenterX, CenterY, Radius
        imagePane.setClip(clip);
        cameraInput.setOnMouseEntered(e->{
            NodeAnimation.FadeInEffect(cameraInput);
        });
        cameraInput.setOnMouseExited(e->{
            NodeAnimation.FadeOutEffect(cameraInput);
        });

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
    public boolean validatePassword(KeyEvent keyEvent) {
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
            return FormValidation.PasswordStrength(passwordInput.getText()) >= 3;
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
    public void onRemoveAccountBTNClicked(ActionEvent actionEvent) {
         boolean confirm = ConfirmationDialog.confirm("Confirmation","delete account?","Are you sure you want to delete this account?");
        if (confirm){
            try{
                UserService.getInstance().delete(user);
                Stage stage =SceneSwitch.setWindow("/interfaces/auth/Parent_Login_SignUp.fxml","Login", Parent_Login_SignUp.width,Parent_Login_SignUp.height);
                stage.setResizable(false);
                stage.initStyle(StageStyle.UNDECORATED);
                WebSocketConnection.getInstance().disconnect();
                SceneSwitch.closeWindow(removeAccountBTN.getScene().getWindow());
                stage.show();
            }catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText(e.getMessage());
                alert.show();
            }
        }
    }

    @javafx.fxml.FXML
    public void onUpdateAccountBTNClicked(ActionEvent actionEvent) {
        valid =validatePhoneNumber(null) && validateAge(null) && validateName(null) && validateSurname(null) && validateEmail(null);

        System.out.println(valid);

        if (valid) {
            if (!passwordInput.getText().trim().isEmpty()){
                boolean passwordValid = validatePassword(null) && validateConfirmPassword(null);
                if(passwordValid){
                    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                    String hashedCode = passwordEncoder.encode(passwordInput.getText());
                    UserService.getInstance().changePassword(user, hashedCode);
                }
            }
            user.setName(nameInput.getText());
            user.setSurname(surnameInput.getText());
            user.setAge(Integer.valueOf(ageInput.getText()));
            user.setEmail(emailInput.getText());
            user.setPhoneNumber(phoneNumberInput.getText());
            user.setBio(bioInput.getText());
            boolean confirm = new ConfirmationDialog().confirm("Update","Update account?","Are you sure you want to update this account?");
            if (confirm){
                try{
                    UserService.getInstance().update(user);
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setHeaderText("update Successful");
                    alert.show();
                    SceneSwitch.switchScene((Pane)((HBox)((BorderPane)profilePane.getParent().getParent().getParent()).getTop()).getChildren().get(2),"/interfaces/MiniProfileContainer.fxml");
                    SceneSwitch.switchScene((AnchorPane)profilePane.getParent(),"/interfaces/userManagement/homePageUser.fxml");
                }catch (Exception e) {

                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setHeaderText(e.getMessage());
                    alert.show();
                }
            }

        }
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("form not valid");
            alert.show();
        }
    }

    @javafx.fxml.FXML
    public void onCameraInputClick(MouseEvent mouseEvent) throws IOException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select an Image");

        // Set image file filters
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = fileChooser.showOpenDialog((Stage)profilePane.getParent().getScene().getWindow());
        if (selectedFile != null) {

            String response =FaceRecognitionAPI.faceRecognitionTest(selectedFile);
            JSONObject jsonObject = new JSONObject(response);
            JSONArray facesArray = jsonObject.getJSONArray("faces");
            if(facesArray.length()==0){
                imageError.setText("this image dosn't represent you");
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Invalid Image");
                alert.setTitle("AI Test Failed");
                alert.setContentText("this image didn't pass the face recognition test, please put a profile picture of you");
                alert.show();
            }
            else{
                if(facesArray.length()>1){
                    imageError.setText("this image has more than 1 person");
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setHeaderText("Invalid Image");
                    alert.setTitle("AI Test Failed");
                    alert.setContentText("There seem more than one person in this photo, it will be inefficient for you in hiring processes !");
                    alert.show();
                }else{
                    imageError.setText("great photo!");

                    user.setProfilePhoto(ImageConverter.convertToBytes(selectedFile));
                    Image profilePic = new Image(new FileInputStream(selectedFile));
                    imageInput.setImage(profilePic);
                }
            }

        }
    }
}

