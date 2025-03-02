package controllers.visaManagement.user;

import controllers.visaManagement.admin.decisionVisa;
import entities.UserSession;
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
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import service.ServiceVisa;


import java.awt.image.BufferedImage;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;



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
    private ComboBox<String> filterComboBox;
    @FXML
    private ListView<Pane> statsListView;
    @FXML
    private Button sortDateButton;
     @FXML
    private Button decisionButton, modifierButton, supprimerButton;

    private final ServiceVisa serviceVisa = new ServiceVisa();
    private ObservableList<Visa> visaList = FXCollections.observableArrayList();
    private boolean ascendingOrder = true;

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

        System.out.println("DEBUG: Initializing afficherVisa...");

        if (sortDateButton == null) {
            System.out.println("ERROR: sortDateButton is NULL!");
        } else {
            System.out.println("✅ sortDateButton is initialized.");
        }
        loadData();
        setupComboBox();
        statsListView.getItems().clear();
        hideElementsForUser();

    }

    private void hideElementsForUser() {
        String userRole = UserSession.getInstance().getUser().toString().toLowerCase();
        System.out.println("DEBUG: Hiding elements for role - " + userRole);

        if (!userRole.contains("admin") && !userRole.contains("representant")) {
            if (filterComboBox != null) filterComboBox.setVisible(false);
            if (statsListView != null) statsListView.setVisible(false);
            if (decisionButton != null) decisionButton.setVisible(false);
            if (sortDateButton != null) sortDateButton.setVisible(false);
            if (modifierButton != null) modifierButton.setVisible(false);
            if (supprimerButton != null) supprimerButton.setVisible(false);
        }
    }

    private void loadData() {
        visaList.setAll(serviceVisa.getAll());
        tableView.setItems(visaList);
    }

    private void setupComboBox() {
        filterComboBox.setItems(FXCollections.observableArrayList("Tous", "visa", "passport", "id_card"));
        filterComboBox.setValue("Tous");
    }

    @FXML
    private void filtrerVisa() {
        String selectedType = filterComboBox.getValue();
        List<Visa> filteredList = selectedType.equals("Tous") ? visaList : visaList.stream()
                .filter(v -> v.getTypeDoc().equalsIgnoreCase(selectedType))
                .collect(Collectors.toList());

        tableView.setItems(FXCollections.observableArrayList(filteredList));
        updateStats();
    }

    @FXML
    private void sortByDate() {
        ObservableList<Visa> sortedList = tableView.getItems();
        sortedList.sort(ascendingOrder
                ? Comparator.comparing(Visa::getDateUpload)
                : Comparator.comparing(Visa::getDateUpload).reversed());

        ascendingOrder = !ascendingOrder;
        tableView.setItems(FXCollections.observableArrayList(sortedList));
    }

    private void updateStats() {
        statsListView.getItems().clear();

        String selectedType = filterComboBox.getValue();
        if (selectedType == null || selectedType.equals("Tous")) {
            return;
        }

        BarChart<String, Number> chart = createChartForType(selectedType);
        Pane chartPane = new Pane();
        chart.setPrefSize(250, 200);
        chartPane.getChildren().add(chart);

        statsListView.getItems().add(chartPane);
    }

    private BarChart<String, Number> createChartForType(String type) {
        Map<String, Long> statusCount = visaList.stream()
                .filter(v -> v.getTypeDoc().equalsIgnoreCase(type))
                .collect(Collectors.groupingBy(Visa::getStatus, Collectors.counting()));

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Statut des " + type.toUpperCase());

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("PENDING", statusCount.getOrDefault("PENDING", 0L)));
        series.getData().add(new XYChart.Data<>("APPROVED", statusCount.getOrDefault("APPROVED", 0L)));
        series.getData().add(new XYChart.Data<>("REJECTED", statusCount.getOrDefault("REJECTED", 0L)));

        chart.getData().add(series);
        chart.setPrefSize(250, 200);

        return chart;
    }

    @FXML
    private void modifierVisa(ActionEvent event) {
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
                showError("Erreur lors du chargement de la fenêtre de modification", e);
            }
        }
    }

    @FXML
    private void supprimerVisa(ActionEvent event) {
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
    private void ouvrirDecisionWindow(ActionEvent event) {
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
                showError("Erreur lors du chargement de la fenêtre de décision", e);
            }
        }
    }

    @FXML
    public void home_visa(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/Base_Window.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors du retour à l'accueil", e);
        }
    }









    private void showError(String message, Exception e) {
        e.printStackTrace();
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(message);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }

}
