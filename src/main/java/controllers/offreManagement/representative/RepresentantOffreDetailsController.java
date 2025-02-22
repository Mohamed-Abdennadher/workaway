package controllers.offreManagement.representative;

import entities.Offre;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import service.OfferService;
import entities.Entreprise;
import service.EntrepriseService;
import utils.UI.SceneSwitch;
import java.io.IOException;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class RepresentantOffreDetailsController {

    @FXML
    private Label labelTitre, labelDescription, labelSalaire, labelTypeContrat, labelLocalisation,
            labelDatePub, labelDateExp, labelNbrEmployes; // ✅ Added label for "Nbr Employés"

    @FXML
    private Button goBackButton;
    private Offre currentOffre;
    private OfferService offerService = new OfferService();

    @FXML
    private Button modifierButton, supprimerButton;
    @FXML
    private AnchorPane rootPane;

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
            labelNbrEmployes.setText("Nombre d'employés requis: " + offre.getNbr_employes_requis()); // ✅ Added display
        }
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
}
