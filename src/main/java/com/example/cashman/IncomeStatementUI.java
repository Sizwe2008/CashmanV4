package com.example.cashman;

/*

import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;

public class PredictionJavaUI1 extends VBox {
    private final ComboBox<String> entityComboBox = new ComboBox<>();
    private final Spinner<Integer> monthsSpinner = new Spinner<>(1, 12, 3);
    private LineChart<Number, Number> predictionChart;
    private final TableView<Map.Entry<LocalDate, Double>> predictionTable = new TableView<>();
    private PredictiveEngine predictiveEngine;

    private HostServices hostServices;

    // Option 1: Pass HostServices through constructor (recommended)
    public PredictionJavaUI(HostServices hostServices) {
        this.hostServices = hostServices;
        initializeUI();
    }

    // Option 2: Fallback for existing constructor
    public PredictionJavaUI() {
        initializeUI();
    }

    public void initializeUI() {
        this.predictiveEngine = new PredictiveEngine(new FirestoreDataService());
        this.predictionChart = createChart();
        // Setup the UI
        setupUI();
        initializeData();
    }

    private void setupPowerBIButton() {
        Button powerBIButton = new Button("Open in Power BI");
        powerBIButton.setOnAction(e -> {
            try {
                String entity = entityComboBox.getValue();
                if (entity == null || entity.trim().isEmpty()) {
                    throw new IllegalArgumentException("Please select an entity first");
                }

                String encodedEntity = URLEncoder.encode(entity, StandardCharsets.UTF_8);
                String powerBiUrl = "https://app.powerbi.com/reportEmbed?entityId=" + encodedEntity;

                if (hostServices != null) {
                    hostServices.showDocument(powerBiUrl);
                } else {
                    // Fallback for when HostServices wasn't injected
                    openBrowserFallback(powerBiUrl);
                }
            } catch (Exception ex) {
                Platform.runLater(() ->
                        new Alert(Alert.AlertType.ERROR,
                                "Could not open Power BI: " + ex.getMessage()).show());
            }
        });
        // Add button to your UI layout
    }

    private void openBrowserFallback(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                // Last resort for headless environments
                Runtime.getRuntime().exec(new String[]{
                        "xdg-open", url  // Linux
                        // or "rundll32", "url.dll,FileProtocolHandler", url  // Windows
                        // or "open", url  // Mac
                });
            }
        } catch (Exception ex) {
            Platform.runLater(() ->
                    new Alert(Alert.AlertType.WARNING,
                            "Could not open browser automatically. Please visit: " + url).show());
        }
    }


    private void setupUI() {
        // Basic layout configuration
        setSpacing(20);
        setPadding(new Insets(15));
        setAlignment(Pos.TOP_CENTER);

        // Create control panel
        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER);
        controls.getChildren().addAll(
                new Label("Entity:"), entityComboBox,
                new Label("Months:"), monthsSpinner,
                createPredictButton()
        );

        // Setup table
        setupTable();

        // Add all components to main layout
        getChildren().addAll(
                new Label("Cash Flow Predictions"),
                controls,
                predictionChart,
                predictionTable
        );

        // Initialize data
        initializeData();
    }

    private LineChart<Number, Number> createChart() {
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Months Ahead");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Amount (ZAR)");
        return new LineChart<>(xAxis, yAxis);
    }

    private Button createPredictButton() {
        Button button = new Button("Generate Predictions");
        button.setOnAction(e -> handlePredict());
        button.setStyle("-fx-font-weight: bold; -fx-padding: 5 15;");
        return button;
    }

    private void setupTable() {
        TableColumn<Map.Entry<LocalDate, Double>, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getKey().toString()));

        TableColumn<Map.Entry<LocalDate, Double>, Number> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().getValue()));

        predictionTable.getColumns().addAll(dateCol, amountCol);
        predictionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void initializeData() {
        entityComboBox.setItems(FXCollections.observableArrayList(
                "coj-entity-1", "coj-entity-2", "coj-entity-3"
        ));
        entityComboBox.getSelectionModel().selectFirst();
    }

    private void handlePredict() {
        try {
            String entity = entityComboBox.getValue();
            int months = monthsSpinner.getValue();

            Map<LocalDate, Double> predictions = predictiveEngine.generatePredictions(entity, months);
            updateChart(predictions);
            updateTable(predictions);

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR,
                    "Prediction failed: " + e.getMessage()).show();
        }
    }

    private void updateChart(Map<LocalDate, Double> predictions) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Cash Flow Forecast");

        int monthCount = 1;
        for (Map.Entry<LocalDate, Double> entry : predictions.entrySet()) {
            series.getData().add(new XYChart.Data<>(
                    monthCount++,
                    entry.getValue()
            ));
        }

        predictionChart.getData().clear();
        predictionChart.getData().add(series);
    }

    private void updateTable(Map<LocalDate, Double> predictions) {
        predictionTable.getItems().clear();
        predictionTable.getItems().addAll(predictions.entrySet());
    }


}

*/
/*
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;


public class PredictionJavaUI extends BorderPane {

    private TableView<IncomeExp> table = new TableView<>();
    private ObservableList<IncomeExp> incomeList = FXCollections.observableArrayList();
    private Label inflowTotalLabel = new Label();
    private Label expenseTotalLabel = new Label();
    private Label netTotalLabel = new Label();

    private TextField scenarioField = new TextField();
    private TextField yearField = new TextField();
    private TextField entityField = new TextField();
    public TableColumn<IncomeExp, String> categoryColumn;

    public PredictionJavaUI() {
        scenarioField.setPromptText("Scenario ID");
        yearField.setPromptText("Year");
        entityField.setPromptText("Entity");

        Button loadButton = new Button("Load Data");
        loadButton.setOnAction(e -> loadData());

        Button exportButton = new Button("Export to Excel");
        exportButton.setOnAction(e -> exportToExcel());

        HBox filters = new HBox(10, scenarioField, yearField, entityField, loadButton, exportButton);
        filters.setPadding(new Insets(10));

        TableColumn<IncomeExp, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<IncomeExp, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<IncomeExp, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dateInput"));

        TableColumn<IncomeExp, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> {
            String type = data.getValue().getKeyIdentifier();
            return new javafx.beans.property.SimpleStringProperty(
                    "40".equals(type) ? "Inflow" : "Expense");
        });

        table.getColumns().addAll(typeCol, descCol, amountCol, dateCol);
        table.setItems(incomeList);

        inflowTotalLabel.setFont(Font.font(14));
        expenseTotalLabel.setFont(Font.font(14));
        netTotalLabel.setFont(Font.font(14));

        VBox totalsBox = new VBox(5, inflowTotalLabel, expenseTotalLabel, netTotalLabel);
        totalsBox.setPadding(new Insets(10));

        // Use `this` because you're extending BorderPane
        this.setTop(filters);
        this.setCenter(table);
        this.setBottom(totalsBox);
    }

    private void loadData() {
        String scenarioID = scenarioField.getText().trim();
        String yearFilter = yearField.getText().trim();
        String entity = entityField.getText().trim();

        FirebaseDatabaseOperations db = new FirebaseDatabaseOperations();
        db.getIncomeExpense(data -> {
            incomeList.clear();

            List<IncomeExp> filtered = (List<IncomeExp>) data.stream()
                    .filter(entry -> {
                        boolean scenarioMatch = scenarioID.isEmpty() || scenarioID.equals(entry.getScenarioID());
                        boolean entityMatch = entity.isEmpty() || entity.equals(entry.getEntity());
                        boolean yearMatch = true;

                        String rawDate = entry.getDateInput();
                        if (!yearFilter.isEmpty() && rawDate != null && rawDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                            try {
                                LocalDate date = LocalDate.parse(rawDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                                yearMatch = String.valueOf(date.getYear()).equals(yearFilter);
                            } catch (Exception ignored) {
                                yearMatch = false;
                            }
                        }

                        return scenarioMatch && entityMatch && yearMatch;
                    })
                    .map(entry -> {
                        String desc = entry.getDescription() == null ? "" : entry.getDescription();
                        if ("grants".equalsIgnoreCase(desc)) {
                            entry.setDescription("Grant");
                        }
                        return entry;
                    })
                    .collect(Collectors.toList());

            incomeList.addAll((Collection<? extends IncomeExp>) filtered);
            updateTotals();
        });
    }

    private void updateTotals() {
        double inflowTotal = incomeList.stream()
                .filter(e -> "40".equals(e.getKeyIdentifier()))
                .mapToDouble(IncomeExp::getAmount)
                .sum();

        double expenseTotal = incomeList.stream()
                .filter(e -> "50".equals(e.getKeyIdentifier()))
                .mapToDouble(IncomeExp::getAmount)
                .sum();

        inflowTotalLabel.setText("Total Inflows: R " + String.format("%,.2f", inflowTotal));
        expenseTotalLabel.setText("Total Expenses: R " + String.format("%,.2f", expenseTotal));
        netTotalLabel.setText("Net Result: R " + String.format("%,.2f", inflowTotal - expenseTotal));
    }

    private void exportToExcel() {
        // TODO: Implement with Apache POI if needed
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export");
        alert.setHeaderText("Feature Not Yet Implemented");
        alert.setContentText("Export to Excel will be implemented using Apache POI.");
        alert.showAndWait();
    }

}

 */
