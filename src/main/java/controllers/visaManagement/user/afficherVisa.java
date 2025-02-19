package controllers.visaManagement.user;

import controllers.visaManagement.admin.decisionVisa;
import entities.Visa;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import service.ServiceVisa;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Optional;

public class afficherVisa {

    @FXML
    private TableView<Visa> tableView;
    @FXML
    private TableColumn<Visa, Integer> idColumn;
    @FXML
    private TableColumn<Visa, String> typeDocColumn;
    @FXML
    private TableColumn<Visa, String> lienPaiementColumn;
    @FXML
    private TableColumn<Visa, String> dateUploadColumn;
    @FXML
    private TableColumn<Visa, String> statusColumn;
    @FXML
    private TableColumn<Visa, String> actionColumn;

    private final ServiceVisa serviceVisa = new ServiceVisa();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getIdDoc()).asObject());
        typeDocColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTypeDoc()));
        lienPaiementColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLienPaiement()));

        // Convertir la date en format lisible
        dateUploadColumn.setCellValueFactory(cellData -> {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            return new SimpleStringProperty(sdf.format(cellData.getValue().getDateUpload()));
        });

        statusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));

        loadData();
    }

    private void loadData() {
        tableView.getItems().setAll(serviceVisa.getAll());
    }

    @FXML
    private void modifierVisa() {
        Visa selectedVisa = tableView.getSelectionModel().getSelectedItem();
        if (selectedVisa != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/visaManagement/modifierVisa.fxml"));
                Parent root = loader.load();

                modifierVisa controller = loader.getController();
                controller.setVisa(selectedVisa);

                Stage stage = new Stage();
                stage.setTitle("Modifier Visa");
                stage.setScene(new Scene(root));
                stage.showAndWait();

                loadData();
            } catch (IOException e) {
                System.out.println("Erreur lors du chargement de la fenêtre de modification : " + e.getMessage());
            }
        }
    }

    @FXML
    private void supprimerVisa() {
        Visa selectedVisa = tableView.getSelectionModel().getSelectedItem();
        if (selectedVisa != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Voulez-vous vraiment supprimer ce visa ?");
            alert.setContentText("ID Visa : " + selectedVisa.getIdDoc());

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                serviceVisa.supprimer(selectedVisa.getIdDoc());
                loadData();
            }
        }
    }

    @FXML
    private void ouvrirDecisionWindow() {
        Visa selectedVisa = tableView.getSelectionModel().getSelectedItem();
        if (selectedVisa != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/visaManagement/decisionVisa.fxml"));
                Parent root = loader.load();

                decisionVisa controller = loader.getController();
                controller.setVisa(selectedVisa);

                Stage stage = new Stage();
                stage.setTitle("Prendre une décision");
                stage.setScene(new Scene(root));
                stage.showAndWait();

                loadData();
            } catch (IOException e) {
                System.out.println("Erreur lors du chargement de la fenêtre de décision : " + e.getMessage());
            }
        }
    }
}
