package utils.UI;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class ConfirmationDialog {
    public static boolean confirm(String title, String header, String content) {
        // Create Confirmation Alert
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);

        // Show the alert and wait for user response
        Optional<ButtonType> result = alert.showAndWait();

        // Check if user clicked OK
        if (result.isPresent() && result.get() == ButtonType.OK) {
            return true; // Call update method
        } else {
            return false;
        }
    }
}
