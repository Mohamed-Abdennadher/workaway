package controllers.entrepriseManagement.representative;

import entities.Entreprise;
import entities.Offre;
import entities.User;
import entities.UserSession;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import service.EntrepriseService;
import service.OfferService;
import service.UserService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RepresentantStatistiquesController {

    @FXML
    private AnchorPane statsPage;
    @FXML
    private Label totalOffresLabel;
    @FXML
    private PieChart applicationsByStatusChart;
    @FXML
    private BarChart<String, Number> offersApplicationsChart;
    @FXML
    private Button btnRetour;

    private final OfferService offerService = new OfferService();
    private final UserService userService = new UserService();
    private final EntrepriseService entrepriseService = new EntrepriseService();
    private Entreprise entreprise;
    private String previousPage = null;

    private static boolean fromStatisticsButton = false;

    @FXML
    public void initialize() {
        User loggedInUser = UserSession.getInstance().getUser();
        entreprise = entrepriseService.getByUserId(loggedInUser.getId());

        if (entreprise != null) {
            System.out.println("✅ Found entreprise: " + entreprise.getNom_entreprise());
            loadRepresentativeStats();
        } else {
            System.out.println("❌ No entreprise found for this representative.");
        }

        // ✅ Only show return button if user came from "Statistiques"
        btnRetour.setVisible(fromStatisticsButton);
    }

    private void loadRepresentativeStats() {
        // 🟢 Get Total Offers Created by This Representative's Entreprise
        int totalOffers = offerService.getTotalOffersByEntreprise(entreprise.getId_entreprise());
        totalOffresLabel.setText("Total Offers: " + totalOffers);

        // 🟢 Get Applications per Status
        try {
            Map<String, Long> statusCounts = userService.getApplicationStatusCounts2(entreprise.getId_entreprise());

            // 🟢 Update Pie Chart (Applications by Status)
            applicationsByStatusChart.getData().clear();
            statusCounts.forEach((status, count) ->
                    applicationsByStatusChart.getData().add(new PieChart.Data(status, count))
            );

        } catch (SQLException e) {
            System.out.println("❌ Error loading application statistics: " + e.getMessage());
        }

        // 🟢 Get Users Count per Offer
        List<Offre> offres = offerService.getByEntrepriseId(entreprise.getId_entreprise());

        offersApplicationsChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Applications per Offer");

        for (Offre offre : offres) {
            int applicationCount = userService.getApplicationCountByOffer(offre.getId_offre());
            series.getData().add(new XYChart.Data<>(offre.getTitre_offre(), applicationCount));
        }

        offersApplicationsChart.getData().add(series);
    }

    @FXML
    private void handleRetour() {
        try {
            System.out.println("🔄 Reloading previous page...");

            // ✅ Reset the flag so button is hidden when clicking Home
            fromStatisticsButton = false;

            RepresentantPageController controller = SceneSwitch.switchScene(
                    statsPage, "/interfaces/entrepriseManagement/F_A_RepresentantPage.fxml"
            );

            if (controller != null && entreprise != null) {
                controller.setEntrepriseDetails(entreprise); // ✅ Ensure data refresh
            }

        } catch (IOException e) {
            System.out.println("❌ Error returning to previous page!");
            e.printStackTrace();
        }
    }

    public void setPreviousPage(String page) {
        this.previousPage = page;
    }


    private void updateReturnButtonVisibility() {
        if ("Base".equals(previousPage)) {
            btnRetour.setVisible(false); // Hide button if coming from BaseWindow
        } else {
            btnRetour.setVisible(true);  // Show button if coming from RepresentantPage
        }
    }
    public static void setFromStatisticsButton(boolean value) {
        fromStatisticsButton = value;
    }
}
