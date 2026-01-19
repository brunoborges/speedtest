package com.speedtest.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.DoubleSummaryStatistics;
import java.util.List;

public class ComparisonDialog extends Stage {
    
    public ComparisonDialog(Stage owner, List<SpeedTestScenario> scenarios) {
        initModality(Modality.WINDOW_MODAL);
        initOwner(owner);
        setTitle("Scenario Comparison");
        
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // Summary statistics tab (first, most important)
        Tab summaryTab = new Tab("Statistics", createStatisticsTable(scenarios));
        tabPane.getTabs().add(summaryTab);
        
        // Download comparison tab
        Tab downloadTab = new Tab("Download Speed", createComparisonChart(scenarios, "Download", true));
        tabPane.getTabs().add(downloadTab);
        
        // Upload comparison tab
        Tab uploadTab = new Tab("Upload Speed", createComparisonChart(scenarios, "Upload", false));
        tabPane.getTabs().add(uploadTab);
        
        // Ping comparison tab
        Tab pingTab = new Tab("Ping/Latency", createPingChart(scenarios));
        tabPane.getTabs().add(pingTab);
        
        // Jitter comparison tab
        Tab jitterTab = new Tab("Jitter", createJitterChart(scenarios));
        tabPane.getTabs().add(jitterTab);
        
        // Detailed results tab
        Tab detailsTab = new Tab("All Results", createDetailedTable(scenarios));
        tabPane.getTabs().add(detailsTab);
        
        Scene scene = new Scene(tabPane, 1100, 700);
        setScene(scene);
    }
    
    private double calculateStdDev(List<Double> values, double mean) {
        if (values.size() < 2) return 0;
        double sumSquaredDiff = 0;
        for (double value : values) {
            sumSquaredDiff += Math.pow(value - mean, 2);
        }
        return Math.sqrt(sumSquaredDiff / (values.size() - 1));
    }
    
