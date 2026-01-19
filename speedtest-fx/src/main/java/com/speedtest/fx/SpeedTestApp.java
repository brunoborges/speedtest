package com.speedtest.fx;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SpeedTestApp extends Application {
    
    private ObservableList<SpeedTestScenario> scenarios = FXCollections.observableArrayList();
    private ListView<SpeedTestScenario> scenarioListView;
    private TextArea logArea;
    private ProgressBar progressBar;
    private Label statusLabel;
    private Button runButton;
    private Button compareButton;
    private LineChart<String, Number> downloadChart;
    private LineChart<String, Number> uploadChart;
    
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private SpeedTestRunner runner = new SpeedTestRunner();
    private Task<?> currentTask;
    
    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("SpeedTest FX - Network Speed Testing Tool");
        
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        
        // Left panel - Scenario configuration
        VBox leftPanel = createLeftPanel();
        root.setLeft(leftPanel);
        
        // Center panel - Charts and results
        VBox centerPanel = createCenterPanel();
        root.setCenter(centerPanel);
        
        // Bottom panel - Status and logs
        VBox bottomPanel = createBottomPanel();
        root.setBottom(bottomPanel);
        
        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        primaryStage.setOnCloseRequest(e -> {
            runner.cancel();
            executor.shutdownNow();
        });
    }
    
    private VBox createLeftPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");
        
        Label title = new Label("Scenarios");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Scenario input form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        
        TextField nameField = new TextField();
        nameField.setPromptText("e.g., WiFi 5GHz, Ethernet");
        
        TextField serverIdField = new TextField();
        serverIdField.setPromptText("Optional server ID");
        
        TextField interfaceField = new TextField();
        interfaceField.setPromptText("e.g., en0, eth0");
        
        Spinner<Integer> countSpinner = new Spinner<>(1, 20, 5);
        countSpinner.setEditable(true);
        countSpinner.setPrefWidth(80);
        
        form.add(new Label("Scenario Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Server ID:"), 0, 1);
        form.add(serverIdField, 1, 1);
        form.add(new Label("Interface:"), 0, 2);
        form.add(interfaceField, 1, 2);
        form.add(new Label("Test Count:"), 0, 3);
        form.add(countSpinner, 1, 3);
        
        Button addButton = new Button("Add Scenario");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showAlert("Please enter a scenario name.");
                return;
            }
            
            SpeedTestScenario scenario = new SpeedTestScenario(
                name,
                serverIdField.getText().trim(),
                interfaceField.getText().trim(),
                countSpinner.getValue()
            );
            scenarios.add(scenario);
            
            // Clear form
            nameField.clear();
            serverIdField.clear();
            interfaceField.clear();
            countSpinner.getValueFactory().setValue(5);
        });
        
        // Scenario list
        scenarioListView = new ListView<>(scenarios);
        scenarioListView.setPrefHeight(200);
        scenarioListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(SpeedTestScenario item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    if (item.isCompleted()) {
                        setStyle("-fx-text-fill: green;");
                    } else if (!item.getResults().isEmpty()) {
                        setStyle("-fx-text-fill: orange;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
        
        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(e -> {
            SpeedTestScenario selected = scenarioListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                scenarios.remove(selected);
            }
        });
        
        Button clearButton = new Button("Clear All");
        clearButton.setOnAction(e -> scenarios.clear());
        
        HBox listButtons = new HBox(10, removeButton, clearButton);
        
        // Run controls
        runButton = new Button("▶ Run Selected Scenario");
        runButton.setStyle("-fx-font-size: 14px; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        runButton.setMaxWidth(Double.MAX_VALUE);
        runButton.setOnAction(e -> runSelectedScenario());
        
        Button runAllButton = new Button("▶▶ Run All Scenarios");
        runAllButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        runAllButton.setMaxWidth(Double.MAX_VALUE);
        runAllButton.setOnAction(e -> runAllScenarios());
        
        Button stopButton = new Button("⏹ Stop");
        stopButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        stopButton.setMaxWidth(Double.MAX_VALUE);
        stopButton.setOnAction(e -> {
            if (currentTask != null) {
                currentTask.cancel();
            }
            runner.cancel();
            statusLabel.setText("Stopped");
        });
        
        compareButton = new Button("📊 Compare Scenarios");
        compareButton.setStyle("-fx-font-size: 14px;");
        compareButton.setMaxWidth(Double.MAX_VALUE);
        compareButton.setDisable(true);
        compareButton.setOnAction(e -> showComparison());
        
        Button exportButton = new Button("💾 Export Results");
        exportButton.setMaxWidth(Double.MAX_VALUE);
        exportButton.setOnAction(e -> exportResults());
        
        Separator sep1 = new Separator();
        Separator sep2 = new Separator();
        
        panel.getChildren().addAll(
            title,
            form,
            addButton,
            sep1,
            new Label("Scenario List:"),
            scenarioListView,
            listButtons,
            sep2,
            runButton,
            runAllButton,
            stopButton,
            compareButton,
            exportButton
        );
        
        return panel;
    }
    
    private VBox createCenterPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        
        // Download chart
        CategoryAxis xAxis1 = new CategoryAxis();
        NumberAxis yAxis1 = new NumberAxis();
        xAxis1.setLabel("Test Run");
        yAxis1.setLabel("Download Speed (Mbps)");
        
        downloadChart = new LineChart<>(xAxis1, yAxis1);
        downloadChart.setTitle("Download Speed");
        downloadChart.setCreateSymbols(true);
        downloadChart.setAnimated(false);
        
        // Upload chart
        CategoryAxis xAxis2 = new CategoryAxis();
        NumberAxis yAxis2 = new NumberAxis();
        xAxis2.setLabel("Test Run");
        yAxis2.setLabel("Upload Speed (Mbps)");
        
        uploadChart = new LineChart<>(xAxis2, yAxis2);
        uploadChart.setTitle("Upload Speed");
        uploadChart.setCreateSymbols(true);
        uploadChart.setAnimated(false);
        
        panel.getChildren().addAll(downloadChart, uploadChart);
        VBox.setVgrow(downloadChart, Priority.ALWAYS);
        VBox.setVgrow(uploadChart, Priority.ALWAYS);
        
        return panel;
    }
    
    private VBox createBottomPanel() {
        VBox panel = new VBox(5);
        panel.setPadding(new Insets(10, 0, 0, 0));
        
        HBox statusBox = new HBox(10);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        
        statusLabel = new Label("Ready");
        statusLabel.setMinWidth(350);
        statusLabel.setStyle("-fx-font-size: 13px;");
        
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(300);
        progressBar.setMinHeight(20);
        HBox.setHgrow(progressBar, Priority.ALWAYS);
        
        statusBox.getChildren().addAll(new Label("Status:"), statusLabel, progressBar);
        
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(8);
        logArea.setWrapText(true);
        logArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
        
        TitledPane logPane = new TitledPane("Log Output", logArea);
        logPane.setExpanded(true);
        
        panel.getChildren().addAll(statusBox, logPane);
        
        return panel;
    }
    
    private void runSelectedScenario() {
        SpeedTestScenario selected = scenarioListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a scenario to run.");
            return;
        }
        
        // Reset only the selected scenario
        selected.getResults().clear();
        selected.setCompleted(false);
        
        // Ensure chart series exists for this scenario
        ensureChartSeriesForScenario(selected);
        
        runButton.setDisable(true);
        compareButton.setDisable(true);
        
        runSingleScenario(selected, () -> {
            Platform.runLater(() -> {
                statusLabel.setText("Scenario completed: " + selected.getName());
                progressBar.setProgress(1.0);
                runButton.setDisable(false);
                compareButton.setDisable(false);
                scenarioListView.refresh();
                log("Scenario '" + selected.getName() + "' completed.");
            });
        });
    }
    
    private void runAllScenarios() {
        if (scenarios.isEmpty()) {
            showAlert("Please add at least one scenario first.");
            return;
        }
        
        // Reset all scenarios
        for (SpeedTestScenario scenario : scenarios) {
            scenario.getResults().clear();
            scenario.setCompleted(false);
        }
        
        // Clear charts
        downloadChart.getData().clear();
        uploadChart.getData().clear();
        logArea.clear();
        
        runButton.setDisable(true);
        compareButton.setDisable(true);
        
        // Create series for each scenario
        for (SpeedTestScenario scenario : scenarios) {
            ensureChartSeriesForScenario(scenario);
        }
        
        runNextScenario(0);
    }
    
    private void ensureChartSeriesForScenario(SpeedTestScenario scenario) {
        // Check if series already exists for this scenario
        boolean dlExists = downloadChart.getData().stream()
            .anyMatch(s -> s.getName().equals(scenario.getName()));
        
        if (!dlExists) {
            XYChart.Series<String, Number> dlSeries = new XYChart.Series<>();
            dlSeries.setName(scenario.getName());
            downloadChart.getData().add(dlSeries);
            
            XYChart.Series<String, Number> ulSeries = new XYChart.Series<>();
            ulSeries.setName(scenario.getName());
            uploadChart.getData().add(ulSeries);
        } else {
            // Clear existing data for re-run
            downloadChart.getData().stream()
                .filter(s -> s.getName().equals(scenario.getName()))
                .findFirst()
                .ifPresent(s -> s.getData().clear());
            uploadChart.getData().stream()
                .filter(s -> s.getName().equals(scenario.getName()))
                .findFirst()
                .ifPresent(s -> s.getData().clear());
        }
    }
    
    private int getSeriesIndexForScenario(SpeedTestScenario scenario) {
        for (int i = 0; i < downloadChart.getData().size(); i++) {
            if (downloadChart.getData().get(i).getName().equals(scenario.getName())) {
                return i;
            }
        }
        return -1;
    }
    
    private void runSingleScenario(SpeedTestScenario scenario, Runnable onComplete) {
        int seriesIndex = getSeriesIndexForScenario(scenario);
        
        currentTask = runner.runScenario(
            scenario,
            result -> {
                // Update charts
                XYChart.Series<String, Number> dlSeries = downloadChart.getData().get(seriesIndex);
                dlSeries.getData().add(new XYChart.Data<>(
                    scenario.getName() + " #" + result.getExecutionNumber(),
                    result.getDownload().getMbps()
                ));
                
                XYChart.Series<String, Number> ulSeries = uploadChart.getData().get(seriesIndex);
                ulSeries.getData().add(new XYChart.Data<>(
                    scenario.getName() + " #" + result.getExecutionNumber(),
                    result.getUpload().getMbps()
                ));
                
                scenarioListView.refresh();
                
                log(String.format("[%s] Run %d: Download: %.2f Mbps, Upload: %.2f Mbps, Ping: %.2f ms",
                    scenario.getName(),
                    result.getExecutionNumber(),
                    result.getDownload().getMbps(),
                    result.getUpload().getMbps(),
                    result.getPing().getLatency()
                ));
            },
            progress -> statusLabel.setText(progress),
            error -> log("ERROR: " + error)
        );
        
        currentTask.progressProperty().addListener((obs, oldVal, newVal) -> {
            progressBar.setProgress(newVal.doubleValue());
        });
        
        currentTask.setOnSucceeded(e -> onComplete.run());
        currentTask.setOnCancelled(e -> {
            runButton.setDisable(false);
            compareButton.setDisable(scenarios.stream().anyMatch(s -> !s.getResults().isEmpty()));
            statusLabel.setText("Cancelled");
        });
        currentTask.setOnFailed(e -> {
            log("Task failed: " + currentTask.getException().getMessage());
            onComplete.run();
        });
        
        executor.submit(currentTask);
    }
    
    private void runNextScenario(int index) {
        if (index >= scenarios.size()) {
            Platform.runLater(() -> {
                statusLabel.setText("All tests completed!");
                progressBar.setProgress(1.0);
                runButton.setDisable(false);
                compareButton.setDisable(false);
                scenarioListView.refresh();
                log("All scenarios completed.");
            });
            return;
        }
        
        SpeedTestScenario scenario = scenarios.get(index);
        runSingleScenario(scenario, () -> runNextScenario(index + 1));
    }
    
    private void showComparison() {
        List<SpeedTestScenario> completedScenarios = new ArrayList<>();
        for (SpeedTestScenario s : scenarios) {
            if (!s.getResults().isEmpty()) {
                completedScenarios.add(s);
            }
        }
        
        if (completedScenarios.isEmpty()) {
            showAlert("No completed scenarios to compare.");
            return;
        }
        
        ComparisonDialog dialog = new ComparisonDialog((Stage) runButton.getScene().getWindow(), completedScenarios);
        dialog.showAndWait();
    }
    
    private void exportResults() {
        List<SpeedTestScenario> completedScenarios = new ArrayList<>();
        for (SpeedTestScenario s : scenarios) {
            if (!s.getResults().isEmpty()) {
                completedScenarios.add(s);
            }
        }
        
        if (completedScenarios.isEmpty()) {
            showAlert("No results to export.");
            return;
        }
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Results");
        fileChooser.setInitialFileName(ResultsExporter.generateFileName());
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );
        
        File file = fileChooser.showSaveDialog(runButton.getScene().getWindow());
        if (file != null) {
            try {
                ResultsExporter.exportToJson(completedScenarios, file);
                log("Results exported to: " + file.getAbsolutePath());
            } catch (Exception e) {
                showAlert("Error exporting results: " + e.getMessage());
            }
        }
    }
    
    private void log(String message) {
        Platform.runLater(() -> {
            logArea.appendText(message + "\n");
        });
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @Override
    public void stop() {
        runner.cancel();
        executor.shutdownNow();
    }
}
