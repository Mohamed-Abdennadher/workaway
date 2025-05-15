package utils.UI;

import entities.User;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;

import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.MainFX;
import service.UserService;

import java.io.IOException;

public class SceneSwitch {

    private static User currentUser;
    private final UserService userService = UserService.getInstance();

    public static <T> T switchScene(Pane router, String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainFX.class.getResource(fxml));
        Pane nextAnchorPane = loader.load();
        ObservableList<Node> childrenList = router.getChildren();
        childrenList.clear();
        childrenList.add(nextAnchorPane);

        AnchorPane.setTopAnchor(nextAnchorPane, 0.0);
        AnchorPane.setBottomAnchor(nextAnchorPane, 0.0);
        AnchorPane.setLeftAnchor(nextAnchorPane, 0.0);
        AnchorPane.setRightAnchor(nextAnchorPane, 0.0);

        return loader.getController();  // Correctly return the controller

    }

    public static void closeWindow(Window window) {
        Stage stage = (Stage) window;
        stage.close();

    }



    public static Stage setWindow(String fxmlFile, String title, double width, double height ) throws IOException {
        try {
            // Load the FXML file
            FXMLLoader loader = new FXMLLoader(SceneSwitch.class.getResource(fxmlFile));
            Parent root = loader.load();
            // Create a new Stage (window)
            Stage stage = new Stage();
            stage.setTitle(title); // Set window title
            stage.setScene(new Scene(root,width,height)); // Set the scene
            return stage;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }



    public static <T> T addScene(Pane parentPane, String fxmlFile) {
        try {
            // Load the new AnchorPane from FXML
            FXMLLoader loader = new FXMLLoader(SceneSwitch.class.getResource(fxmlFile));
            Pane newPane = loader.load();

            // Add the new AnchorPane as a child
            parentPane.getChildren().add(newPane);

            // Optional: Adjust anchors to make it fit inside the parent
            AnchorPane.setTopAnchor(newPane, 0.0);
            AnchorPane.setBottomAnchor(newPane, 0.0);
            AnchorPane.setLeftAnchor(newPane, 0.0);
            AnchorPane.setRightAnchor(newPane, 0.0);
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void setCurrentUser(User user) {
        if (user != null) {
            System.out.println("✅ Utilisateur défini dans SceneSwitch : " + user.getName());
        } else {
            System.out.println("❌ ERREUR : Tentative de définir un utilisateur NULL !");
        }
        currentUser = user;
    }

    public static User getCurrentUser() {
        if (currentUser != null) {
            System.out.println("✅ SceneSwitch.getCurrentUser() retourne : " + currentUser.getName());
        } else {
            System.out.println("❌ SceneSwitch.getCurrentUser() retourne NULL !");
        }
        return currentUser;
    }


}
/* FXMLLoader loader = new FXMLLoader();
        AnchorPane nextAnchorPane = loader.load(Objects.requireNonNull(MainFX.class.getResource(fxml)));
        ObservableList<Node> childrenList = router.getChildren();
        childrenList.clear();
        childrenList.add(nextAnchorPane);
        return loader.getController();*/