package controllers.offreManagement.representative;

import entities.Offre;
import entities.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import service.EmailService;
import service.OfferService;
import entities.Entreprise;
import service.EntrepriseService;
import utils.UI.SceneSwitch;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import service.UserServise;
import java.util.stream.Collectors;

public class RepresentantOffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation,
            labelDatePub, labelDateExp, labelNbrEmployes;

    @FXML
    private Button goBackButton, modifierButton, supprimerButton, entretienButton, refuserButton;

    @FXML
    private ListView<String> userListView;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> sortBox;

    @FXML
    private AnchorPane rootPane;

    private Offre currentOffre;
    private final OfferService offerService = new OfferService();
    private final UserServise userService = new UserServise();
    private String selectedUserId = null;
    private List<User> appliedUsers;

    public void setOffreDetails(Offre offre) {
        this.currentOffre = offre;

        if (offre != null) {
            labelTitre.setText("Titre: " + offre.getTitre_offre());
            labelDescription.setText("Description: " + offre.getDescription());
            labelSalaire.setText("Salaire: " + offre.getSalaire());
            labelTypeContrat.setText("Type: " + offre.getType_contrat());
            labelLocalisation.setText("Localisation: " + offre.getLocalisation());
            labelDatePub.setText("Publiée le: " + offre.getDate_pub());
            labelDateExp.setText("Expire le: " + offre.getDate_exp());
            labelNbrEmployes.setText("Nombre d'employés requis: " + offre.getNbr_employes_requis());

            // ✅ Check if the offer is expired
            LocalDateTime now = LocalDateTime.now();
            boolean isExpired = offre.getDate_exp() != null && offre.getDate_exp().isBefore(now);

            // ✅ Hide buttons if the offer is expired
            modifierButton.setVisible(!isExpired);
            entretienButton.setVisible(!isExpired);
            refuserButton.setVisible(!isExpired);

            if (isExpired) {
                System.out.println("❌ Offre Expired: Hiding 'Modifier', 'Passer au Entretien', and 'Refuser' buttons.");
            } else {
                System.out.println("✅ Offre Active: Buttons remain visible.");
            }
        }

        setupFilters();
        loadAppliedUsers();
    }


    @FXML
    private void goBack() {
        try {
            System.out.println("✅ Returning to F_D_ConsulterOffresRepresentant.fxml...");

            if (rootPane == null) {
                System.out.println("❌ Error: rootPane is NULL!");
                return;
            }

            ConsulterOffresRepresentantController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/offreManagement/F_D_ConsulterOffresRepresentant.fxml"
            );

            if (controller != null && currentOffre != null) {
                EntrepriseService entrepriseService = new EntrepriseService();
                Entreprise entreprise = entrepriseService.getById(currentOffre.getId_entreprise());

                if (entreprise != null) {
                    controller.setEntreprise(entreprise);
                    System.out.println("✅ Entreprise restored: " + entreprise.getNom_entreprise());
                } else {
                    System.out.println("❌ Error: Entreprise not found when going back!");
                }
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Could not load F_D_ConsulterOffresRepresentant.fxml!");
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierOffre() {
        try {
            if (currentOffre == null) {
                System.out.println("❌ Error: No offer selected for modification!");
                return;
            }

            System.out.println("✅ Opening modification window for offer: " + currentOffre.getTitre_offre());

            RepresentantModifierOffreController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/offreManagement/H_B_RepresentantModifierOffre.fxml"
            );

            if (controller != null) {
                controller.setOffreDetails(currentOffre, this);
                System.out.println("✅ Offer details passed successfully: " + currentOffre.getTitre_offre());
            } else {
                System.out.println("❌ Error: Controller is NULL in modifierOffre!");
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Could not load H_B_RepresentantModifierOffre.fxml!");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("❌ Unexpected Error in modifierOffre: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void supprimerOffre() {
        if (currentOffre != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de Suppression");
            alert.setHeaderText("Supprimer l'Offre");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer cette offre ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                offerService.supprimer(currentOffre.getId_offre());
                System.out.println("✅ Offre supprimée avec succès !");
                goBackAndRefresh();
            }
        }
    }

    @FXML
    private void goBackAndRefresh() {
        try {
            System.out.println("✅ Refreshing F_D_ConsulterOffresRepresentant.fxml...");

            if (rootPane == null) {
                System.out.println("❌ Error: rootPane is NULL!");
                return;
            }

            ConsulterOffresRepresentantController controller = SceneSwitch.switchScene(
                    rootPane, "/interfaces/offreManagement/F_D_ConsulterOffresRepresentant.fxml"
            );

            if (controller != null && currentOffre != null) {
                EntrepriseService entrepriseService = new EntrepriseService();
                Entreprise entreprise = entrepriseService.getById(currentOffre.getId_entreprise());

                if (entreprise != null) {
                    controller.setEntreprise(entreprise);
                    System.out.println("✅ Entreprise restored: " + entreprise.getNom_entreprise());
                } else {
                    System.out.println("❌ Error: Entreprise not found after deleting offer!");
                }
            }

        } catch (IOException e) {
            System.out.println("❌ Error: Could not load F_D_ConsulterOffresRepresentant.fxml!");
            e.printStackTrace();
        }
    }

    public void refreshOffreDetails(Offre updatedOffre) {
        this.currentOffre = updatedOffre;

        labelTitre.setText("Titre: " + updatedOffre.getTitre_offre());
        labelDescription.setText("Description: " + updatedOffre.getDescription());
        labelSalaire.setText("Salaire: " + updatedOffre.getSalaire());
        labelTypeContrat.setText("Type: " + updatedOffre.getType_contrat());
        labelLocalisation.setText("Localisation: " + updatedOffre.getLocalisation());
        labelDatePub.setText("Publiée le: " + updatedOffre.getDate_pub());
        labelDateExp.setText("Expire le: " + updatedOffre.getDate_exp());
        labelNbrEmployes.setText("Nombre d'employés requis: " + updatedOffre.getNbr_employes_requis()); // ✅ Added display
    }

    private void loadAppliedUsers() {
        try {
            appliedUsers = userService.getUsersByOffer(currentOffre.getId_offre());

            // Ajouter un statut par défaut si l'utilisateur n'en a pas
            for (User user : appliedUsers) {
                if (user.getStatus() == null || user.getStatus().isEmpty()) {
                    user.setStatus("En attente d'affectation");
                    userService.updateApplicationStatus(user.getId(), currentOffre.getId_offre(), "En attente d'affectation");
                }
            }

            applyFilters();
        } catch (SQLException e) {
            System.out.println("❌ Error loading applied users: " + e.getMessage());
        }
    }

    private void updateButtons() {
        boolean userSelected = (selectedUserId != null);
        entretienButton.setDisable(!userSelected);
        refuserButton.setDisable(!userSelected);
    }

    @FXML
    private void passerEntretien() {
        if (selectedUserId == null) return;

        try {
            // ✅ Get user details
            User selectedUser = appliedUsers.stream()
                    .filter(user -> user.getId().equals(selectedUserId))
                    .findFirst()
                    .orElse(null);

            if (selectedUser == null) {
                System.out.println("❌ Error: User not found!");
                return;
            }

            // ✅ Update status in the database
            userService.updateApplicationStatus(selectedUserId, currentOffre.getId_offre(), "Passer au Entretien");

            // ✅ Send email notification
            EmailService emailService = new EmailService();
            String subject = "🎉 Félicitations! Vous êtes sélectionné pour un entretien!";
            String emailBody = "Bonjour " + selectedUser.getName() + ",\n\n" +
                    "Nous avons le plaisir de vous informer que vous avez été sélectionné pour passer un entretien " +
                    "pour le poste: " + currentOffre.getTitre_offre() + ".\n\n" +
                    "📅 Date limite: " + currentOffre.getDate_exp() + "\n" +
                    "📍 Lieu: " + currentOffre.getLocalisation() + "\n\n" +
                    "Veuillez vous connecter à votre compte pour plus de détails et planifier votre entretien.\n\n" +
                    "Cordialement,\n" +
                    "L'équipe WorkAway";

            emailService.sendEmail(selectedUser.getEmail(), subject, emailBody);

            // ✅ Refresh UI after status update
            refreshUserList();
            System.out.println("📧 Email sent successfully to: " + selectedUser.getEmail());

        } catch (SQLException e) {
            System.out.println("❌ Error updating status: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }



    // ✅ Marquer l'utilisateur comme "Refusé"
    @FXML
    private void refuserUser() {
        if (selectedUserId == null) return;

        try {
            // ✅ Get user details
            User selectedUser = appliedUsers.stream()
                    .filter(user -> user.getId().equals(selectedUserId))
                    .findFirst()
                    .orElse(null);

            if (selectedUser == null) {
                System.out.println("❌ Error: User not found!");
                return;
            }

            // ✅ Update status in the database
            userService.updateApplicationStatus(selectedUserId, currentOffre.getId_offre(), "Refusé");

            // ✅ Send rejection email
            EmailService emailService = new EmailService();
            String subject = "📢 Mise à jour de votre candidature - " + currentOffre.getTitre_offre();
            String emailBody = "Bonjour " + selectedUser.getName() + ",\n\n" +
                    "Nous vous remercions d'avoir postulé pour le poste: " + currentOffre.getTitre_offre() + ".\n\n" +
                    "Après une étude approfondie de votre candidature, nous avons le regret de vous informer que vous n'avez pas été sélectionné pour un entretien à cette occasion.\n\n" +
                    "Nous apprécions votre intérêt et votre engagement, et nous vous encourageons à postuler pour d'autres opportunités futures sur notre plateforme WorkAway.\n\n" +
                    "Nous vous souhaitons plein succès dans vos projets professionnels.\n\n" +
                    "Cordialement,\n" +
                    "L'équipe WorkAway";

            emailService.sendEmail(selectedUser.getEmail(), subject, emailBody);

            // ✅ Refresh UI after status update
            refreshUserList();
            System.out.println("📧 Rejection email sent successfully to: " + selectedUser.getEmail());

        } catch (SQLException e) {
            System.out.println("❌ Error updating status: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ✅ Rafraîchir `userListView` après modification du statut
    private void refreshUserList() {
        try {
            appliedUsers = userService.getUsersByOffer(currentOffre.getId_offre());
            applyFilters();
        } catch (SQLException e) {
            System.out.println("❌ Error refreshing user list: " + e.getMessage());
        }
    }

    private void setupFilters() {
        sortBox.getItems().addAll(
                "Statut (En attente d'affectation)",
                "Statut (Passer au Entretien)",
                "Statut (Refusé)"
        );

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        sortBox.setOnAction(e -> applyFilters());
    }

    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase();
        String selectedSort = sortBox.getValue();

        List<User> filteredUsers = appliedUsers.stream()
                .filter(user -> user.getName().toLowerCase().contains(searchText))
                .collect(Collectors.toList());

        applySorting(filteredUsers, selectedSort);
    }

    private void applySorting(List<User> users, String sortOption) {
        if (sortOption != null) {
            switch (sortOption) {
                case "Statut (En attente d'affectation)":
                    users = users.stream()
                            .filter(user -> user.getStatus().equals("En attente d'affectation"))
                            .collect(Collectors.toList());
                    break;
                case "Statut (Passer au Entretien)":
                    users = users.stream()
                            .filter(user -> user.getStatus().equals("Passer au Entretien"))
                            .collect(Collectors.toList());
                    break;
                case "Statut (Refusé)":
                    users = users.stream()
                            .filter(user -> user.getStatus().equals("Refusé"))
                            .collect(Collectors.toList());
                    break;
            }
        }

        userListView.getItems().clear();
        for (User user : users) {
            userListView.getItems().add(user.getName() + " - " + user.getStatus()); // ✅ Supprime l'affichage de l'ID
        }

        // ✅ Mise à jour de la sélection sans afficher l'ID
        userListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                String selectedUserName = newValue.split(" - ")[0]; // Récupère uniquement le nom
                selectedUserId = appliedUsers.stream()
                        .filter(user -> user.getName().equals(selectedUserName))
                        .map(User::getId)
                        .findFirst()
                        .orElse(null);
            } else {
                selectedUserId = null;
            }
            updateButtons();
        });
    }


}