    private ScrollPane createStatisticsTable(List<SpeedTestScenario> scenarios) {
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));
        
        Label title = new Label("Comprehensive Statistics Comparison");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(8);
        grid.setAlignment(Pos.TOP_CENTER);
        
        // Build dynamic headers based on scenarios
        int col = 0;
        Label metricHeader = new Label("Metric");
        metricHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-min-width: 150;");
        grid.add(metricHeader, col++, 0);
        
        for (SpeedTestScenario scenario : scenarios) {
            Label header = new Label(scenario.getName());
            header.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-min-width: 120;");
            grid.add(header, col++, 0);
        }
        
        // Add comparison column if 2+ scenarios
        if (scenarios.size() >= 2) {
            Label diffHeader = new Label("Difference");
            diffHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-min-width: 100;");
            grid.add(diffHeader, col, 0);
        }
        
        int row = 1;
        
        // Separator
        row = addSeparatorRow(grid, "── DOWNLOAD ──", row, scenarios.size() + 2);
        
        // Download metrics
        row = addMetricRow(grid, "Average (Mbps)", scenarios, row, 
            s -> s.getAverageDownload(), true);
        row = addMetricRow(grid, "Std Deviation", scenarios, row, 
            s -> calculateDownloadStdDev(s), false);
        row = addMetricRow(grid, "Min (Mbps)", scenarios, row, 
            s -> s.getDownloadStats().getMin(), false);
        row = addMetricRow(grid, "Max (Mbps)", scenarios, row, 
            s -> s.getDownloadStats().getMax(), true);
        
        // Separator
        row = addSeparatorRow(grid, "── UPLOAD ──", row, scenarios.size() + 2);
        
        // Upload metrics
        row = addMetricRow(grid, "Average (Mbps)", scenarios, row, 
            s -> s.getAverageUpload(), true);
        row = addMetricRow(grid, "Std Deviation", scenarios, row, 
            s -> calculateUploadStdDev(s), false);
        row = addMetricRow(grid, "Min (Mbps)", scenarios, row, 
            s -> s.getUploadStats().getMin(), false);
        row = addMetricRow(grid, "Max (Mbps)", scenarios, row, 
            s -> s.getUploadStats().getMax(), true);
        
        // Separator
        row = addSeparatorRow(grid, "── PING ──", row, scenarios.size() + 2);
        
        // Ping metrics
        row = addMetricRow(grid, "Avg Latency (ms)", scenarios, row, 
            s -> s.getAveragePing(), false); // lower is better for ping
        row = addMetricRow(grid, "Std Deviation", scenarios, row, 
            s -> calculatePingStdDev(s), false);
        row = addMetricRow(grid, "Min (ms)", scenarios, row, 
            s -> s.getPingStats().getMin(), false);
        row = addMetricRow(grid, "Max (ms)", scenarios, row, 
            s -> s.getPingStats().getMax(), false);
        
        // Separator
        row = addSeparatorRow(grid, "── JITTER ──", row, scenarios.size() + 2);
        
        // Jitter metrics
        row = addMetricRow(grid, "Avg Jitter (ms)", scenarios, row, 
            s -> s.getAverageJitter(), false);
        row = addMetricRow(grid, "Std Deviation", scenarios, row, 
            s -> calculateJitterStdDev(s), false);
        
        // Separator
        row = addSeparatorRow(grid, "── GENERAL ──", row, scenarios.size() + 2);
        
        // General info
        row = addTextMetricRow(grid, "Test Count", scenarios, row, 
            s -> String.valueOf(s.getResults().size()));
        row = addTextMetricRow(grid, "ISP", scenarios, row, 
            s -> s.getResults().isEmpty() ? "N/A" : s.getResults().get(0).getIsp());
        row = addTextMetricRow(grid, "Server", scenarios, row, 
            s -> {
                if (s.getResults().isEmpty() || s.getResults().get(0).getServer() == null) return "N/A";
                return s.getResults().get(0).getServer().getName();
            });
        
        container.getChildren().addAll(title, grid);
        
        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }
    
    private int addSeparatorRow(GridPane grid, String text, int row, int colSpan) {
        Label sep = new Label(text);
        sep.setStyle("-fx-font-weight: bold; -fx-text-fill: #666; -fx-padding: 10 0 5 0;");
        grid.add(sep, 0, row);
        GridPane.setColumnSpan(sep, colSpan);
        return row + 1;
    }
    
    private int addMetricRow(GridPane grid, String metricName, List<SpeedTestScenario> scenarios, 
                             int row, java.util.function.Function<SpeedTestScenario, Double> valueExtractor,
                             boolean higherIsBetter) {
        Label nameLabel = new Label(metricName);
        nameLabel.setStyle("-fx-min-width: 150;");
        grid.add(nameLabel, 0, row);
        
        double[] values = new double[scenarios.size()];
        int col = 1;
        
        for (int i = 0; i < scenarios.size(); i++) {
            double value = valueExtractor.apply(scenarios.get(i));
            values[i] = value;
            Label valueLabel = new Label(String.format("%.2f", value));
            valueLabel.setStyle("-fx-min-width: 120;");
            grid.add(valueLabel, col++, row);
        }
        
        // Add difference/comparison for 2 scenarios
        if (scenarios.size() == 2) {
            double diff = values[0] - values[1];
            double pctDiff = values[1] != 0 ? (diff / values[1]) * 100 : 0;
            String diffText = String.format("%+.2f (%+.1f%%)", diff, pctDiff);
            Label diffLabel = new Label(diffText);
            
            // Color based on which is better
            boolean firstIsBetter = higherIsBetter ? (diff > 0) : (diff < 0);
            if (Math.abs(diff) > 0.01) {
                diffLabel.setStyle("-fx-min-width: 100; -fx-text-fill: " + 
                    (firstIsBetter ? "green" : "red") + ";");
            } else {
                diffLabel.setStyle("-fx-min-width: 100;");
            }
            grid.add(diffLabel, col, row);
        }
        
        return row + 1;
    }
    
    private int addTextMetricRow(GridPane grid, String metricName, List<SpeedTestScenario> scenarios, 
                                  int row, java.util.function.Function<SpeedTestScenario, String> valueExtractor) {
        Label nameLabel = new Label(metricName);
        nameLabel.setStyle("-fx-min-width: 150;");
        grid.add(nameLabel, 0, row);
        
        int col = 1;
        for (SpeedTestScenario scenario : scenarios) {
            String value = valueExtractor.apply(scenario);
            Label valueLabel = new Label(value);
            valueLabel.setStyle("-fx-min-width: 120;");
            grid.add(valueLabel, col++, row);
        }
        
        return row + 1;
    }
    
    private double calculateDownloadStdDev(SpeedTestScenario scenario) {
        List<Double> values = scenario.getResults().stream()
            .map(r -> r.getDownload().getMbps())
            .toList();
        return calculateStdDev(values, scenario.getAverageDownload());
    }
    
    private double calculateUploadStdDev(SpeedTestScenario scenario) {
        List<Double> values = scenario.getResults().stream()
            .map(r -> r.getUpload().getMbps())
            .toList();
        return calculateStdDev(values, scenario.getAverageUpload());
    }
    
    private double calculatePingStdDev(SpeedTestScenario scenario) {
        List<Double> values = scenario.getResults().stream()
            .map(r -> r.getPing().getLatency())
            .toList();
        return calculateStdDev(values, scenario.getAveragePing());
    }
    
    private double calculateJitterStdDev(SpeedTestScenario scenario) {
        List<Double> values = scenario.getResults().stream()
            .map(r -> r.getPing().getJitter())
            .toList();
        return calculateStdDev(values, scenario.getAverageJitter());
    }
    
    private VBox createComparisonChart(List<SpeedTestScenario> scenarios, String type, boolean isDownload) {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));
        
        // Bar chart for averages with error bars info
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Scenario");
        yAxis.setLabel("Speed (Mbps)");
        
        BarChart<String, Number> avgChart = new BarChart<>(xAxis, yAxis);
        avgChart.setTitle("Average " + type + " Speed by Scenario (with Min/Max range)");
        avgChart.setLegendVisible(true);
        
        XYChart.Series<String, Number> avgSeries = new XYChart.Series<>();
        avgSeries.setName("Average");
        XYChart.Series<String, Number> minSeries = new XYChart.Series<>();
        minSeries.setName("Min");
        XYChart.Series<String, Number> maxSeries = new XYChart.Series<>();
        maxSeries.setName("Max");
        
        for (SpeedTestScenario scenario : scenarios) {
            DoubleSummaryStatistics stats = isDownload ? 
                scenario.getDownloadStats() : scenario.getUploadStats();
            double avg = isDownload ? scenario.getAverageDownload() : scenario.getAverageUpload();
            
            avgSeries.getData().add(new XYChart.Data<>(scenario.getName(), avg));
            minSeries.getData().add(new XYChart.Data<>(scenario.getName(), stats.getMin()));
            maxSeries.getData().add(new XYChart.Data<>(scenario.getName(), stats.getMax()));
        }
        avgChart.getData().addAll(minSeries, avgSeries, maxSeries);
        
        // Line chart for individual runs
        CategoryAxis xAxis2 = new CategoryAxis();
        NumberAxis yAxis2 = new NumberAxis();
        xAxis2.setLabel("Test Run");
        yAxis2.setLabel("Speed (Mbps)");
        
        LineChart<String, Number> lineChart = new LineChart<>(xAxis2, yAxis2);
        lineChart.setTitle(type + " Speed Across All Runs");
        
        for (SpeedTestScenario scenario : scenarios) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(scenario.getName());
            int i = 1;
            for (SpeedTestResult result : scenario.getResults()) {
                double speed = isDownload ? result.getDownload().getMbps() : result.getUpload().getMbps();
                series.getData().add(new XYChart.Data<>("Run " + i++, speed));
            }
            lineChart.getData().add(series);
        }
        
        container.getChildren().addAll(avgChart, lineChart);
        VBox.setVgrow(avgChart, Priority.ALWAYS);
        VBox.setVgrow(lineChart, Priority.ALWAYS);
        
        return container;
    }
    
    private VBox createPingChart(List<SpeedTestScenario> scenarios) {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));
        
        // Bar chart for averages
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Scenario");
        yAxis.setLabel("Latency (ms)");
        
        BarChart<String, Number> avgChart = new BarChart<>(xAxis, yAxis);
        avgChart.setTitle("Ping Latency by Scenario (Avg/Min/Max)");
        avgChart.setLegendVisible(true);
        
        XYChart.Series<String, Number> avgSeries = new XYChart.Series<>();
        avgSeries.setName("Average");
        XYChart.Series<String, Number> minSeries = new XYChart.Series<>();
        minSeries.setName("Min");
        XYChart.Series<String, Number> maxSeries = new XYChart.Series<>();
        maxSeries.setName("Max");
        
        for (SpeedTestScenario scenario : scenarios) {
            DoubleSummaryStatistics stats = scenario.getPingStats();
            avgSeries.getData().add(new XYChart.Data<>(scenario.getName(), scenario.getAveragePing()));
            minSeries.getData().add(new XYChart.Data<>(scenario.getName(), stats.getMin()));
            maxSeries.getData().add(new XYChart.Data<>(scenario.getName(), stats.getMax()));
        }
        avgChart.getData().addAll(minSeries, avgSeries, maxSeries);
        
        // Line chart for individual runs
        CategoryAxis xAxis2 = new CategoryAxis();
        NumberAxis yAxis2 = new NumberAxis();
        xAxis2.setLabel("Test Run");
        yAxis2.setLabel("Latency (ms)");
        
        LineChart<String, Number> lineChart = new LineChart<>(xAxis2, yAxis2);
        lineChart.setTitle("Ping Latency Across All Runs");
        
        for (SpeedTestScenario scenario : scenarios) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(scenario.getName());
            int i = 1;
            for (SpeedTestResult result : scenario.getResults()) {
                series.getData().add(new XYChart.Data<>("Run " + i++, result.getPing().getLatency()));
            }
            lineChart.getData().add(series);
        }
        
        container.getChildren().addAll(avgChart, lineChart);
        VBox.setVgrow(avgChart, Priority.ALWAYS);
        VBox.setVgrow(lineChart, Priority.ALWAYS);
        
        return container;
    }
    
    private VBox createJitterChart(List<SpeedTestScenario> scenarios) {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));
        
        // Bar chart for averages
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Scenario");
        yAxis.setLabel("Jitter (ms)");
        
        BarChart<String, Number> avgChart = new BarChart<>(xAxis, yAxis);
        avgChart.setTitle("Average Jitter by Scenario");
        avgChart.setLegendVisible(false);
        
        XYChart.Series<String, Number> avgSeries = new XYChart.Series<>();
        for (SpeedTestScenario scenario : scenarios) {
            avgSeries.getData().add(new XYChart.Data<>(scenario.getName(), scenario.getAverageJitter()));
        }
        avgChart.getData().add(avgSeries);
        
        // Line chart for individual runs
        CategoryAxis xAxis2 = new CategoryAxis();
        NumberAxis yAxis2 = new NumberAxis();
        xAxis2.setLabel("Test Run");
        yAxis2.setLabel("Jitter (ms)");
        
        LineChart<String, Number> lineChart = new LineChart<>(xAxis2, yAxis2);
        lineChart.setTitle("Jitter Across All Runs");
        
        for (SpeedTestScenario scenario : scenarios) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(scenario.getName());
            int i = 1;
            for (SpeedTestResult result : scenario.getResults()) {
                series.getData().add(new XYChart.Data<>("Run " + i++, result.getPing().getJitter()));
            }
            lineChart.getData().add(series);
        }
        
        container.getChildren().addAll(avgChart, lineChart);
        VBox.setVgrow(avgChart, Priority.ALWAYS);
        VBox.setVgrow(lineChart, Priority.ALWAYS);
        
        return container;
    }
    
    private ScrollPane createDetailedTable(List<SpeedTestScenario> scenarios) {
        TableView<ResultRow> table = new TableView<>();
        
        TableColumn<ResultRow, String> scenarioCol = new TableColumn<>("Scenario");
        scenarioCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().scenario));
        scenarioCol.setPrefWidth(120);
        
        TableColumn<ResultRow, String> runCol = new TableColumn<>("Run #");
        runCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().runNumber)));
        runCol.setPrefWidth(50);
        
        TableColumn<ResultRow, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().time));
        timeCol.setPrefWidth(70);
        
        TableColumn<ResultRow, String> downloadCol = new TableColumn<>("Download");
        downloadCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(String.format("%.2f Mbps", data.getValue().download)));
        downloadCol.setPrefWidth(100);
        
        TableColumn<ResultRow, String> uploadCol = new TableColumn<>("Upload");
        uploadCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(String.format("%.2f Mbps", data.getValue().upload)));
        uploadCol.setPrefWidth(100);
        
        TableColumn<ResultRow, String> pingCol = new TableColumn<>("Ping");
        pingCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(String.format("%.2f ms", data.getValue().ping)));
        pingCol.setPrefWidth(70);
        
        TableColumn<ResultRow, String> jitterCol = new TableColumn<>("Jitter");
        jitterCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(String.format("%.2f ms", data.getValue().jitter)));
        jitterCol.setPrefWidth(70);
        
        TableColumn<ResultRow, String> serverCol = new TableColumn<>("Server");
        serverCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().server));
        serverCol.setPrefWidth(180);
        
        TableColumn<ResultRow, String> ispCol = new TableColumn<>("ISP");
        ispCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().isp));
        ispCol.setPrefWidth(120);
        
        table.getColumns().addAll(scenarioCol, runCol, timeCol, downloadCol, uploadCol, 
                                   pingCol, jitterCol, serverCol, ispCol);
        
        for (SpeedTestScenario scenario : scenarios) {
            int run = 1;
            for (SpeedTestResult result : scenario.getResults()) {
                ResultRow row = new ResultRow();
                row.scenario = scenario.getName();
                row.runNumber = run++;
                row.time = result.getFormattedTime();
                row.download = result.getDownload().getMbps();
                row.upload = result.getUpload().getMbps();
                row.ping = result.getPing().getLatency();
                row.jitter = result.getPing().getJitter();
                row.server = result.getServer() != null ? 
                    result.getServer().getName() + ", " + result.getServer().getLocation() : "N/A";
                row.isp = result.getIsp() != null ? result.getIsp() : "N/A";
                table.getItems().add(row);
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(table);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        return scrollPane;
    }
    
    private static class ResultRow {
        String scenario;
        int runNumber;
        String time;
        double download;
        double upload;
        double ping;
        double jitter;
        String server;
        String isp;
    }
}
