package utils.UI;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class ConfirmationDialog {
    public boolean confirm() {
        // Create Confirmation Alert
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Update");
        alert.setHeaderText("Are you sure you want to update this user?");
        alert.setContentText("Click OK to proceed or Cancel to abort.");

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
