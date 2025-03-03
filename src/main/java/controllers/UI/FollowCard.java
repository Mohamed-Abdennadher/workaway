package controllers.UI;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class FollowCard {
    @javafx.fxml.FXML
    private Label entName;
    @javafx.fxml.FXML
    private Label entEmail;

    public Label getEntName() {
        return entName;
    }

    public void setEntName(String entName) {
        this.entName.setText(entName);
    }

    public Label getEntEmail() {
        return entEmail;
    }

    public void setEntEmail(String entEmail) {
        this.entEmail.setText(entEmail);
    }

    @javafx.fxml.FXML
    private VBox postCard;
}
