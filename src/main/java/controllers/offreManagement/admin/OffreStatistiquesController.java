package controllers.offreManagement.admin;

import entities.Offre;
import enums.Type_contrat;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import service.OfferService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class OffreStatistiquesController {

    @FXML
    private AnchorPane statsPage;
    @FXML
    private Label totalOffresLabel;
    @FXML
    private PieChart offresByContractChart;
    @FXML
    private PieChart offresByStatusChart;
    @FXML
    private BarChart<String, Number> salaryByContractChart;

    private final OfferService offerService = new OfferService();
    @FXML
    private CategoryAxis categoryAxis;
    @FXML
    private Button btnRetour;
    @FXML
    private NumberAxis numberAxis;

    @FXML
    public void initialize() {
        loadOffreStats();
    }

    private void loadOffreStats() {
        List<Offre> offres = offerService.getAll();

        if (offres.isEmpty()) {
            System.out.println("⚠ Aucune offre trouvée !");
            return;
        }

        totalOffresLabel.setText("Total Offres: " + offres.size());

        Map<Type_contrat, Long> contractDistribution = offres.stream()
                .collect(Collectors.groupingBy(Offre::getType_contrat, Collectors.counting()));

        offresByContractChart.getData().clear();
        contractDistribution.forEach((type, count) ->
                offresByContractChart.getData().add(new PieChart.Data(type.name(), count)));

        long activeCount = offres.stream().filter(o -> o.getDate_exp() != null && o.getDate_exp().isAfter(java.time.LocalDateTime.now())).count();
        long expiredCount = offres.stream().filter(o -> o.getDate_exp() != null && o.getDate_exp().isBefore(java.time.LocalDateTime.now())).count();

        offresByStatusChart.getData().clear();
        offresByStatusChart.getData().add(new PieChart.Data("Actives ✅", activeCount));
        offresByStatusChart.getData().add(new PieChart.Data("Expirées ❌", expiredCount));

        Map<Type_contrat, Double> avgSalaryByContract = offres.stream()
                .filter(o -> o.getSalaire() > 0)
                .collect(Collectors.groupingBy(Offre::getType_contrat, Collectors.averagingDouble(Offre::getSalaire)));

        salaryByContractChart.getData().clear();
        avgSalaryByContract.forEach((type, avgSalary) -> {
            BarChart.Series<String, Number> series = new BarChart.Series<>();
            series.getData().add(new BarChart.Data<>(type.name(), avgSalary));
            salaryByContractChart.getData().add(series);
        });
    }



    @FXML
    private void handleRetour() {
        try {
            SceneSwitch.switchScene(statsPage, "/interfaces/entrepriseManagement/B_A_AdminPage.fxml");
        } catch (IOException e) {
            System.out.println("❌ Erreur lors du retour à la page précédente !");
            e.printStackTrace();
        }
    }
}
