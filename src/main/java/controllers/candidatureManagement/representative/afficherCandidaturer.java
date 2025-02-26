package controllers.candidatureManagement.representative;

import entities.Candidature;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import service.ServiceCandidature;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class afficherCandidaturer {

    @FXML
    private TableView<Candidature> tableView;

    @FXML
    private TableColumn<Candidature, Integer> idCandidatureCol;

    @FXML
    private TableColumn<Candidature, Integer> idCvCol;

    @FXML
    private TableColumn<Candidature, String> nomFichierCol;

    @FXML
    private TableColumn<Candidature, Void> modifierCol;

    @FXML
    private TableColumn<Candidature, Void> supprimerCol;

    private final ServiceCandidature serviceCandidature = new ServiceCandidature();

    @FXML
    public void initialize() {
        idCandidatureCol.setCellValueFactory(new PropertyValueFactory<>("idCandidature"));
        idCvCol.setCellValueFactory(new PropertyValueFactory<>("idCv"));
        nomFichierCol.setCellValueFactory(candidature -> {
            String fileName = candidature.getValue().getLienCv() != null ? "CV_" + candidature.getValue().getIdCandidature() + ".pdf" : "Aucun fichier";
            return new javafx.beans.property.SimpleStringProperty(fileName);
        });

        loadData();
        addButtonToTable();
    }

    private void loadData() {
        try {
            List<Candidature> candidatures = serviceCandidature.getAll();
            ObservableList<Candidature> obsList = FXCollections.observableArrayList(candidatures);
            tableView.setItems(obsList);
        } catch (Exception e) {
            System.out.println("Erreur lors du chargement des candidatures : " + e.getMessage());
        }
    }

    private void addButtonToTable() {
        modifierCol.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Modifier");

            {
                btn.setOnAction(event -> {
                    Candidature candidature = getTableView().getItems().get(getIndex());
                    modifierCandidature(candidature);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });

        supprimerCol.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Supprimer");

            {
                btn.setOnAction(event -> {
                    Candidature candidature = getTableView().getItems().get(getIndex());
                    supprimerCandidature(candidature);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });
    }

    private void modifierCandidature(Candidature candidature) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/candidatureManagement/modifierCandidature.fxml"));
            Parent root = loader.load();

            ModifierCandidature controller = loader.getController();
            controller.setCandidature(candidature);

            Stage stage = new Stage();
            stage.setTitle("Modifier Candidature");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadData();
        } catch (IOException e) {
            System.out.println("Erreur lors du chargement de la fenêtre de modification : " + e.getMessage());
        }
    }

    private void supprimerCandidature(Candidature candidature) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Voulez-vous vraiment supprimer cette candidature ?");
        alert.setContentText("ID Candidature : " + candidature.getIdCandidature());

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            serviceCandidature.supprimer(candidature.getIdCandidature());
            tableView.getItems().remove(candidature);
            System.out.println("Candidature supprimée !");
        }
    }

    public void home_candidature(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Base_Window.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void ajouterCandidature(ActionEvent actionEvent) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouterCandidature.fxml"));
            Parent root = loader.load();


            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();


            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
