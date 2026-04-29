package com.example.cashman;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.awt.Button;
import java.time.LocalDate;
import java.util.Map;

public class PredictionController {
    @FXML private ComboBox<String> entityComboBox;
    @FXML private Spinner<Integer> monthsSpinner;
    @FXML private Button predictButton;
    @FXML private LineChart<Number, Number> predictionChart;
    @FXML private TableView<Map.Entry<LocalDate, Double>> predictionTable;
    @FXML private TableColumn<Map.Entry<LocalDate, Double>, String> dateColumn;
    @FXML private TableColumn<Map.Entry<LocalDate, Double>, Number> amountColumn;

    private final PredictiveEngine predictiveEngine;

    public PredictionController() {
        this.predictiveEngine = new PredictiveEngine(new FirestoreDataService());
    }


    @FXML
    public void initialize() {
        // Setup UI components
        monthsSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 3)
        );

        // Initialize chart
        NumberAxis xAxis = (NumberAxis) predictionChart.getXAxis();
        xAxis.setLabel("Months");
        NumberAxis yAxis = (NumberAxis) predictionChart.getYAxis();
        yAxis.setLabel("Amount (ZAR)");

        // Setup table columns
        dateColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getKey().toString()));
        amountColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getValue()));

        // Load entities (replace with your actual entities)
        entityComboBox.getItems().addAll(
                "coj-entity-1",
                "coj-entity-2",
                "coj-entity-3"
        );
        entityComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void handlePredict() {
        try {
            String entityId = entityComboBox.getValue();
            int months = monthsSpinner.getValue();

            // Get predictions
            Map<LocalDate, Double> predictions =
                    predictiveEngine.generatePredictions(entityId, months);

            // Update chart
            updateChart(predictions);

            // Update table
            predictionTable.getItems().clear();
            predictionTable.getItems().addAll(predictions.entrySet());

        } catch (Exception e) {
            showAlert("Prediction Error", e.getMessage());
        }
    }

    private void updateChart(Map<LocalDate, Double> predictions) {
        predictionChart.getData().clear();
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Cash Flow Forecast");

        int monthCount = 1;
        for (Map.Entry<LocalDate, Double> entry : predictions.entrySet()) {
            series.getData().add(new XYChart.Data<>(
                    monthCount++,
                    entry.getValue()
            ));
        }

        predictionChart.getData().add(series);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    // Window management
    public static void showPredictionWindow() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                PredictionController.class.getResource("/com/example/cashman/prediction.fxml")
        );
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle("Cash Flow Predictions");
        stage.setScene(new Scene(root, 900, 700));
        stage.show();
    }

}