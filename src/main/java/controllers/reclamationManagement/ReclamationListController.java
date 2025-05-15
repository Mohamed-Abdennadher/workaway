//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package controllers.reclamationManagement;

import controllers.BaseWindow;
import entities.Reclamation;
import entities.User;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.ReclamationService;
import service.UserSessionManager;
import utils.UI.SceneSwitch;

public class ReclamationListController {
    private final ReclamationService recService = new ReclamationService();
    private final UserSessionManager userSessionManager = UserSessionManager.getInstance();
    private User currentUser;
    @FXML
    private Button btnAjouterReclamation;
    @FXML
    private Button btnModifier;
    @FXML
    private Button btnSupprimer;
    @FXML
    private Button btnTraiter;
    @FXML
    private ListView<Reclamation> listReclamations;
    @FXML
    private VBox formReclamation;
    @FXML
    private TextField titreField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private Spinner<Integer> avisSpinner;
    @FXML
    private Label messageLabel;
    @FXML
    private Label lblTitre;
    @FXML
    private TextArea txtDescription;
    @FXML
    private Label lblStatut;
    @FXML
    private Label lblUtilisateur;
    @FXML
    private Label lblDate;
    @FXML
    private VBox detailsReclamationPane;
    @FXML
    private TextField searchField;
    private final ReclamationService reclamationService = new ReclamationService();
    private Reclamation reclamationToEdit;
    private BaseWindow baseWindow;
    @FXML
    private ComboBox<String> statutFilter;

    @FXML
    private AnchorPane ajouterpage;



    public ReclamationListController() {
    }


    @FXML
    public void initialize() {
        System.out.println("✅ Initialisation du contrôleur ReclamationListController...");

        // ✅ Fix ListCell to display only ID & Title
        this.listReclamations.setCellFactory(param -> new ListCell<Reclamation>() {
            @Override
            protected void updateItem(Reclamation reclamation, boolean empty) {
                super.updateItem(reclamation, empty);
                if (empty || reclamation == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText("📌 [" + reclamation.getId() + "] " + reclamation.getTitre()); // Display only ID and Title
                }
            }
        });

        // ✅ Display the list of reclamations
        this.afficherReclamations();
    }



    public void setBaseWindow(BaseWindow baseWindow) {
        this.baseWindow = baseWindow;
        System.out.println("✅ baseWindow a été défini !");
    }


    @FXML
    public void afficherReclamations() {
        this.listReclamations.getItems().clear();

        try {
            List<Reclamation> reclamations = this.reclamationService.getAll();
            if (reclamations == null || reclamations.isEmpty()) {
                System.out.println("⚠️ Aucune réclamation trouvée !");
            } else {
                System.out.println("✅ Réclamations récupérées:");
                for (Reclamation r : reclamations) {
                    System.out.println("🆔 ID: " + r.getId() + " | 📌 Titre: " + r.getTitre());
                }
                this.listReclamations.getItems().addAll(reclamations);
            }
        } catch (SQLException e) {
            System.out.println("❌ ERREUR : Impossible de récupérer les réclamations !");
            e.printStackTrace();
        }
    }




    @FXML
    private void clearFormFields() {
        System.out.println("\ud83d\udccc Vérification des champs...");
        System.out.println("titreField : " + String.valueOf(this.titreField));
        System.out.println("descriptionField : " + String.valueOf(this.descriptionField));
        System.out.println("avisSpinner : " + String.valueOf(this.avisSpinner));
        if (this.titreField != null) {
            this.titreField.clear();
            System.out.println("✅ Champ 'titreField' vidé !");
        } else {
            System.out.println("❌ 'titreField' est NULL !");
        }

        if (this.descriptionField != null) {
            this.descriptionField.clear();
            System.out.println("✅ Champ 'descriptionField' vidé !");
        } else {
            System.out.println("❌ 'descriptionField' est NULL !");
        }

        if (this.avisSpinner != null && this.avisSpinner.getValueFactory() != null) {
            this.avisSpinner.getValueFactory().setValue(3);
            System.out.println("✅ Spinner 'avisSpinner' réinitialisé !");
        } else {
            System.out.println("❌ 'avisSpinner' est NULL ou n'a pas de ValueFactory !");
        }

        System.out.println("\ud83e\uddf9 Fin de la remise à zéro des champs !");
    }

