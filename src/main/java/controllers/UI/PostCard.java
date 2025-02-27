package controllers.UI;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class PostCard extends Node {
    @javafx.fxml.FXML
    private Label entName;
    @javafx.fxml.FXML
    private Label entEmail;
    @javafx.fxml.FXML
    private VBox postCard;
    @javafx.fxml.FXML
    private Label postDate;
    @javafx.fxml.FXML
    private Text description;
    @javafx.fxml.FXML
    private Label title;

    public PostCard() {}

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

    public Label getPostDate() {
        return postDate;
    }

    public void setPostDate(String postDate) {
        this.postDate.setText(postDate);
    }

    public Text getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description.setText(description);
    }

    public Label getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title.setText(title);
    }

    @Override
    public Node getStyleableNode() {
        return super.getStyleableNode();
    }
}
