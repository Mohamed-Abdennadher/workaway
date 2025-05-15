//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package controllers.reclamationManagement;

import controllers.BaseWindow;
import entities.Reclamation;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.ReclamationService;

public class ModifierReclamationController implements Initializable {
    @FXML
    private TextField titreField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private Spinner<Integer> avisSpinner;
    @FXML
    private Label messageLabel;
    private Reclamation reclamationToEdit;
    private ReclamationService recService = new ReclamationService();
    private ReclamationListController reclamationListController;
    private BaseWindow baseWindow;

    public ModifierReclamationController() {
    }

    public void initialize(URL url, ResourceBundle rb) {
        this.avisSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 0));
    }

    public void setBaseWindow(BaseWindow baseWindow) {
        this.baseWindow = baseWindow;
    }

    public void setReclamationToEdit(Reclamation reclamation) {
        if (reclamation == null) {
            System.out.println("❌ ERREUR : Réclamation NULL !");
        } else {
            this.reclamationToEdit = reclamation;
            this.titreField.setText(reclamation.getTitre());
            this.descriptionField.setText(reclamation.getDescription());
            if (this.avisSpinner.getValueFactory() == null) {
                this.avisSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, reclamation.getAvis()));
            } else {
                this.avisSpinner.getValueFactory().setValue(reclamation.getAvis());
            }

            System.out.println("✅ Réclamation chargée pour modification : ID = " + reclamation.getId());
        }
    }

    public void setReclamationListController(ReclamationListController controller) {
        this.reclamationListController = controller;
    }

    @FXML
    public void validerModification() {
        if (this.reclamationToEdit == null) {
            this.messageLabel.setText("Erreur : Aucune réclamation sélectionnée !");
            this.messageLabel.setStyle("-fx-text-fill: red;");
            System.out.println("❌ ERREUR : Aucune réclamation à modifier !");
        } else {
            try {
                String titre = this.titreField.getText().trim();
                String description = this.descriptionField.getText().trim();
                int avis = (Integer)this.avisSpinner.getValue();
                if (titre.isEmpty() || description.isEmpty()) {
                    this.messageLabel.setText("Tous les champs sont obligatoires !");
                    this.messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    System.out.println("❌ ERREUR : Les champs titre et description sont vides !");
                    return;
                }

                this.reclamationToEdit.setTitre(titre);
                this.reclamationToEdit.setDescription(description);
                this.reclamationToEdit.setAvis(avis);
                this.recService.update(this.reclamationToEdit);
                this.messageLabel.setText("Modification enregistrée avec succès !");
                this.messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                System.out.println("✅ Modification enregistrée : " + this.reclamationToEdit.getId());
                if (this.reclamationListController != null) {
                    this.reclamationListController.afficherReclamations();
                }
            } catch (Exception var4) {
                Exception e = var4;
                e.printStackTrace();
                this.messageLabel.setText("Erreur lors de la modification !");
                this.messageLabel.setStyle("-fx-text-fill: red;");
                System.out.println("❌ ERREUR : " + e.getMessage());
            }

        }
    }

    @FXML
    public void retourListe(ActionEvent event) {
        try {
            System.out.println("\ud83d\udd04 Retour à la liste des réclamations...");
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/interfaces/ReclamationList.fxml"));
            Parent root = (Parent)loader.load();
            ReclamationListController reclamationListController = (ReclamationListController)loader.getController();
            if (this.baseWindow != null) {
                this.baseWindow.getMainRouter().getChildren().clear();
                this.baseWindow.getMainRouter().getChildren().add(root);
                System.out.println("✅ Retour réussi à `ReclamationList.fxml` dans l'application !");
            } else {
                System.out.println("⚠ `baseWindow` est NULL, changement direct de scène !");
                Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Liste des Réclamations");
                stage.show();
            }
        } catch (IOException var6) {
            IOException e = var6;
            System.out.println("❌ ERREUR : Impossible de charger `ReclamationList.fxml` !");
            e.printStackTrace();
        }

    }
}