    @FXML
    private void ajouterReclamation() throws IOException {
        if (currentUser != null) {
            SceneSwitch.setCurrentUser(currentUser);  // ✅ Store the user
            System.out.println("✅ Utilisateur stocké avant le changement de page : " + currentUser.getName());
        } else {
            System.out.println("❌ ERREUR : Aucun utilisateur connecté !");
        }

        SceneSwitch.switchScene(ajouterpage, "/interfaces/ReclamationView.fxml");
    }




    @FXML
    public void modifierReclamation() {
        Reclamation selectedReclamation = (Reclamation)this.listReclamations.getSelectionModel().getSelectedItem();
        if (selectedReclamation == null) {
            System.out.println("❌ ERREUR : Aucune réclamation sélectionnée !");
        } else {
            try {
                System.out.println("\ud83d\udd04 Intégration de ModifierReclamation.fxml dans la scène principale...");
                FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/interfaces/ModifierReclamation.fxml"));
                Parent root = (Parent)loader.load();
                ModifierReclamationController modifierController = (ModifierReclamationController)loader.getController();
                modifierController.setReclamationToEdit(selectedReclamation);
                if (this.baseWindow != null) {
                    this.baseWindow.getMainRouter().getChildren().clear();
                    this.baseWindow.getMainRouter().getChildren().add(root);
                    System.out.println("✅ Formulaire de modification intégré dans l'application !");
                } else {
                    System.out.println("⚠ `baseWindow` est NULL, changement direct de scène !");
                    Stage stage = (Stage)this.listReclamations.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Modifier Réclamation");
                    stage.show();
                }
            } catch (IOException var6) {
                IOException e = var6;
                System.out.println("❌ ERREUR : Impossible de charger ModifierReclamation.fxml !");
                e.printStackTrace();
            }

        }
    }

    @FXML
    public void annulerReclamation() {
        this.formReclamation.setVisible(false);
    }

    @FXML
    public void supprimerReclamation() {
        Reclamation selectedReclamation = (Reclamation)this.listReclamations.getSelectionModel().getSelectedItem();
        if (selectedReclamation != null && selectedReclamation.getId() != -1) {
            try {
                Alert confirmation = new Alert(AlertType.CONFIRMATION);
                confirmation.setTitle("Confirmation de suppression");
                confirmation.setHeaderText("Voulez-vous vraiment supprimer cette réclamation ?");
                confirmation.setContentText("Réclamation ID : " + selectedReclamation.getId());
                if (confirmation.showAndWait().get() == ButtonType.OK) {
                    this.reclamationService.delete(selectedReclamation.getId());
                    this.afficherReclamations();
                }
            } catch (SQLException var3) {
                SQLException e = var3;
                System.out.println("❌ ERREUR : Impossible de supprimer la réclamation !");
                e.printStackTrace();
            }

        }
    }

    @FXML
    public void afficherDetailsReclamation() {
        if (this.listReclamations == null) {
            System.out.println("❌ ERREUR : listReclamations est NULL !");
        } else {
            Reclamation selectedReclamation = this.listReclamations.getSelectionModel().getSelectedItem();
            if (selectedReclamation == null) {
                System.out.println("⚠ Aucune réclamation sélectionnée !");
            } else {
                System.out.println("🟢 Affichage des détails pour: " + selectedReclamation.getTitre());

                // ✅ Ensure Title is set
                this.lblTitre.setText(selectedReclamation.getTitre() != null ? selectedReclamation.getTitre() : "Titre inconnu");

                // ✅ Ensure Description is set
                this.txtDescription.setText(selectedReclamation.getDescription() != null && !selectedReclamation.getDescription().isEmpty()
                        ? selectedReclamation.getDescription()
                        : "Non disponible");

                // ✅ Ensure Statut is set
                this.lblStatut.setText(selectedReclamation.getStatut() != null ? selectedReclamation.getStatut() : "Non disponible");

                // ✅ Ensure Date is set
                this.lblDate.setText(selectedReclamation.getDate_creation() != null ? selectedReclamation.getDate_creation().toString() : "Date inconnue");

                // ✅ Ensure User is set
                User user = selectedReclamation.getUser();
                if (user != null && user.getName() != null) {
                    this.lblUtilisateur.setText(user.getName());
                    System.out.println("🟢 Utilisateur chargé : " + user.getName());
                } else {
                    this.lblUtilisateur.setText("Utilisateur inconnu");
                }

                // ✅ Show Details Panel
                this.detailsReclamationPane.setVisible(true);
            }
        }
    }




