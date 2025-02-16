package Controllers;

import entities.Evenement;
import entities.Skill;
import entities.TypeEvenement;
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
import service.EventService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ModifierEvent {

    @javafx.fxml.FXML
    private ComboBox type_Modifier;
    @javafx.fxml.FXML
    private TextArea description_Modifier;
    @javafx.fxml.FXML
    private DatePicker dateFin_Modifier;
    @javafx.fxml.FXML
    private TextField maxParticipants_Modififer;
    @javafx.fxml.FXML
    private Button ModifierEventButton;
    @javafx.fxml.FXML
    private ComboBox SkillsSelection_Modifier;
    @javafx.fxml.FXML
    private TextField nomEvent_Modifier;
    @javafx.fxml.FXML
    private DatePicker dateDebut_Modifier;
    @javafx.fxml.FXML
    private ListView SkillBox_Modifier;

    private Evenement currentEvent;



    @javafx.fxml.FXML
    public void initialize() {
        // Load event types
        type_Modifier.setItems(FXCollections.observableArrayList(TypeEvenement.values()));

        // Load skills from the database
        EventService eventService = new EventService();
        List<Skill> allSkills = eventService.getAllSkills();
        ObservableList<Skill> skillsObservableList = FXCollections.observableArrayList(allSkills);
        SkillsSelection_Modifier.setItems(skillsObservableList);

        // Display only skill names in SkillsSelection_Modifier
        SkillsSelection_Modifier.setCellFactory(param -> new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });

        SkillsSelection_Modifier.setButtonCell(new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });

        // Add the selected skill to SkillBox_Modifier when selected
        SkillsSelection_Modifier.setOnAction(event -> addSkill());
    }


    public void setEventData(Evenement event) {
        this.currentEvent = event;

        // Fill fields with event data
        nomEvent_Modifier.setText(event.getNomEvent());
        description_Modifier.setText(event.getDescription());
        dateDebut_Modifier.setValue(event.getDateDebut().toLocalDate());
        dateFin_Modifier.setValue(event.getDateFin().toLocalDate());
        maxParticipants_Modififer.setText(String.valueOf(event.getMaxParticipants()));
        type_Modifier.setValue(event.getType());

        // Fill the ListView with event's skills
        ObservableList<Skill> skillsList = FXCollections.observableArrayList(event.getSkillsRequired());
        SkillBox_Modifier.setItems(skillsList);

        // Display only skill names in SkillBox_Modifier
        SkillBox_Modifier.setCellFactory(param -> new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });
    }


    @javafx.fxml.FXML
    public void ModifierEventAction(ActionEvent actionEvent) {
        currentEvent.setNomEvent(nomEvent_Modifier.getText());
        currentEvent.setDescription(description_Modifier.getText());
        currentEvent.setDateDebut(dateDebut_Modifier.getValue().atStartOfDay());
        currentEvent.setDateFin(dateFin_Modifier.getValue().atStartOfDay());
        currentEvent.setMaxParticipants(Integer.parseInt(maxParticipants_Modififer.getText()));
        currentEvent.setType((TypeEvenement) type_Modifier.getValue());

        // Retrieve and set selected skills
        List<Skill> selectedSkills = new ArrayList<>(SkillBox_Modifier.getItems());
        currentEvent.setSkillsRequired(selectedSkills);

        // Save updated event to the database
        EventService eventService = new EventService();
        eventService.modifier(currentEvent);

        showAlert("Succès", "L'événement a été modifié avec succès.");

        // Switch back to AffichageEvents page
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AffichageEvents.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            currentStage.setScene(scene);
            currentStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de changer de page.");
        }
    }


    private void showAlert(String succès, String s) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(succès);
        alert.setHeaderText(null);
        alert.setContentText(s);
        alert.showAndWait();
    }


    @FXML
    private void addSkill() {
        Skill selectedSkill = (Skill) SkillsSelection_Modifier.getValue();
        if (selectedSkill != null && !SkillBox_Modifier.getItems().contains(selectedSkill)) {
            SkillBox_Modifier.getItems().add(selectedSkill);
        }
    }

    @FXML
    private void removeSkill() {
        Skill selectedSkill = (Skill) SkillBox_Modifier.getSelectionModel().getSelectedItem();
        if (selectedSkill != null) {
            SkillBox_Modifier.getItems().remove(selectedSkill);
        }
    }



}
