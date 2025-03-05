package controllers.visaManagement.user;

import service.VisaProcessingTimeAPI;

import entities.UserSession;
import entities.Visa;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import service.ServiceVisa;
import utils.DataSource;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;


import javafx.application.Platform;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javafx.scene.chart.PieChart;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.CompletableFuture;

import static utils.UI.AlertHelper.showAlert;


public class AfficherVisaUser {

    @FXML
    private TableView<Visa> tableView;
    @FXML
    private TableColumn<Visa, Integer> idColumn;
    @FXML
    private TableColumn<Visa, String> typeDocColumn;
    @FXML
    private TableColumn<Visa, String> dateUploadColumn;
    @FXML
    private ListView<ImageView> qrListView; // ✅ QR Code ListView
    @FXML
    private Button homeButton;

    @FXML
    private Button estimateTimeButton;

    @FXML
    private PieChart processingTimeChart;


    private final ServiceVisa serviceVisa = new ServiceVisa();
    private ObservableList<Visa> visaList = FXCollections.observableArrayList();

    // Average processing times in days
    private final Map<String, Integer> avgProcessingTimes = new HashMap<>() {{
        put("passport", 14);  // 14 days average
        put("visa", 30);       // 30 days average
        put("id_card", 10);    // 10 days average
    }};
    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getIdDoc()).asObject());
        typeDocColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTypeDoc()));
        dateUploadColumn.setCellValueFactory(cellData -> {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            return new SimpleStringProperty(sdf.format(cellData.getValue().getDateUpload()));
        });

        checkDatabaseConnection();
        loadData();

        String idUser = UserSession.getInstance().getUser().getId(); // ✅ Get current user ID
        afficherVisasParUtilisateur(idUser); // ✅ Load only the user's visas

        setupTableSelectionListener();
    }

    public void afficherVisasParUtilisateur(String idUser) {
        List<Visa> visas = serviceVisa.getByUser(idUser);

        visaList.clear(); // ✅ Clear previous data to avoid duplicates
        visaList.addAll(visas); // ✅ Properly update the observable list


        ObservableList<Visa> visaList = FXCollections.observableArrayList(visas);
        tableView.setItems(visaList);
    }

    private void checkDatabaseConnection() {
        try {
            Connection cnx = DataSource.getInstance().getConnection();
            if (cnx == null || cnx.isClosed()) {
                System.out.println("Erreur : Connexion à la base de données fermée !");
            } else {
                System.out.println("Connexion à la base de données active.");
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification de la connexion : " + e.getMessage());
        }
    }

    private void loadData() {
        List<Visa> visas = serviceVisa.getAll();
        visaList.setAll(visas);
        tableView.setItems(visaList);

        visaList.clear(); // ✅ Prevent duplicates

    }





    private void setupTableSelectionListener() {
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                updateQRCodeList(newSelection);
                updateProcessingTimeChart(newSelection); // ✅ Ensure this function is called

            }
        });
    }

    private void updateQRCodeList(Visa selectedVisa) {
        qrListView.getItems().clear();
        Image qrImage = generateQRCode(selectedVisa);

        if (qrImage != null) {
            ImageView imageView = new ImageView(qrImage);
            imageView.setFitWidth(250);
            imageView.setFitHeight(250);
            imageView.setPreserveRatio(true);
            qrListView.getItems().add(imageView); // ✅ Correction ici
        }
    }

    private Image generateQRCode(Visa visa) {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        int width = 200;
        int height = 200;

        try {
            String qrText = "Visa ID: " + visa.getIdDoc() + "\nType: " + visa.getTypeDoc() + "\nStatus: " + visa.getStatus();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrText, BarcodeFormat.QR_CODE, width, height);
            BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int color = bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF;
                    bufferedImage.setRGB(x, y, color);
                }
            }

            return SwingFXUtils.toFXImage(bufferedImage, null); // ✅ Correction ici
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void updateProcessingTimeChart(Visa selectedVisa) {
        processingTimeChart.getData().clear();
        String visaType = selectedVisa.getTypeDoc().toLowerCase();
        String status = selectedVisa.getStatus().toLowerCase();

        // Debugging: Print status to verify
        System.out.println("Visa Status: " + status);

        // If the visa is approved, show approval message instead of chart
        if (status.equals("approved")) {
            processingTimeChart.setTitle("✅ Ce document est apprové");
            return;
        }
        // If the visa is rejected, show rejection message instead of chart
        else if (status.equals("rejected")) {
            processingTimeChart.setTitle("❌ Ce document est rejeté.");
            return;
        }

        // If pending, show prediction stats
        if (!avgProcessingTimes.containsKey(visaType)) {
            processingTimeChart.setTitle("⚠️ Unknown visa type: " + visaType);
            return;
        }

        int avgDays = avgProcessingTimes.get(visaType);
        long elapsedDays = Duration.between(selectedVisa.getDateUpload().toInstant(), Instant.now()).toDays();
        long remainingDays = Math.max(0, avgDays - elapsedDays);

        PieChart.Data elapsedData = new PieChart.Data(" Temps écoulé ", elapsedDays);
        PieChart.Data remainingData = new PieChart.Data(" Temps restant estimé ", remainingDays);

        processingTimeChart.setTitle("📊 Statistiques de prédiction");
        processingTimeChart.getData().addAll(elapsedData, remainingData);
    }


    @FXML
    private void estimateProcessingTime() {
        Visa selectedVisa = tableView.getSelectionModel().getSelectedItem();

        if (selectedVisa == null) {
            showAlert("Erreur", "Veuillez sélectionner un Document.");
            return;
        }

        CompletableFuture.runAsync(() -> {
            String visaType = selectedVisa.getTypeDoc();
            LocalDate submissionDate = selectedVisa.getDateUpload().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

            int estimatedDays = VisaProcessingTimeAPI.getProcessingDays(visaType, submissionDate);
            int totalProcessingDays = VisaProcessingTimeAPI.getTotalProcessingTime(visaType);

            Platform.runLater(() -> updatePieChart(visaType, estimatedDays, totalProcessingDays));
        });
    }



    private void updatePieChart(String visaType, int estimatedDays, int totalDays) {
        processingTimeChart.getData().clear();

        PieChart.Data remaining = new PieChart.Data("Remaining Days: " + estimatedDays, estimatedDays);
        PieChart.Data completed = new PieChart.Data("Completed Days: " + (totalDays - estimatedDays), totalDays - estimatedDays);

        processingTimeChart.getData().addAll(remaining, completed);
    }



    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
