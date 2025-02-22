package controllers.visaManagement.user;

import entities.Visa;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import service.ServiceVisa;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

public class modifierVisa {

    @FXML
    private TextField typeDocField;
    @FXML
    private TextField lienPaiementField;
    @FXML
    private TextField filePathField;

    private Visa visa;
    private final ServiceVisa serviceVisa = new ServiceVisa();

    public void setVisa(Visa visa) {
        this.visa = visa;
        typeDocField.setText(visa.getTypeDoc());
        lienPaiementField.setText(visa.getLienPaiement());
    }

    @FXML
    private void choisirFichier() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner un fichier");
        File file = fileChooser.showOpenDialog(new Stage());

        if (file != null) {
            filePathField.setText(file.getAbsolutePath());
        }
    }

    @FXML
    private void enregistrerModifications() {
        visa.setTypeDoc(typeDocField.getText());
        visa.setLienPaiement(lienPaiementField.getText());

        if (!filePathField.getText().isEmpty()) {
            try {
                byte[] fileBytes = Files.readAllBytes(Paths.get(filePathField.getText()));
                visa.setFichier(fileBytes);
            } catch (Exception e) {
                System.out.println("Erreur lors de la lecture du fichier : " + e.getMessage());
            }
        }

        serviceVisa.modifier(visa);
        fermerFenetre();
    }

    @FXML
    private void fermerFenetre() {
        Stage stage = (Stage) typeDocField.getScene().getWindow();
        stage.close();
    }
}
