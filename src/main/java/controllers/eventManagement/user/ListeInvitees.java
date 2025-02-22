package controllers.eventManagement.user;

import service.UserServise ;
import entities.Evenement;
import entities.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.AnchorPane;
import service.EventService;

import java.util.List;

public class ListeInvitees {


    @javafx.fxml.FXML
    private AnchorPane ListeInviteesEventPage;
    @javafx.fxml.FXML
    private Label LabelPrenom;
    @javafx.fxml.FXML
    private ListView ListEvent_Names;
    @javafx.fxml.FXML
    private Button AjouterButton1;
    @javafx.fxml.FXML
    private Label Labelage;
    @javafx.fxml.FXML
    private Label Labelemail;
    @javafx.fxml.FXML
    private Label LabelNom;
    @javafx.fxml.FXML
    private Label labelNomEvent;
    @javafx.fxml.FXML
    private ListView ListeInvitees;
    @javafx.fxml.FXML
    private Label labelDateFin;

    @javafx.fxml.FXML
    public void initialize() {
        loadEventNames(); // Charger la liste des événements
    }

    private void loadEventNames() {
        EventService eventService = new EventService();
        List<Evenement> allEvents = eventService.getAll(); // Récupérer tous les événements

        ObservableList<Evenement> eventList = FXCollections.observableArrayList(allEvents);
        ListEvent_Names.setItems(eventList);

        // Afficher seulement le nom des événements dans la ListView
        ListEvent_Names.setCellFactory(param -> new ListCell<Evenement>() {
            @Override
            protected void updateItem(Evenement event, boolean empty) {
                super.updateItem(event, empty);
                setText(empty || event == null ? null : event.getNomEvent());
            }
        });

        // Ajouter un écouteur pour détecter les changements de sélection
        ListEvent_Names.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                loadInviteesForEvent((Evenement) newValue); // Charger les invités de cet événement
            }
        });
    }

    private void loadInviteesForEvent(Evenement event) {
        UserServise userService = new UserServise();
        List<User> invitees = userService.getUsersByEvent(event.getIdEvent()); // Récupérer les invités

        ObservableList<User> inviteeList = FXCollections.observableArrayList(invitees);
        ListeInvitees.setItems(inviteeList);

        // Afficher seulement le nom des invités dans la liste
        ListeInvitees.setCellFactory(param -> new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.getName() + " " + user.getSurname());
            }
        });

        // Ajouter un écouteur pour afficher les détails de l'invité sélectionné
        ListeInvitees.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                showInviteeDetails((User) newValue);
            }
        });
    }


    private void showInviteeDetails(User user) {
        LabelNom.setText(user.getName());
        LabelPrenom.setText(user.getSurname());
        Labelage.setText(String.valueOf(user.getAge())); // Convertir en String
        Labelemail.setText(user.getEmail());
    }




}
