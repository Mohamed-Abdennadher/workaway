package controllers.candidatureManagement.representative;

import entities.Candidature;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import service.ServiceCandidature;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class ModifierCandidature {

    @FXML
    private TextField idCvField;

    @FXML
    private TextField lienCvField;

    private File selectedFile;
    private Candidature candidature;
    private final ServiceCandidature serviceCandidature = new ServiceCandidature();

    public void setCandidature(Candidature candidature) {
        this.candidature = candidature;
        idCvField.setText(String.valueOf(candidature.getIdCv()));
        lienCvField.setText("CV_" + candidature.getIdCandidature() + ".pdf");
    }

    @FXML
    void chooseFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un fichier CV");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.docx"));
        selectedFile = fileChooser.showOpenDialog(new Stage());
        if (selectedFile != null) {
            lienCvField.setText(selectedFile.getName());
        }
    }

    @FXML
    void sauvegarderModification(ActionEvent event) {
        try {
            candidature.setIdCv(Integer.parseInt(idCvField.getText()));

            if (selectedFile != null) {
                byte[] fileContent = Files.readAllBytes(selectedFile.toPath());
                candidature.setLienCv(fileContent);
            }

            serviceCandidature.modifier(candidature);
            System.out.println("Candidature modifiée avec succès !");
            fermerFenetre();
        } catch (IOException e) {
            System.out.println("Erreur lors de la lecture du fichier : " + e.getMessage());
        }
    }

    @FXML
    void annuler(ActionEvent event) {
        fermerFenetre();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) idCvField.getScene().getWindow();
        stage.close();
    }
}
