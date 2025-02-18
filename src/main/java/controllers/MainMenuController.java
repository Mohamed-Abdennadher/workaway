package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import java.net.URL;
import javafx.scene.control.Button;

public class MainMenuController {

    @FXML
    private Text welcomeText;

    @FXML
    private Button consultTraitementsButton;

    @FXML
    public void initialize() {
        int userId = 1;  // Example: récupérer dynamiquement l'ID utilisateur ici
        welcomeText.setText("Bienvenue Utilisateur (ID : " + userId + ") sur WorkAway – Gérez vos réclamations internationales facilement.");

        // Animation d'apparition pour le texte de bienvenue
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(2), welcomeText);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    @FXML
    public void allerAjouterReclamation() {
        changerScene("/ReclamationView.fxml", "Ajouter une Réclamation");
    }

    @FXML
    private void consulterTraitements() {
        try {
            System.out.println("🔄 Chargement de TraitementReclamationList.fxml...");
            URL fxmlUrl = getClass().getResource("/TraitementReclamationList.fxml");

            if (fxmlUrl == null) {
                System.out.println("❌ ERREUR : TraitementReclamationList.fxml introuvable !");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            System.out.println("✅ Chargement réussi !");

            Stage stage = (Stage) consultTraitementsButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste des Traitements");
            stage.show();
        } catch (Exception e) {
            System.out.println("❌ ERREUR : Impossible de charger TraitementReclamationList.fxml !");
            e.printStackTrace();
        }
    }

    @FXML
    public void allerConsulterReclamations() {
        System.out.println("🟢 Bouton 'Consulter mes Réclamations' cliqué !");

        String fxmlFile = "/ReclamationList.fxml";
        System.out.println("📂 Vérification du fichier FXML : " + fxmlFile);

        URL fxmlUrl = getClass().getResource(fxmlFile);
        if (fxmlUrl == null) {
            System.out.println("❌ ERREUR : Impossible de trouver " + fxmlFile);
            return;
        }

        changerScene(fxmlFile, "Liste de vos Réclamations");
    }

    private void changerScene(String fxmlFile, String title) {
        try {
            System.out.println("📂 Chargement de la scène : " + fxmlFile);

            URL fxmlUrl = getClass().getResource(fxmlFile);

            if (fxmlUrl == null) {
                System.out.println("❌ ERREUR : Impossible de trouver " + fxmlFile);
                return;
            }

            System.out.println("✅ Fichier trouvé, chargement en cours...");

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            System.out.println("✅ Chargement FXML terminé !");

            Stage stage = (Stage) welcomeText.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();

        } catch (Exception e) {
            System.out.println("❌ ERREUR : Problème lors du chargement de la scène !");
            e.printStackTrace();
        }
    }
}
