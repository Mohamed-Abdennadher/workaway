package controllers.auth;


import controllers.BaseWindow;
import javafx.event.ActionEvent;

import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import service.AuthService;
import utils.UI.NodeAnimation;
import utils.UI.SceneSwitch;
import utils.WebSocketConnection;

import java.io.IOException;
import java.net.URISyntaxException;

public class Login {
    @javafx.fxml.FXML
    private PasswordField password_field;
    @javafx.fxml.FXML
    private TextField email_field;
    @javafx.fxml.FXML
    private Button Login_btn;

    AuthService auth= AuthService.getInstance();


    @javafx.fxml.FXML
    private AnchorPane loginAnchorPane;
    @javafx.fxml.FXML
    private Label emailError;
    @javafx.fxml.FXML
    private CheckBox rememberMeInput;
    @javafx.fxml.FXML
    private Hyperlink SignUp_btn;

    public void initialize() {
        NodeAnimation.FadeInEffect(loginAnchorPane);
    }


    @javafx.fxml.FXML
    public void Login_click(ActionEvent actionEvent) {
        try {
            System.out.println(rememberMeInput.isSelected());
            auth.authenticate(email_field.getText(), password_field.getText(),rememberMeInput.isSelected());
            Stage stage = SceneSwitch.setWindow("/interfaces/Base_Window.fxml", "Dashboard", BaseWindow.width,BaseWindow.height);
            SceneSwitch.closeWindow(loginAnchorPane.getParent().getScene().getWindow());
            stage.setOnCloseRequest(event->{
                auth.quitApp();
                try {
                    WebSocketConnection.getInstance().disconnect();
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }

                stage.close();
            });
            stage.show();
        }catch (RuntimeException e){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText(e.getMessage());
            alert.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @javafx.fxml.FXML
    public void RouteSignUp(ActionEvent actionEvent) {
        try{
            NodeAnimation.FadeOutEffect(loginAnchorPane);
            SignUp pass =  SceneSwitch.switchScene( (Pane) loginAnchorPane.getParent(), "/interfaces/auth/SignUp.fxml");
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

    @javafx.fxml.FXML
    public void onForgotPasswordClick(MouseEvent mouseEvent) throws IOException {
        NodeAnimation.FadeOutEffect(loginAnchorPane);
      SceneSwitch.switchScene( (Pane) loginAnchorPane.getParent(), "/interfaces/auth/Forgot_Password.fxml");
    }
}
