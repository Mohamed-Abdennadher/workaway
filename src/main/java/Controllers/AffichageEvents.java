package Controllers;
import entities.Evenement;
import entities.Skill;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import service.EventService;

import java.io.IOException;
import java.util.List;

public class AffichageEvents {
    @javafx.fxml.FXML
    private ListView<Evenement> ListEvent_Names;  // ListView avec des objets Evenement
    @javafx.fxml.FXML
    private Label labelType;
    @javafx.fxml.FXML
    private Label labelDateDebut;
    @javafx.fxml.FXML
    private Label labelNomEvent;
    @javafx.fxml.FXML
    private Label labelDateFin;
    @javafx.fxml.FXML
    private Label labelDescription;
    @javafx.fxml.FXML
    private Label maxparticipantslabel;
    @javafx.fxml.FXML
    private ListView<Skill> skillsListView;
    @javafx.fxml.FXML
    private Button SupprimerButton;
    @javafx.fxml.FXML
    private Button ModifierButton;
    @javafx.fxml.FXML
    private AnchorPane AfficheEventPage;

    public void initialize() {
        loadEventNames();
        if (skillsListView == null) {
            System.out.println("skillsListView is null!");
        } else {
            System.out.println("skillsListView is loaded successfully!");
        }
    }

    private void loadEventNames() {
        EventService eventService = new EventService();
        List<Evenement> allEvents = eventService.getAll();

        ObservableList<Evenement> eventList = FXCollections.observableArrayList(allEvents);
        ListEvent_Names.setItems(eventList);

        // CellFactory pour afficher le nom de l'événement dans la ListView
        ListEvent_Names.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Evenement event, boolean empty) {
                super.updateItem(event, empty);
                setText(empty || event == null ? null : event.getNomEvent());
            }
        });
    }


    @javafx.fxml.FXML
    private void handleEventSelection(javafx.scene.input.MouseEvent event) {
        Evenement selectedEvent = (Evenement) ListEvent_Names.getSelectionModel().getSelectedItem();
        if (selectedEvent != null) {
            showEventDetails(selectedEvent);  // Affiche les détails
        }
    }


    private void showEventDetails(Evenement event) {
        if (event != null) {
            labelNomEvent.setText(event.getNomEvent());
            labelDescription.setText(event.getDescription());
            labelType.setText(event.getType().toString());
            labelDateDebut.setText(event.getDateDebut().toLocalDate().toString());
            labelDateFin.setText(event.getDateFin().toLocalDate().toString());
            maxparticipantslabel.setText(String.valueOf(event.getMaxParticipants()));

            // Remplir le ListView avec les compétences
            ObservableList<Skill> skillsList = FXCollections.observableArrayList(event.getSkillsRequired());
            skillsListView.setItems(skillsList);

            // Afficher uniquement le nom des compétences dans le ListView
            skillsListView.setCellFactory(param -> new ListCell<Skill>() {
                @Override
                protected void updateItem(Skill skill, boolean empty) {
                    super.updateItem(skill, empty);
                    setText(empty || skill == null ? null : skill.getName());
                }
            });
        } else {
            labelNomEvent.setText("");
            labelDescription.setText("");
            labelType.setText("");
            labelDateDebut.setText("");
            labelDateFin.setText("");
            maxparticipantslabel.setText("");
            skillsListView.getItems().clear();
        }
    }
    //////methode de suppresseion
    @javafx.fxml.FXML
    private void SupprimerAction() {
        // Récupérer l'événement sélectionné
        Evenement selectedEvent = ListEvent_Names.getSelectionModel().getSelectedItem();
        if (selectedEvent != null) {
            // Confirmer la suppression avec une boîte de dialogue
            Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION,
                    "Voulez-vous vraiment supprimer cet événement ?",
                    ButtonType.YES, ButtonType.NO);
            confirmationAlert.setTitle("Confirmation de suppression");
            confirmationAlert.setHeaderText(null);

            confirmationAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    // Appeler la méthode de suppression dans EventService
                    EventService eventService = new EventService();
                    eventService.supprimer(selectedEvent.getIdEvent());

                    // Rafraîchir la liste des événements
                    loadEventNames();
                }
            });
        } else {
            // Afficher un message d'erreur si aucun événement n'est sélectionné
            Alert errorAlert = new Alert(Alert.AlertType.ERROR, "Veuillez sélectionner un événement à supprimer.");
            errorAlert.setTitle("Erreur");
            errorAlert.setHeaderText(null);
            errorAlert.showAndWait();
        }
    }




    @javafx.fxml.FXML
    public void ModifierAction(ActionEvent actionEvent) {
        Evenement selectedEvent = ListEvent_Names.getSelectionModel().getSelectedItem();  // Get the selected event
        if (selectedEvent != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ModifierEvent.fxml"));
                Parent root = loader.load();

                // Pass the data to ModifierEvent controller
                ModifierEvent controller = loader.getController();
                controller.setEventData(selectedEvent);

                // Create a new scene
                Scene scene = new Scene(root);

                // Get the current stage
                Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();

                // Set the new scene on the current stage
                currentStage.setScene(scene);
                currentStage.show();
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Erreur", "Impossible de changer de page.");
            }
        } else {
            showAlert("Aucun événement sélectionné", "Veuillez sélectionner un événement à modifier.");
        }


    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}

