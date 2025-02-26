package utils.UI;

import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;

import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.MainFX;
import service.AuthService;
import service.UserServise;
import java.io.IOException;
import java.util.Objects;

public class SceneSwitch {

    public static <T> T switchScene(AnchorPane router, String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainFX.class.getResource(fxml));
        AnchorPane nextAnchorPane = loader.load();
        ObservableList<Node> childrenList = router.getChildren();
        childrenList.clear();
        childrenList.add(nextAnchorPane);

        return loader.getController();  // Correctly return the controller

    }

    public static void closeWindow(Window window) {
        Stage stage = (Stage) window;
        stage.close();

    }

    public static void openWindow(String fxmlFile, String title) {
        try {
            // Load the FXML file
            FXMLLoader loader = new FXMLLoader(SceneSwitch.class.getResource(fxmlFile));
            Parent root = loader.load();
            // Create a new Stage (window)
            Stage stage = new Stage();
            stage.setTitle(title); // Set window title
            stage.setScene(new Scene(root)); // Set the scene
            stage.setOnCloseRequest(event -> {
                System.out.println("closing window");
                event.consume(); // Prevent default close action
                System.out.println(UserServise.getInstance());
                AuthService.getInstance().logOff();
                stage.close();
            });
            stage.show(); // Show the new window
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void addScene(AnchorPane parentPane, String fxmlFile) {
        try {
            // Load the new AnchorPane from FXML
            FXMLLoader loader = new FXMLLoader(SceneSwitch.class.getResource(fxmlFile));
            AnchorPane newPane = loader.load();

            // Add the new AnchorPane as a child
            parentPane.getChildren().add(newPane);

            // Optional: Adjust anchors to make it fit inside the parent
            AnchorPane.setTopAnchor(newPane, 0.0);
            AnchorPane.setBottomAnchor(newPane, 0.0);
            AnchorPane.setLeftAnchor(newPane, 0.0);
            AnchorPane.setRightAnchor(newPane, 0.0);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
/* FXMLLoader loader = new FXMLLoader();
        AnchorPane nextAnchorPane = loader.load(Objects.requireNonNull(MainFX.class.getResource(fxml)));
        ObservableList<Node> childrenList = router.getChildren();
        childrenList.clear();
        childrenList.add(nextAnchorPane);
        return loader.getController();*/