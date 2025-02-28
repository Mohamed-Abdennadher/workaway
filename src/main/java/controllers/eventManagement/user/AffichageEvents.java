package controllers.eventManagement.user;

import controllers.eventManagement.admin.ModifierEvent;
import entities.Evenement;
import entities.Skill;
import entities.User;
import entities.UserSession;
import enums.Role;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import service.EmailService;
import service.EventService;
import utils.UI.SceneSwitch;
import service.UserServise;

import java.io.IOException;
import java.util.List;

public class AffichageEvents  {
    @javafx.fxml.FXML
    private ListView<Evenement> ListEvent_Names;  // ListView avec des objets Evenement
    @javafx.fxml.FXML
    private Label labelNomEvent;
    @javafx.fxml.FXML
    private Label labelDateFin;
    @javafx.fxml.FXML
    private Button AjouterButton1;
    @javafx.fxml.FXML
    private ListView skillsListView;
    @javafx.fxml.FXML
    private AnchorPane AfficheEventPage;
    @javafx.fxml.FXML
    private Label labelType;
    @javafx.fxml.FXML
    private Button ButtonJoinEvent;
    @javafx.fxml.FXML
    private Label maxparticipantslabel;
    @javafx.fxml.FXML
    private Label labelDateDebut;
    @javafx.fxml.FXML
    private Button ModifierButton;
    @javafx.fxml.FXML
    private Button SupprimerButton;
    @javafx.fxml.FXML
    private Button VOIRLISTE;
    @javafx.fxml.FXML
    private Label labelDescription;
    @javafx.fxml.FXML
    private Label nombre_deParticipantsLabel;




    public void initialize() {
        loadEventNames();
        if (skillsListView == null) {
            System.out.println("skillsListView is null!");
        } else {
            System.out.println("skillsListView is loaded successfully!");
        }
          User currentUser = UserSession.getInstance().getUser();

        if (currentUser != null) {
            // Vérifier si l'utilisateur a un rôle ADMIN ou REPRESENTATIVE
            boolean isAdminOrRep = currentUser.getRoles().contains(Role.ADMIN) ||
                    currentUser.getRoles().contains(Role.REPRESENTATIVE);

            // Si ce n'est pas un ADMIN ou un REPRESENTATIVE, cacher les boutons
            if (!isAdminOrRep) {
                SupprimerButton.setVisible(false);
                ModifierButton.setVisible(false);
                AjouterButton1.setVisible(false);
                VOIRLISTE.setVisible(false);
            }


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
            nombre_deParticipantsLabel.setText(String.valueOf(event.getCurrentParticipants()));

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
    public void ModifierAction(ActionEvent actionEvent) throws IOException {
        Evenement selectedEvent = ListEvent_Names.getSelectionModel().getSelectedItem();
        if (selectedEvent != null) {
            ModifierEvent controller = SceneSwitch.switchScene((AnchorPane) AfficheEventPage.getParent(), "/interfaces/eventManagement/ModifierEvent.fxml");
            if (controller != null) {
                controller.setEventData(selectedEvent);
                System.out.println(selectedEvent.getIdEvent());
                System.out.println(controller);
            } else {
                System.out.println("Error: Controller is null!");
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


    @javafx.fxml.FXML
    public void Ajouter(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene((AnchorPane) AfficheEventPage.getParent(), "/interfaces/eventManagement/AjouterEvent.fxml");

    }

    @javafx.fxml.FXML
    private void ActionJoinEvent() {
        Evenement selectedEvent = ListEvent_Names.getSelectionModel().getSelectedItem();

        if (selectedEvent != null) {
            // Récupérer l'utilisateur actuel
            User currentUser = UserSession.getInstance().getUser();

            if (currentUser != null) {
                EventService eventService = new EventService();

                // Vérifier si l'utilisateur est déjà inscrit
                if (eventService.estDejaInscrit(selectedEvent.getIdEvent(), currentUser.getId())) {
                    showAlert("Erreur", "Vous êtes déjà inscrit à cet événement !");
                    return;
                }

                eventService.ajouterParticipant(selectedEvent.getIdEvent(), currentUser.getId());

                // Mettre à jour l’affichage du nombre de participants
                selectedEvent.setCurrentParticipants(selectedEvent.getCurrentParticipants() + 1);
                nombre_deParticipantsLabel.setText(String.valueOf(selectedEvent.getCurrentParticipants()));

                showAlert("Succès", "Vous avez rejoint l'événement avec succès !");
            } else {
                showAlert("Erreur", "Utilisateur non connecté !");
            }
        } else {
            showAlert("Erreur", "Veuillez sélectionner un événement à rejoindre !");
        }
    }



    @javafx.fxml.FXML
    public void ActionVOIRLISTE(ActionEvent actionEvent) throws IOException {
        SceneSwitch.switchScene((AnchorPane) AfficheEventPage.getParent(), "/interfaces/eventManagement/ListeInvitees.fxml");

    }







}

