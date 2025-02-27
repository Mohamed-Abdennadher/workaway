package controllers.auth;


import entities.UserSession;
import javafx.event.ActionEvent;

import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import service.AuthService;
import utils.UI.SceneSwitch;

import java.io.IOException;

public class Login {
    @javafx.fxml.FXML
    private PasswordField password_field;
    @javafx.fxml.FXML
    private TextField email_field;
    @javafx.fxml.FXML
    private Button Login_btn;

    AuthService auth= AuthService.getInstance();

    private AnchorPane Login_pane;
    @javafx.fxml.FXML
    private AnchorPane loginAnchorPane;
    @javafx.fxml.FXML
    private Label emailError;
    @javafx.fxml.FXML
    private CheckBox rememberMeInput;
    @javafx.fxml.FXML
    private Hyperlink SignUp_btn;


    @javafx.fxml.FXML
    public void Login_click(ActionEvent actionEvent) {
        try {
            System.out.println(rememberMeInput.isSelected());
            auth.authenticate(email_field.getText(), password_field.getText(),rememberMeInput.isSelected());
            SceneSwitch.openWindow("/interfaces/Base_Window.fxml", "Dashboard");
            SceneSwitch.closeWindow(loginAnchorPane.getParent().getScene().getWindow());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Login");
            alert.setHeaderText("Welcome"+ UserSession.getInstance().getUser().getName());
            alert.show();
        }catch (RuntimeException e){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText(e.getMessage());
            alert.show();
        }
    }

    @javafx.fxml.FXML
    public void RouteSignUp(ActionEvent actionEvent) {
        try{
            SignUp pass =  SceneSwitch.switchScene((AnchorPane) loginAnchorPane.getParent(), "/interfaces/auth/SignUp.fxml");
            pass.setValid(true);
        }catch (IOException e){
            e.getMessage();
        }
    }

    @javafx.fxml.FXML
    public void validateEmail(KeyEvent keyEvent) {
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
}
