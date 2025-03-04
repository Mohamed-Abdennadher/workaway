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
import javafx.stage.Stage;
import service.ServiceCandidature;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class afficherCandidaturer {

    @FXML
    private ListView<String> listViewCandidatures;

    @FXML
    private Button btnModifier, btnSupprimer, btnAccueil, btnAjouter, btnTrier;

    private final ServiceCandidature serviceCandidature = new ServiceCandidature();
    private final ObservableList<String> candidatureList = FXCollections.observableArrayList();
    private boolean ascendingOrder = true; // Sorting direction

    @FXML
    public void initialize() {
        loadData();
    }

    private void loadData() {
        try {
            List<Candidature> candidatures = serviceCandidature.getAll();
            candidatureList.clear();
            for (Candidature c : candidatures) {
                String fileName = (c.getLienCv() != null) ? "CV_" + c.getIdCandidature() + ".pdf" : "Aucun fichier";
                candidatureList.add("ID: " + c.getIdCandidature() + " | Type: " + c.getIdCv() + " | " + fileName);
            }
            listViewCandidatures.setItems(candidatureList);
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors du chargement des candidatures : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void trierCandidatures() {
        FXCollections.sort(candidatureList, (c1, c2) -> {
            int id1 = Integer.parseInt(c1.split("\\|")[0].replaceAll("[^0-9]", "").trim());
            int id2 = Integer.parseInt(c2.split("\\|")[0].replaceAll("[^0-9]", "").trim());
            return ascendingOrder ? Integer.compare(id1, id2) : Integer.compare(id2, id1);
        });
        ascendingOrder = !ascendingOrder;
    }

    @FXML
    public void modifierCandidature(ActionEvent event) {
        String selectedItem = listViewCandidatures.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Erreur", "Veuillez sélectionner une candidature à modifier.", Alert.AlertType.WARNING);
            return;
        }
        Candidature candidature = extractCandidatureFromString(selectedItem);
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
            showAlert("Erreur", "Erreur lors du chargement de la fenêtre de modification : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimerCandidature(ActionEvent event) {
        String selectedItem = listViewCandidatures.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Erreur", "Veuillez sélectionner une candidature à supprimer.", Alert.AlertType.WARNING);
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Voulez-vous vraiment supprimer cette candidature ?");
        alert.setContentText(selectedItem);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Candidature candidature = extractCandidatureFromString(selectedItem);
            serviceCandidature.supprimer(candidature.getIdCandidature());
            loadData();
        }
    }

    private Candidature extractCandidatureFromString(String selectedItem) {
        String[] parts = selectedItem.split("\\|");

        // ✅ Extract values properly
        int idCandidature = Integer.parseInt(parts[0].replaceAll("[^0-9]", "").trim());
        String userId = parts[1].trim();  // ✅ Extract user_id as a String
        int idCv = Integer.parseInt(parts[2].replaceAll("[^0-9]", "").trim());

        return new Candidature(idCandidature, userId, idCv, new byte[0]);
    }


    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void home_candidature(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/interfaces/Base_Window.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors du retour à l'accueil : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void ajouterCandidature(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouterCandidature.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'ajout d'une candidature : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}
