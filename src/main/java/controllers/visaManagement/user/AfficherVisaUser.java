package controllers.visaManagement.user;

import entities.Visa;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import service.ServiceVisa;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

public class AfficherVisaUser {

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
    private Button homeButton;

    private final ServiceVisa serviceVisa = new ServiceVisa();
    private ObservableList<Visa> visaList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getIdDoc()).asObject());
        typeDocColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTypeDoc()));
        lienPaiementColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLienPaiement()));
        dateUploadColumn.setCellValueFactory(cellData -> {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            return new SimpleStringProperty(sdf.format(cellData.getValue().getDateUpload()));
        });
        statusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));

        loadData();
    }

    private void loadData() {
        List<Visa> visas = serviceVisa.getAll();
        visaList.setAll(visas);
        tableView.setItems(visaList);
    }

    @FXML
    private void goToHome(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Base_Window.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
