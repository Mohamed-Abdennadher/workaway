package controllers.visaManagement.user;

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
import java.util.List;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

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

    private final ServiceVisa serviceVisa = new ServiceVisa();
    private ObservableList<Visa> visaList = FXCollections.observableArrayList();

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
        setupTableSelectionListener();
    }

    public void afficherVisasParUtilisateur(String idUser) {
        List<Visa> visas = serviceVisa.getByUser(idUser);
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
    }



    @FXML
    private void goToHome(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/Base_Window.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupTableSelectionListener() {
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                updateQRCodeList(newSelection);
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
}