    @FXML
    public void traiterReclamation() {
        System.out.println("✅ Début du traitement d'une réclamation...");
        Reclamation selectedReclamation = (Reclamation)this.listReclamations.getSelectionModel().getSelectedItem();
        if (selectedReclamation != null && selectedReclamation.getId() != -1) {
            User currentUser = this.userSessionManager.getCurrentUser();
            if (currentUser == null) {
                System.out.println("❌ ERREUR : Aucun utilisateur connecté !");
            } else {
                PrintStream var10000 = System.out;
                String var10001 = currentUser.getName();
                var10000.println("\ud83d\udd39 Utilisateur connecté : " + var10001 + " | Rôles: " + String.valueOf(currentUser.getRoles()));
                if (!currentUser.getRoles().stream().map(Enum::name).anyMatch((role) -> {
                    return role.equals("ADMIN");
                })) {
                    System.out.println("\ud83d\udeab Accès refusé : L'utilisateur n'est pas un administrateur !");
                } else {
                    try {
                        URL url = this.getClass().getResource("/interfaces/TraitementForm.fxml");
                        if (url == null) {
                            System.out.println("❌ ERREUR : Fichier FXML introuvable !");
                            return;
                        }

                        FXMLLoader loader = new FXMLLoader(url);
                        Parent traitementForm = (Parent)loader.load();
                        TraitementFormController traitementController = (TraitementFormController)loader.getController();
                        traitementController.setReclamation(selectedReclamation, currentUser.getId(), this);
                        if (this.baseWindow != null) {
                            System.out.println("\ud83d\udd39 Changement de scène via baseWindow...");
                            this.baseWindow.getMainRouter().getChildren().clear();
                            this.baseWindow.getMainRouter().getChildren().add(traitementForm);
                        } else {
                            System.out.println("\ud83d\udd39 Changement de scène classique...");
                            Stage stage = (Stage)this.listReclamations.getScene().getWindow();
                            stage.setScene(new Scene(traitementForm));
                            stage.setTitle("Formulaire de Traitement de Réclamation");
                            stage.show();
                        }

                        System.out.println("✅ Formulaire de traitement affiché avec succès.");
                    } catch (IOException var8) {
                        IOException e = var8;
                        System.out.println("❌ ERREUR : Impossible de charger le formulaire de traitement !");
                        e.printStackTrace();
                    }

                }
            }
        } else {
            System.out.println("❌ Aucune réclamation sélectionnée !");
        }
    }

    public void afficherFormulaireAjout() {
        try {
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/interfaces/ReclamationView.fxml"));
            Parent ajoutReclamationForm = (Parent)loader.load();
            this.formReclamation.getChildren().clear();
            this.formReclamation.getChildren().add(ajoutReclamationForm);
        } catch (IOException var3) {
            IOException e = var3;
            System.out.println("❌ ERREUR : Impossible de charger le formulaire d'ajout !");
            e.printStackTrace();
        }

    }