/*
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;




public class PredictionJavaUI extends BorderPane {
    private Label resultLabel;

    private final TableView<IncomeExp> table = new TableView<>();
    private final ObservableList<IncomeExp> incomeList = FXCollections.observableArrayList();
    private final Label inflowTotalLabel = new Label();
    private final Label expenseTotalLabel = new Label();
    private final Label netTotalLabel = new Label();

    private final TextField scenarioField = new TextField();
    private final TextField yearField = new TextField();
    private final TextField entityField = new TextField();
    private final ComboBox<String> monthComboBox = new ComboBox<>();
    private PredictiveEngine engine;

    public PredictionJavaUI() {
        scenarioField.setPromptText("Scenario ID");
        yearField.setPromptText("Year");
        entityField.setPromptText("Entity");

        // Use your PredictionEngine to predict from the loaded data
        FirestoreDataService dataService = new FirestoreDataService();
        engine = new PredictiveEngine(dataService);


        Button loadButton = new Button("Load Data");
        loadButton.setOnAction(e -> loadData());

        Button exportButton = new Button("Export to Excel");
        exportButton.setOnAction(e -> exportToExcel());

        Button predictButton = new Button("Run Prediction");
        predictButton.setOnAction(e -> onRunPrediction());

        monthComboBox.getItems().addAll(
                "All Months", "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        );
        monthComboBox.setValue("All Months"); // Default selection

        // Add to filters HBox
        HBox filters = new HBox(10, scenarioField, yearField, entityField,
                monthComboBox, loadButton, exportButton, predictButton);


        //HBox filters = new HBox(10, scenarioField, yearField, entityField, loadButton, exportButton, predictButton);
        //filters.setPadding(new Insets(10));

        TableColumn<IncomeExp, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> {
            String type = data.getValue().getKeyIdentifier();
            return new javafx.beans.property.SimpleStringProperty("40".equals(type) ? "Inflow" : "Expense");
        });

        TableColumn<IncomeExp, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<IncomeExp, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setCellFactory(column -> new TableCell<IncomeExp, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    // Format with 2 decimal places and comma separators
                    setText(String.format("%,.2f", amount));
                }
            }
        });

        TableColumn<IncomeExp, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell -> {
            IncomeExp item = cell.getValue();
            if (item.getDateInput() != null && !item.getDateInput().isEmpty()) {
                try {
                    LocalDate date = LocalDate.parse(item.getDateInput(), DateTimeFormatter.ISO_DATE);
                    return new SimpleStringProperty(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                } catch (Exception e) {
                    return new SimpleStringProperty("Invalid Date");
                }
            }
            return new SimpleStringProperty("");
        });

        TableColumn<IncomeExp, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category")); // assumes getter `getCategory()` exists

        table.getColumns().addAll(typeCol, descCol, amountCol, dateCol, categoryCol);
        table.setItems(incomeList);

        inflowTotalLabel.setFont(Font.font(14));
        expenseTotalLabel.setFont(Font.font(14));
        netTotalLabel.setFont(Font.font(14));

        resultLabel = new Label("Prediction: ");
        resultLabel.setFont(Font.font(14)); // Optional styling

        VBox totalsBox = new VBox(5, inflowTotalLabel, expenseTotalLabel, netTotalLabel);
        totalsBox.setPadding(new Insets(10));

        this.setTop(filters);
        this.setCenter(table);
        this.setBottom(totalsBox);
    }

    private boolean isValidDate(IncomeExp entry) {
        if (entry.getDateInput() == null || entry.getDateInput().isEmpty()) {
            return false;
        }
        try {
            LocalDate.parse(entry.getDateInput(), DateTimeFormatter.ISO_DATE);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void loadData() {
        String scenarioID = scenarioField.getText().trim();
        String yearFilter = yearField.getText().trim();
        String entity = entityField.getText().trim();
        String selectedMonth = monthComboBox.getValue();

        FirebaseDatabaseOperations db = new FirebaseDatabaseOperations();
        db.getIncomeExpense(rawData -> {
            List<IncomeExp> filtered = new ArrayList<>();
            final int[] missingDates = {0};  // Using array to make effectively final
            final int[] invalidDates = {0};
            final int[] recordsWithDates = {0};

            for (IncomeExp entry : rawData) {
                // Apply basic non-date filters first
                if (!scenarioID.isEmpty() && !scenarioID.equals(entry.getScenarioID())) continue;
                if (!entity.isEmpty() && !entity.equals(entry.getEntity())) continue;

                // Date handling
                LocalDate date = null;
                boolean hasValidDate = false;

                if (entry.getDateInput() != null && !entry.getDateInput().isEmpty()) {
                    try {
                        date = LocalDate.parse(entry.getDateInput(), DateTimeFormatter.ISO_DATE);
                        hasValidDate = true;
                        recordsWithDates[0]++;

                        // Apply date-based filters only if date exists
                        if (!yearFilter.isEmpty() && !String.valueOf(date.getYear()).equals(yearFilter)) {
                            continue;
                        }
                        if (!"All Months".equals(selectedMonth) &&
                                !date.getMonth().name().equalsIgnoreCase(selectedMonth.toUpperCase())) {
                            continue;
                        }
                    } catch (Exception e) {
                        invalidDates[0]++;
                    }
                } else {
                    missingDates[0]++;
                }

                // Apply your business logic
                if ("grants".equalsIgnoreCase(entry.getDescription())) {
                    entry.setDescription("Grant");
                }

                // Categorize
                if ("40".equals(entry.getKeyIdentifier())) {
                    entry.setCategory("Revenue");
                } else if ("50".equals(entry.getKeyIdentifier())) {
                    entry.setCategory("Operating Expense");
                } else {
                    entry.setCategory("Other");
                }

                filtered.add(entry);
            }

            Platform.runLater(() -> {
                incomeList.clear();
                incomeList.addAll(filtered);
                updateTotals();

                // Build status message
                String status = filtered.isEmpty() ? "No records found matching filters."
                        : "Loaded " + filtered.size() + " records";
                String details = "\n- " + missingDates[0] + " records had no dates" +
                        "\n- " + invalidDates[0] + " records had invalid dates" +
                        "\n- " + recordsWithDates[0] + " records with valid dates";

                showAlert("Load Results", "Data Loading Complete", status + details);
            });
        });
    }

    private void updateTotals() {
        double inflowTotal = incomeList.stream()
                .filter(e -> "40".equals(e.getKeyIdentifier()) || "Inflow".equalsIgnoreCase(e.getType()))
                .mapToDouble(IncomeExp::getAmount)
                .sum();

        double expenseTotal = incomeList.stream()
                .filter(e -> "50".equals(e.getKeyIdentifier()) || "Expense".equalsIgnoreCase(e.getType()))
                .mapToDouble(IncomeExp::getAmount)
                .sum();

        // Use consistent formatting for all totals
        NumberFormat format = NumberFormat.getNumberInstance();
        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(2);

        inflowTotalLabel.setText("Total Inflows: R " + format.format(inflowTotal));
        expenseTotalLabel.setText("Total Expenses: R " + format.format(expenseTotal));
        netTotalLabel.setText("Net Result: R " + format.format(inflowTotal - expenseTotal));
    }
    /*
    private void onRunPrediction() {
        if (incomeList.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Load data before running predictions.", ButtonType.OK);
            alert.setTitle("No Data");
            alert.setHeaderText("Cannot Run Prediction");
            alert.showAndWait();
            return;
        }

    }

    */
