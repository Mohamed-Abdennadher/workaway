package controllers.entrepriseManagement;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import java.io.IOException;

public class MainPageController {

    @FXML
    private VBox mainPage; // This should match the fx:id in A_MainPage.fxml

    @FXML
    private void goToAdminPage(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/B_A_AdminPage.fxml"));
            Parent root = loader.load();

            // Ensure the mainPage reference is linked
            Stage stage = (Stage) mainPage.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToUtilisateurPage(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/offreManagement/I_A_UtilisateurOffres.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) mainPage.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }




    @FXML
    private void handleAncienRepresentant(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/E_CheckEntreprise.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) mainPage.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleNouvelleRepresentant(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/entrepriseManagement/D_AddEntreprise.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) mainPage.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
