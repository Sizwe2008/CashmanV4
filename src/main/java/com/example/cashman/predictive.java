package com.example.cashman;

//import javafx.application.Platform;
//import javafx.scene.control.*;
//import javafx.scene.layout.*;
//import javafx.scene.web.WebView;
//import javafx.scene.control.ProgressIndicator;
//import javafx.scene.control.Label;
//import javafx.geometry.Insets;
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Map;
//import java.util.HashMap;
//import java.util.concurrent.ExecutionException;
//
//// EfficiencyAnalysisPane.java
//public class EfficiencyAnalysisPane extends VBox {
//    private final DataService dataService = new DataService();
//    private final Map<String, PredictiveModel> models = new HashMap<>();
//
//    private ComboBox<String> modelSelector;
//    private DatePicker forecastDatePicker;
//    private Button runAnalysisButton;
//    private WebView resultsView;
//    private ProgressIndicator progressIndicator;
//    private Label statusLabel;
//
//    public EfficiencyAnalysisPane() {
//        initializeModels();
//        setupUI();
//        setupEventHandlers();
//    }
//
//    private void initializeModels() {
//        models.put("ARIMA", new TimeSeriesModel());
//        models.put("Linear Regression", new RegressionModel());
//        models.put("Random Forest", new RandomForestModel());
//
//        // Load and train models in background
//        new Thread(() -> {
//            List<FinancialRecords> trainingData = null;
//            try {
//                trainingData = dataService.loadHistoricalData(
//                        LocalDate.now().minusYears(2), LocalDate.now());
//            } catch (ExecutionException e) {
//                throw new RuntimeException(e);
//            } catch (InterruptedException e) {
//                throw new RuntimeException(e);
//            }
//
//            List<FinancialRecords> finalTrainingData = trainingData;
//            models.values().forEach(model -> model.train(finalTrainingData));
//        }).start();
//    }
//
//    private void setupUI() {
//        setSpacing(10);
//        setPadding(new Insets(15));
//
//        modelSelector = new ComboBox<>();
//        modelSelector.getItems().addAll(models.keySet());
//        modelSelector.getSelectionModel().selectFirst();
//
//        forecastDatePicker = new DatePicker(LocalDate.now().plusDays(1));
//        forecastDatePicker.setDayCellFactory(picker -> new DateCell() {
//            @Override
//            public void updateItem(LocalDate date, boolean empty) {
//                super.updateItem(date, empty);
//                setDisable(date.isBefore(LocalDate.now().plusDays(1)));
//            }
//        });
//
//        runAnalysisButton = new Button("Run Analysis");
//        resultsView = new WebView();
//        progressIndicator = new ProgressIndicator();
//        progressIndicator.setVisible(false);
//        statusLabel = new Label();
//
//        GridPane controlPanel = new GridPane();
//        controlPanel.setHgap(10);
//        controlPanel.setVgap(10);
//        controlPanel.addRow(0, new Label("Model:"), modelSelector);
//        controlPanel.addRow(1, new Label("Forecast Date:"), forecastDatePicker);
//        controlPanel.addRow(2, runAnalysisButton, progressIndicator, statusLabel);
//
//        getChildren().addAll(controlPanel, resultsView);
//    }
//
//    private void setupEventHandlers() {
//        runAnalysisButton.setOnAction(e -> {
//            String selectedModel = modelSelector.getValue();
//            LocalDate forecastDate = forecastDatePicker.getValue();
//
//            if (forecastDate == null) {
//                statusLabel.setText("Please select a forecast date");
//                return;
//            }
//
//            progressIndicator.setVisible(true);
//            statusLabel.setText("Loading data from Firestore...");
//
//            new Thread(() -> {
//                try {
//                    // Load data from Firestore
//                    List<FinancialRecords> trainingData = dataService.loadHistoricalData(
//                        LocalDate.now().minusYears(2), LocalDate.now());
//
//                    Platform.runLater(() -> statusLabel.setText("Training model..."));
//
//                    // Train and predict
//                    PredictionResult result = models.get(selectedModel).predict(forecastDate);
//
//                    Platform.runLater(() -> statusLabel.setText("Saving to Firestore..."));
//
//                    // Save to Firestore
//                    dataService.saveForecast(result);
//
//                    Platform.runLater(() -> {
//                        displayResults(result);
//                        statusLabel.setText("Analysis completed and saved to Firestore");
//                    });
//                } catch (ExecutionException | InterruptedException ex) {
//                    Platform.runLater(() ->
//                        statusLabel.setText("Firestore error: " + ex.getMessage()));
//                } catch (Exception ex) {
//                    Platform.runLater(() ->
//                        statusLabel.setText("Error: " + ex.getMessage()));
//                } finally {
//                    Platform.runLater(() -> progressIndicator.setVisible(false));
//                }
//            }).start();
//        });
//    }
//
//    private void displayResults(PredictionResult result) {
//        String html = generateHTMLReport(result);
//        resultsView.getEngine().loadContent(html);
//    }
//
//    private String generateHTMLReport(PredictionResult result) {
//        return """
//            <html>
//                <head>
//                    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
//                    <style>
//                        body { font-family: Arial, sans-serif; margin: 20px; }
//                        .card { border: 1px solid #ddd; border-radius: 5px; padding: 15px; margin-bottom: 15px; }
//                        .chart-container { width: 100%; height: 300px; margin-top: 20px; }
//                    </style>
//                </head>
//                <body>
//                    <h2>Operational Efficiency Forecast</h2>
//                    <div class="card">
//                        <h3>Summary for\s""" + result.getDate().toString() + """</h3>
//                        <p><strong>Predicted Cash Flow:</strong> $""" + String.format("%,.2f", result.getPredictedCashFlow()) + """</p>
//                        <p><strong>Predicted Expenses:</strong> $""" + String.format("%,.2f", result.getPredictedExpenses()) + """</p>
//                        <p><strong>Predicted Revenue:</strong> $""" + String.format("%,.2f", result.getPredictedRevenue()) + """</p>
//                    </div>
//
//                    <div class="chart-container">
//                        <canvas id="forecastChart"></canvas>
//                    </div>
//
//                    <script>
//                        const ctx = document.getElementById('forecastChart').getContext('2d');
//                        new Chart(ctx, {
//                            type: 'bar',
//                            data: {
//                                labels: ['Cash Flow', 'Expenses', 'Revenue'],
//                                datasets: [{
//                                    label: 'Predicted Values',
//                                    data: [""" + result.getPredictedCashFlow() + ", " +
//                result.getPredictedExpenses() + ", " +
//                result.getPredictedRevenue() + """],
//                                    backgroundColor: [
//                                        'rgba(54, 162, 235, 0.5)',
//                                        'rgba(255, 99, 132, 0.5)',
//                                        'rgba(75, 192, 192, 0.5)'
//                                    ],
//                                    borderColor: [
//                                        'rgba(54, 162, 235, 1)',
//                                        'rgba(255, 99, 132, 1)',
//                                        'rgba(75, 192, 192, 1)'
//                                    ],
//                                    borderWidth: 1
//                                }]
//                            },
//                            options: {
//                                responsive: true,
//                                scales: {
//                                    y: {
//                                        beginAtZero: false
//                                    }
//                                }
//                            }
//                        });
//                    </script>
//                </body>
//            </html>
//            """;
//    }
//}
//