/*
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;

private void showAlert(String title, String header, String content) {
        Platform.runLater(() -> {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);

        // Optional: Set larger dialog size
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setPrefWidth(400);
        dialogPane.setPrefHeight(200);

        alert.showAndWait();
        });
        }
public void onRunPrediction() {
        // Get all inflow records with valid dates
        Map<LocalDate, Double> inflowsWithDates = incomeList.stream()
        .filter(e -> "40".equals(e.getKeyIdentifier()) || "Inflow".equalsIgnoreCase(e.getType()))
        .filter(e -> e.getDateInput() != null && !e.getDateInput().isEmpty())
        .collect(Collectors.toMap(
        e -> {
        try {
        return LocalDate.parse(e.getDateInput(), DateTimeFormatter.ISO_DATE);
        } catch (Exception ex) {
        return LocalDate.MIN; // Shouldn't happen due to filter
        }
        },
        IncomeExp::getAmount,
        (a, b) -> a + b // Sum amounts for same date
        ));

        if (inflowsWithDates.isEmpty()) {
        showAlert("Prediction Requirements",
        "Need inflow data with dates",
        "To run predictions, please ensure:\n" +
        "1. You have 'Inflow' type records\n" +
        "2. These records have valid dates\n" +
        "3. The correct filters are applied");
        return;
        }


        try {
        // Group by actual dates first
        Map<LocalDate, Double> dailyInflows = incomeList.stream()
        .filter(e -> "40".equals(e.getKeyIdentifier()) || "Inflow".equalsIgnoreCase(e.getType()))
        .filter(e -> e.getDateInput() != null && !e.getDateInput().isEmpty())
        .collect(Collectors.groupingBy(
        e -> LocalDate.parse(e.getDateInput(), DateTimeFormatter.ISO_DATE),
        Collectors.summingDouble(IncomeExp::getAmount)
        ));

        // Run prediction (30 days ahead)
        Map<LocalDate, Double> predictions = engine.predict(dailyInflows, 30);

        // Check if a specific month is selected
        String selectedMonth = monthComboBox.getValue();
        if (!"All Months".equals(selectedMonth)) {
        // If a specific month is selected, show daily predictions
        displayDailyPredictions(predictions);
        } else {
        // If "All Months" is selected, show monthly aggregation
        displayMonthlyPredictions(predictions);
        }
        } catch (Exception e) {
        showAlert("Prediction Error", "Prediction Failed", e.getMessage());
        }
        }

private void displayDailyPredictions(Map<LocalDate, Double> predictions) {
        // Create table with Date and Amount columns
        TableView<Map.Entry<LocalDate, Double>> table = new TableView<>();
        ObservableList<Map.Entry<LocalDate, Double>> data = FXCollections.observableArrayList(
        predictions.entrySet().stream()
        .sorted(Map.Entry.comparingByKey())
        .collect(Collectors.toList())
        );

        TableColumn<Map.Entry<LocalDate, Double>, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell ->
        new SimpleStringProperty(cell.getValue().getKey().format(DateTimeFormatter.ISO_DATE)));

        TableColumn<Map.Entry<LocalDate, Double>, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(cell ->
        new SimpleStringProperty(String.format("R %,.2f", cell.getValue().getValue())));

        table.getColumns().addAll(dateCol, amountCol);
        table.setItems(data);

        // Show dialog
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Daily Predictions");
        dialog.setHeaderText("Predicted Daily Inflows");
        dialog.getDialogPane().setContent(table);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
        }

private void displayMonthlyPredictions(Map<LocalDate, Double> predictions) {
        // Group predictions by year-month
        Map<YearMonth, Double> monthlyPredictions = predictions.entrySet().stream()
        .collect(Collectors.groupingBy(
        e -> YearMonth.from(e.getKey()),
        Collectors.summingDouble(Map.Entry::getValue)
        ));

        // Create table view for monthly predictions
        TableView<MonthlyPrediction> predictionTable = new TableView<>();
        ObservableList<MonthlyPrediction> tableData = FXCollections.observableArrayList();

        // Add columns
        TableColumn<MonthlyPrediction, String> yearMonthCol = new TableColumn<>("Month");
        yearMonthCol.setCellValueFactory(cell ->
        new SimpleStringProperty(cell.getValue().getYearMonth().format(DateTimeFormatter.ofPattern("MMM yyyy"))));

        TableColumn<MonthlyPrediction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(cell ->
        new SimpleStringProperty(String.format("R %,.2f", cell.getValue().getAmount())));

        predictionTable.getColumns().addAll(yearMonthCol, amountCol);

        // Populate data
        monthlyPredictions.forEach((ym, amount) -> {
        tableData.add(new MonthlyPrediction(ym, amount));
        });

        predictionTable.setItems(tableData);

        // Show dialog
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Monthly Predictions");
        dialog.setHeaderText("Predicted Monthly Inflows");
        dialog.getDialogPane().setContent(predictionTable);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
        }

// Helper class for monthly predictions
public static class MonthlyPrediction {
    private final YearMonth yearMonth;
    private final double amount;

    public MonthlyPrediction(YearMonth yearMonth, double amount) {
        this.yearMonth = yearMonth;
        this.amount = amount;
    }

    public YearMonth getYearMonth() { return yearMonth; }
    public double getAmount() { return amount; }
}
    // Helper class for monthly prediction display
    /*
    public static class MonthlyPrediction {
        private final int year;
        private final Map<Month, Double> monthlyAmounts;

        public MonthlyPrediction(int year, Map<Month, Double> monthlyAmounts) {
            this.year = year;
            this.monthlyAmounts = monthlyAmounts;
        }

        public int getYear() { return year; }
        public Map<Month, Double> getMonthlyAmounts() { return monthlyAmounts; }
    }
    */
    /*
    private void showPredictionResults(Map<LocalDate, Double> result) {
        Platform.runLater(() -> {
            NumberFormat format = NumberFormat.getNumberInstance();
            format.setMaximumFractionDigits(2);
            format.setMinimumFractionDigits(2);

            String formattedResults = result.entrySet().stream()
                    .map(e -> String.format("%s: R %s",
                            e.getKey().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                            format.format(e.getValue())))
                    .collect(Collectors.joining("\n"));

            resultLabel.setText("Prediction Results:\n" + formattedResults);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Prediction Result");
            alert.setHeaderText("Prediction Completed");
            alert.setContentText("Predicted inflow values:\n" + formattedResults);
            alert.showAndWait();
        });
    }

    private void exportToExcel() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export");
        alert.setHeaderText("Feature Not Yet Implemented");
        alert.setContentText("Export to Excel will be implemented using Apache POI.");
        alert.showAndWait();
    }

}

*/