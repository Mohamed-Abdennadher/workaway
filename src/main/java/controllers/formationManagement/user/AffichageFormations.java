package controllers.formationManagement.user;

import controllers.formationManagement.admin.ModifierFormation;
import entities.Formation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import service.FormationService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class AffichageFormations   {

    @javafx.fxml.FXML
    private ListView<Formation> ListFormation_Names;  // ListView for Formation objects
    @javafx.fxml.FXML
    private Label labelNomFormation;
    @javafx.fxml.FXML
    private Label labelDescriptionF;
    @javafx.fxml.FXML
    private Label labelDateDebutF;
    @javafx.fxml.FXML
    private Label labelDateFinF;
    @javafx.fxml.FXML
    private Label maxparticipantslabelF;
    @javafx.fxml.FXML
    private Button ModifierFButton;
    @javafx.fxml.FXML
    private Button SupprimerFButton;
    @javafx.fxml.FXML
    private AnchorPane AffichageFormationPage;
    @javafx.fxml.FXML
    private Button AjouterButton;

    @javafx.fxml.FXML
    public void initialize() throws SQLException {
        loadFormationNames();
    }

    private void loadFormationNames() throws SQLException {
        FormationService formationService = new FormationService();
        List<Formation> allFormations = formationService.getAll();

        ObservableList<Formation> formationList = FXCollections.observableArrayList(allFormations);
        ListFormation_Names.setItems(formationList);

        // CellFactory to display the name of each formation in the ListView
        ListFormation_Names.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Formation formation, boolean empty) {
                super.updateItem(formation, empty);
                setText(empty || formation == null ? null : formation.getNomFormation());
            }
        });
    }

    @javafx.fxml.FXML
    private void handleFormationSelection(javafx.scene.input.MouseEvent event) {
        Formation selectedFormation = ListFormation_Names.getSelectionModel().getSelectedItem();
        if (selectedFormation != null) {
            showFormationDetails(selectedFormation);  // Display the details of the selected formation
        }
    }

    private void showFormationDetails(Formation formation) {
        if (formation != null) {
            labelNomFormation.setText(formation.getNomFormation());
            labelDescriptionF.setText(formation.getDescription());
            labelDateDebutF.setText(formation.getDateDebut().toLocalDate().toString());
            labelDateFinF.setText(formation.getDateFin().toLocalDate().toString());
            maxparticipantslabelF.setText(String.valueOf(formation.getMaxParticipants()));
        } else {
            // Clear the labels if no formation is selected
            labelNomFormation.setText("");
            labelDescriptionF.setText("");
            labelDateDebutF.setText("");
            labelDateFinF.setText("");
            maxparticipantslabelF.setText("");
        }
    }

    @javafx.fxml.FXML
    private void SupprimerFormationAction(ActionEvent actionEvent) {
        Formation selectedFormation = ListFormation_Names.getSelectionModel().getSelectedItem();
        if (selectedFormation != null) {
            Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION,
                    "Voulez-vous vraiment supprimer cette formation ?",
                    ButtonType.YES, ButtonType.NO);
            confirmationAlert.setTitle("Confirmation de suppression");
            confirmationAlert.setHeaderText(null);

            confirmationAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    FormationService formationService = null;
                    try {
                        formationService = new FormationService();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    formationService.supprimer(selectedFormation.getIdFormation());
                    try {
                        loadFormationNames();  // Refresh the list
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
        } else {
            showAlert("Erreur", "Veuillez sélectionner une formation à supprimer.");
        }
    }

    @javafx.fxml.FXML
    public void ModifierAction(ActionEvent actionEvent) throws IOException {
        Formation selectedFormation = ListFormation_Names.getSelectionModel().getSelectedItem();

        if (selectedFormation != null) {
            ModifierFormation controller = SceneSwitch.switchScene(
                    (AnchorPane) AffichageFormationPage.getParent(),
                    "/interfaces/formationManagement/ModifierFormation.fxml" // ✅ FIX: Correct string syntax (no extra characters)
            );

            if (controller != null) {
                controller.setFormationData(selectedFormation);  // ✅ Correct parameter
                System.out.println(selectedFormation.getIdFormation());
            } else {
                System.out.println("Error: Controller is null!");
            }
        } else {
            showAlert("Aucune formation sélectionnée", "Veuillez sélectionner une formation à modifier.");
        }
    }




    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    @javafx.fxml.FXML
    public void AjouterAction(ActionEvent actionEvent) {
        try {
            SceneSwitch.switchScene((AnchorPane) AffichageFormationPage.getParent(), "/interfaces/formationManagement/AjouterFormation.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de changer de page.");
        }
    }


}
