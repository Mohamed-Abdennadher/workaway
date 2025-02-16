package Controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;

import entities.Evenement;
import entities.Skill;
import entities.TypeEvenement;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import service.EventService;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AjouterEvent {

    @FXML
    private DatePicker dateDebut;
    @FXML
    private TextField nomEvent;
    @FXML
    private TextArea description;
    @FXML
    private DatePicker dateFin;
    @FXML
    private TextField maxParticipants;
    @FXML
    private Button ValiderEventButton;
    @FXML
    private ComboBox<TypeEvenement> type;
    @FXML
    private ComboBox<Skill> SkillsSelection;  // Specify type Skill
    @FXML
    private ListView<Skill> SkillBox;  // Specify type Skill
    @FXML
    private AnchorPane Sk;
    private AnchorPane AfficheEventPage;

    @FXML
    public void initialize() {
        // Initialize TypeEvenement ComboBox
        type.setItems(FXCollections.observableArrayList(TypeEvenement.values()));

        // Load skills from the database into SkillsSelection
        EventService eventService = new EventService();
        List<Skill> allSkills = eventService.getAllSkills();
        ObservableList<Skill> skillsObservableList = FXCollections.observableArrayList(allSkills);
        SkillsSelection.setItems(skillsObservableList);

        // Display only the skill name in SkillsSelection
        SkillsSelection.setCellFactory(param -> new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });

        SkillsSelection.setButtonCell(new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });

        // Add the selected skill to SkillBox when selected
        SkillsSelection.setOnAction(event -> {
            Skill selectedSkill = SkillsSelection.getValue();
            if (selectedSkill != null && !SkillBox.getItems().contains(selectedSkill)) {
                SkillBox.getItems().add(selectedSkill);
            }
        });

        // Display only skill names in SkillBox
        SkillBox.setCellFactory(param -> new ListCell<Skill>() {
            @Override
            protected void updateItem(Skill skill, boolean empty) {
                super.updateItem(skill, empty);
                setText(empty || skill == null ? null : skill.getName());
            }
        });
    }

    @FXML
    public void ValiderEventAction(javafx.event.ActionEvent actionEvent) {
        String nom = nomEvent.getText();
        String desc = description.getText();
        TypeEvenement typeEvenement = type.getValue();
        LocalDate dateDebutValue = dateDebut.getValue();
        LocalDate dateFinValue = dateFin.getValue();
        int maxPart;

        // Validate fields
        if (nom.isEmpty() || desc.isEmpty() || typeEvenement == null || dateDebutValue == null || dateFinValue == null || maxParticipants.getText().isEmpty()) {
            showAlert("Champs manquants", "Veuillez remplir tous les champs.");
            return;
        }

        // Validate maxParticipants as an integer
        try {
            maxPart = Integer.parseInt(maxParticipants.getText());
        } catch (NumberFormatException e) {
            showAlert("Valeur incorrecte", "Le champ Max Participants doit être un nombre.");
            return;
        }

        // Create Evenement object
        Evenement evenement = new Evenement();
        evenement.setNomEvent(nom);
        evenement.setDescription(desc);
        evenement.setType(typeEvenement);
        evenement.setDateDebut(dateDebutValue.atStartOfDay());
        evenement.setDateFin(dateFinValue.atStartOfDay());
        evenement.setMaxParticipants(maxPart);

        // Retrieve and set selected skills
        List<Skill> selectedSkills = new ArrayList<>(SkillBox.getItems());
        evenement.setSkillsRequired(selectedSkills);

        // Save the event using EventService
        EventService eventService = new EventService();
        eventService.ajouter(evenement);

        // Show success message and clear fields
        showAlert("Succès", "L'événement a été ajouté avec succès.");
        clearFields();

        // Change scene to AfficheEventPage
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/AffichageEvents.fxml"));
                Parent root = loader.load();


                // Create a new scene
                Scene scene = new Scene(root);

                // Get the current stage
                Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();

                // Set the new scene on the current stage
                currentStage.setScene(scene);
                currentStage.show();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void clearFields() {
        nomEvent.clear();
        description.clear();
        type.setValue(null);
        dateDebut.setValue(null);
        dateFin.setValue(null);
        maxParticipants.clear();
        SkillBox.getItems().clear();
    }


}
