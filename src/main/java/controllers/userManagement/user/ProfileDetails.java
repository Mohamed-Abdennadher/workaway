package controllers.userManagement.user;

import entities.User;
import entities.UserSession;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import service.UserServise;
import utils.FormValidation;
import utils.UI.SceneSwitch;
import utils.UI.ConfirmationDialog;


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
    private AnchorPane SignUpAnchorPane;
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


    public void initialize() {
        System.out.println(user);
        // This runs when the FXML file is loaded
        nameInput.setText(user.getName());
        surnameInput.setText(user.getSurname());
        bioInput.setText(user.getBio());
        phoneNumberInput.setText(user.getPhoneNumber());
        ageInput.setText(String.valueOf(user.getAge()));
        emailInput.setText(user.getEmail());
        System.out.println("Controller initialized!");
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
                UserServise.getInstance().delete(user);
                SceneSwitch.openWindow("/interfaces/auth/Login.fxml","Login");
                SceneSwitch.closeWindow(removeAccountBTN.getScene().getWindow());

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
            user.setName(nameInput.getText());
            user.setSurname(surnameInput.getText());
            user.setAge(Integer.valueOf(ageInput.getText()));
            user.setEmail(emailInput.getText());
            user.setPhoneNumber(phoneNumberInput.getText());
            user.setBio(bioInput.getText());
            boolean confirm = new ConfirmationDialog().confirm("Update","Update account?","Are you sure you want to update this account?");
            if (confirm){
                try{
                    UserServise.getInstance().update(user);
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setHeaderText("update Successful");
                    alert.show();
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
}

