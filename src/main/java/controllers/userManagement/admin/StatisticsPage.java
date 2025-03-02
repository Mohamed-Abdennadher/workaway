package controllers.userManagement.admin;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import service.UserService;

import java.util.Map;

public class StatisticsPage {
    @FXML
    private BarChart<String, Number> userStatsChart;
    @FXML
    private PieChart rolePieChart;

    @FXML
    public void initialize() {
        loadUserStatistics();
        loadRoleCountPieChart();
    }

    private void loadUserStatistics() {
        XYChart.Series<String, Number> series = UserService.getInstance().loadUserStatistics();
        userStatsChart.getData().add(series);
    }
    private void loadRoleCountPieChart() {
        Map<String, Integer> roleData = UserService.getInstance().getRoleCounts();
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        for (Map.Entry<String, Integer> entry : roleData.entrySet()) {
            pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
        rolePieChart.setData(pieChartData);
    }
}
