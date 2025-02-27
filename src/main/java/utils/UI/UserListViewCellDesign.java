package utils.UI;

import entities.User;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;

public class UserListViewCellDesign extends ListCell<User> {
        private final HBox content = new HBox();
        private final ImageView profileImageView = new ImageView();
        private final Label nameLabel = new Label();
        private final Label roleLabel = new Label();
        private final VBox textContainer = new VBox(3);

        public UserListViewCellDesign() {
            profileImageView.setFitWidth(50);
            profileImageView.setFitHeight(50);
            Circle clip = new Circle(25, 25, 25); // CenterX, CenterY, Radius
            profileImageView.setClip(clip);

            nameLabel.setFont(Font.font("Arial", 18));
            nameLabel.setTextFill(Color.BLACK);

            roleLabel.setFont(Font.font("Arial", 12));
            roleLabel.setTextFill(Color.GRAY);

            textContainer.getChildren().addAll(nameLabel, roleLabel);
            content.getChildren().addAll(profileImageView, textContainer);
            content.setAlignment(Pos.CENTER_LEFT);
        }

        @Override
        protected void updateItem(User user, boolean empty) {
            super.updateItem(user, empty);

            if (empty || user== null) {
                setGraphic(null);
            } else {
                if (user.getProfilePhoto() != null) {

                    profileImageView.setImage(ImageConverter.convertToImage(user.getProfilePhoto()));

                }
                else{
                    profileImageView.setImage(new Image("/assets/images/profilePic.png"));

                }
                nameLabel.setText(user.getName() +" "+ user.getSurname());
                roleLabel.setText(user.getRoles().toString());
                setGraphic(content);
                System.out.println("work");
            }
        }
    }

