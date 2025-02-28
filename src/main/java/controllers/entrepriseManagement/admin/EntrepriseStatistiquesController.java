package controllers.entrepriseManagement.admin;

import entities.Entreprise;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import service.EntrepriseService;
import service.OfferService;
import utils.UI.SceneSwitch;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EntrepriseStatistiquesController {

    @FXML
    private AnchorPane statsPage;
    @FXML
    private Label totalEntreprisesLabel;
    @FXML
    private PieChart entrepriseBySectorChart;
    @FXML
    private BarChart<String, Number> entrepriseOffersChart;

    private final EntrepriseService entrepriseService = new EntrepriseService();
    @FXML
    private Button btnRetour;

    @FXML
    public void initialize() {
        loadEntrepriseStats();
    }

    private void loadEntrepriseStats() {
        List<Entreprise> entreprises = entrepriseService.getAll();
        OfferService offerService = new OfferService();

        totalEntreprisesLabel.setText("Total Entreprises: " + entreprises.size());

        Map<String, Long> sectorDistribution = entreprises.stream()
                .collect(Collectors.groupingBy(Entreprise::getSecteur_activite, Collectors.counting()));

        entrepriseBySectorChart.getData().clear();
        sectorDistribution.forEach((sector, count) ->
                entrepriseBySectorChart.getData().add(new PieChart.Data(sector, count)));

        Map<String, Long> entreprisesByOffers = new HashMap<>();
        for (Entreprise entreprise : entreprises) {
            long offerCount = offerService.getByEntrepriseId(entreprise.getId_entreprise()).size();
            entreprisesByOffers.put(entreprise.getNom_entreprise(), offerCount);
        }

        entrepriseOffersChart.getData().clear();
        entreprisesByOffers.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> {
                    BarChart.Series<String, Number> series = new BarChart.Series<>();
                    series.setName(entry.getKey());
                    series.getData().add(new BarChart.Data<>(entry.getKey(), entry.getValue()));
                    entrepriseOffersChart.getData().add(series);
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