    private void fillForm(Reclamation reclamation) {
        this.titreField.setText(reclamation.getTitre());
        this.descriptionField.setText(reclamation.getDescription());
        if (this.avisSpinner.getValueFactory() != null) {
            this.avisSpinner.getValueFactory().setValue(reclamation.getAvis());
        } else {
            this.avisSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, reclamation.getAvis()));
        }

    }

    private void resetForm() {
        this.titreField.clear();
        this.descriptionField.clear();
        if (this.avisSpinner.getValueFactory() != null) {
            this.avisSpinner.getValueFactory().setValue(3);
        } else {
            this.avisSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 3));
        }

    }

    @FXML
    public void rechercherReclamation() {
        try {
            String searchText = this.searchField.getText().trim();
            if (searchText.isEmpty()) {
                this.afficherReclamations();
                return;
            }

            int idRecherche = Integer.parseInt(searchText);
            List<Reclamation> resultats = (List)this.recService.getAll().stream().filter((rec) -> {
                return rec.getId() == idRecherche;
            }).collect(Collectors.toList());
            if (resultats.isEmpty()) {
                System.out.println("❌ Aucune réclamation trouvée pour l'ID : " + idRecherche);
            } else {
                System.out.println("✅ Réclamation trouvée pour l'ID : " + idRecherche);
            }

            this.listReclamations.getItems().setAll(resultats);
        } catch (NumberFormatException var4) {
            System.out.println("❌ ERREUR : Veuillez entrer un ID valide !");
        } catch (SQLException var5) {
            SQLException e = var5;
            e.printStackTrace();
        }

    }

    @FXML
    private void resetListReclamations(KeyEvent event) {
        String searchText = this.searchField.getText().trim();
        if (searchText.isEmpty()) {
            this.afficherReclamations();
        }

    }

    @FXML
    private void trierReclamationsAsc() {
        try {
            List<Reclamation> listeTriee = new ArrayList<>(this.listReclamations.getItems());

            // ✅ Check for null dates & sort correctly
            listeTriee.sort(Comparator
                    .comparing((Reclamation r) -> r.getDate_creation() != null ? r.getDate_creation().getTime() : Long.MAX_VALUE)
                    .thenComparingInt(Reclamation::getId));

            this.listReclamations.setItems(FXCollections.observableArrayList(listeTriee));
            System.out.println("✅ Liste triée par date en ordre ASCENDANT !");
        } catch (Exception e) {
            System.out.println("❌ ERREUR: Impossible de trier la liste en ordre ASC ! " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void trierReclamationsDesc() {
        try {
            List<Reclamation> listeTriee = new ArrayList<>(this.listReclamations.getItems());

            // ✅ Check for null dates & sort correctly
            listeTriee.sort(Comparator
                    .comparing((Reclamation r) -> r.getDate_creation() != null ? r.getDate_creation().getTime() : Long.MAX_VALUE)
                    .reversed()
                    .thenComparingInt(Reclamation::getId));

            this.listReclamations.setItems(FXCollections.observableArrayList(listeTriee));
            System.out.println("✅ Liste triée par date en ordre DESCENDANT !");
        } catch (Exception e) {
            System.out.println("❌ ERREUR: Impossible de trier la liste en ordre DESC ! " + e.getMessage());
            e.printStackTrace();
        }
    }


    @FXML
    public void filtrerParStatut() {
        try {
            String selectedStatut = (String)this.statutFilter.getValue();
            if (selectedStatut == null || selectedStatut.equals("Tous")) {
                this.afficherReclamations();
                return;
            }

            List<Reclamation> reclamationsFiltrees = (List)this.recService.getAll().stream().filter((rec) -> {
                return rec.getStatut().equalsIgnoreCase(selectedStatut);
            }).collect(Collectors.toList());
            this.listReclamations.getItems().setAll(reclamationsFiltrees);
            System.out.println("✅ Filtrage par statut : " + selectedStatut + " (" + reclamationsFiltrees.size() + " résultats)");
        } catch (SQLException var3) {
            SQLException e = var3;
            System.out.println("❌ ERREUR : Impossible de filtrer les réclamations !");
            e.printStackTrace();
        }

    }

    @FXML
    private void ouvrirChatbot() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(this.getClass().getResource("/interfaces/Chatbot.fxml"));
            if (this.getClass().getResource("/interfaces/Chatbot.fxml") == null) {
                System.out.println("❌ ERREUR : Impossible de trouver le fichier FXML !");
            } else {
                System.out.println("✅ Fichier FXML trouvé !");
            }

            Parent root = (Parent)fxmlLoader.load();
            Scene scene = new Scene(root);
            Stage chatbotStage = new Stage();
            chatbotStage.setScene(scene);
            chatbotStage.setTitle("Chatbot WorkAway - Gemini AI");
            chatbotStage.show();
        } catch (Exception var5) {
            Exception e = var5;
            System.out.println("❌ ERREUR lors de l'ouverture du chatbot : " + e.getMessage());
            e.printStackTrace();
        }

    }




}
