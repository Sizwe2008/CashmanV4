package com.example.cashman;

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

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class PredictionJavaUI extends BorderPane {
    private Label resultLabel;
    private final TableView<IncomeExp> table = new TableView<>();
    private final ObservableList<IncomeExp> incomeList = FXCollections.observableArrayList();

    // Basic filter controls
    private final TextField yearField = new TextField();
    private final ComboBox<String> monthComboBox = new ComboBox<>();
    private final ComboBox<Integer> yearComboBox = new ComboBox<>();
    private PredictiveEngine engine;
    private final Label inflowTotalLabel = new Label();
    private final Label expenseTotalLabel = new Label();
    private final Label netTotalLabel = new Label();

    public PredictionJavaUI() {
        // Initialize month selector
        FirestoreDataService dataService = new FirestoreDataService();
        this.engine = new PredictiveEngine(dataService);

        monthComboBox.getItems().addAll("All Months", "January", "February", "March", "April",
                "May", "June", "July", "August", "September",
                "October", "November", "December");
        monthComboBox.setValue("All Months");

        // Setup UI
        setupTableColumns();
        setupFilters();

        // Initial load
        loadData();
    }

    private void setupTableColumns() {
        table.getColumns().clear();

        // Type Column
        TableColumn<IncomeExp, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        "40".equals(cell.getValue().getKeyIdentifier()) ? "Inflow" : "Expense"
                )
        );

        // Description Column
        TableColumn<IncomeExp, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Amount Column (formatted)
        TableColumn<IncomeExp, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        String.format("R %,.2f", cell.getValue().getAmount())
                )
        );

        // Date Column (handles null/missing dates)
        TableColumn<IncomeExp, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell -> {
            IncomeExp item = cell.getValue();
            if (item.getDateInput() == null || item.getDateInput().isEmpty()) {
                return new SimpleStringProperty("");
            }
            try {
                LocalDate date = LocalDate.parse(item.getDateInput(), DateTimeFormatter.ISO_DATE);
                return new SimpleStringProperty(date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
            } catch (Exception e) {
                return new SimpleStringProperty("Invalid Date");
            }
        });

        // Category Column
        TableColumn<IncomeExp, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        table.getColumns().addAll(typeCol, descCol, amountCol, dateCol, categoryCol);
        table.setItems(incomeList);

        inflowTotalLabel.setFont(Font.font(14));
        expenseTotalLabel.setFont(Font.font(14));
        netTotalLabel.setFont(Font.font(14));

        resultLabel = new Label("Prediction: ");
        resultLabel.setFont(Font.font(14)); // Optional styling

        VBox totalsBox = new VBox(5, inflowTotalLabel, expenseTotalLabel, netTotalLabel);
        totalsBox.setPadding(new Insets(10));


        this.setBottom(totalsBox);
    }

    private void setupFilters() {
        yearField.setPromptText("Year");

        yearComboBox.setPromptText("Select Year");
        yearComboBox.getItems().addAll(2020, 2021, 2022, 2023, 2024, 2025);

        // Update totals when selection changes
        yearComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateTotals());
        monthComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateTotals());


        //Button exportButton = new Button("Export to Excel");
        //exportButton.setOnAction(e -> exportToExcel());

        Button predictButton = new Button("Run Prediction");
        predictButton.setOnAction(e -> onRunPrediction());

        Button loadButton = new Button("Load Data");
        loadButton.setOnAction(e -> loadData());

        HBox filters = new HBox(10, yearComboBox, monthComboBox, loadButton, predictButton);
        filters.setPadding(new Insets(10));

        this.setTop(filters);
        this.setCenter(table);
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

    private void loadData() {

        String yearFilter = yearField.getText().trim();
        String selectedMonth = monthComboBox.getValue();

        FirebaseDatabaseOperations db = new FirebaseDatabaseOperations();
        db.getIncomeExpense(rawData -> {
            List<IncomeExp> filtered = rawData.stream()
                    .filter(entry -> {
                        // Year filter
                        if (!yearFilter.isEmpty()) {
                            try {
                                if (entry.getDateInput() == null) return false;
                                LocalDate date = LocalDate.parse(entry.getDateInput(), DateTimeFormatter.ISO_DATE);
                                if (!String.valueOf(date.getYear()).equals(yearFilter)) {
                                    return false;
                                }
                            } catch (Exception e) {
                                return false;
                            }
                        }

                        // Month filter
                        if (!"All Months".equals(selectedMonth)) {
                            try {
                                if (entry.getDateInput() == null) return false;
                                LocalDate date = LocalDate.parse(entry.getDateInput(), DateTimeFormatter.ISO_DATE);
                                if (!date.getMonth().name().equalsIgnoreCase(selectedMonth.toUpperCase())) {
                                    return false;
                                }
                            } catch (Exception e) {
                                return false;
                            }
                        }
                        return true;
                    })
                    .collect(Collectors.toList());

            Platform.runLater(() -> {
                incomeList.clear();
                incomeList.addAll(filtered);
                updateTotals();

                // Show simple status
                if (filtered.isEmpty()) {
                    showStatus("No records found matching filters");
                } else {
                    showStatus("Loaded " + filtered.size() + " records");
                }
            });
        });
    }

    private void showStatus(String message) {
        // Simple status display (can be enhanced later)
        System.out.println(message); // Or show in a status label
    }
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
    public void onRunPrediction1() {
        // Filter for selected year/month
        Integer selectedYear = yearComboBox.getValue();
        String selectedMonth = monthComboBox.getValue();

        // Get historical data for the selected period
        Map<LocalDate, Double> historicalData = incomeList.stream()
                .filter(e -> isInflow(e))
                .filter(e -> e.getDateInput() != null)
                .filter(e -> {
                    LocalDate date = LocalDate.parse(e.getDateInput(), DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                    return (selectedYear == null || date.getYear() == selectedYear) &&
                            ("All Months".equals(selectedMonth) ||
                                    date.getMonth().name().equalsIgnoreCase(selectedMonth));
                })
                .collect(Collectors.toMap(
                        e -> LocalDate.parse(e.getDateInput(), DateTimeFormatter.ofPattern("dd-MM-yyyy")),
                        IncomeExp::getAmount,
                        Double::sum
                ));

        if (historicalData.isEmpty()) {
            showAlert("No Data", "Cannot Predict",
                    "No historical inflow data for selected period");
            return;
        }

        try {
            // Run prediction with better model configuration
            engine.setModel(PredictiveEngine.ModelType.MOVING_AVERAGE); // Or your preferred model
            Map<LocalDate, Double> predictions = engine.predict(historicalData, 12); // 12 months ahead

            // Display enhanced summary
            displayMonthlyPredictions(predictions);
        } catch (Exception e) {
            showAlert("Error", "Prediction Failed", e.getMessage());
        }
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
        // Group by month and calculate totals
        Map<YearMonth, Double> monthlyInflows = predictions.entrySet().stream()
                .collect(Collectors.groupingBy(
                        e -> YearMonth.from(e.getKey()),
                        Collectors.summingDouble(Map.Entry::getValue)
                ));

        // Calculate expenses for same periods
        Map<YearMonth, Double> monthlyExpenses = incomeList.stream()
                .filter(e -> "50".equals(e.getKeyIdentifier()) || "Expense".equalsIgnoreCase(e.getType()))
                .filter(e -> e.getDateInput() != null)
                .collect(Collectors.groupingBy(
                        e -> YearMonth.from(LocalDate.parse(e.getDateInput(), DateTimeFormatter.ofPattern("dd-MM-yyyy"))),
                        Collectors.summingDouble(IncomeExp::getAmount)
                ));

        // Create summary data
        ObservableList<MonthSummary> summaryData = FXCollections.observableArrayList();
        monthlyInflows.forEach((ym, inflow) -> {
            double expense = monthlyExpenses.getOrDefault(ym, 0.0);
            summaryData.add(new MonthSummary(
                    ym,
                    inflow,
                    expense,
                    inflow - expense
            ));
        });

        // Create table
        TableView<MonthSummary> table = new TableView<>();

        // Month Column
        TableColumn<MonthSummary, String> monthCol = new TableColumn<>("Month");
        monthCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getMonth().format(DateTimeFormatter.ofPattern("MMM yyyy"))));

        // Inflows Column
        TableColumn<MonthSummary, String> inflowCol = new TableColumn<>("Inflows");
        inflowCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("R %,.2f", cell.getValue().getInflow())));

        // Expenses Column
        TableColumn<MonthSummary, String> expenseCol = new TableColumn<>("Expenses");
        expenseCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("R %,.2f", cell.getValue().getExpense())));

        // Net Column
        TableColumn<MonthSummary, String> netCol = new TableColumn<>("Net");
        netCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("R %,.2f", cell.getValue().getNet())));
        netCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty) {
                    setText(item);
                    setStyle(getItem().contains("-") ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
                }
            }
        });

        table.getColumns().addAll(monthCol, inflowCol, expenseCol, netCol);
        table.setItems(summaryData);

        // Show dialog
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Monthly Financial Summary");
        dialog.setHeaderText("Predicted vs Actual Results");
        dialog.getDialogPane().setContent(table);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
    }

    // Helper class
    public static class MonthSummary {
        private final YearMonth month;
        private final double inflow;
        private final double expense;
        private final double net;

        public MonthSummary(YearMonth month, double inflow, double expense, double net) {
            this.month = month;
            this.inflow = inflow;
            this.expense = expense;
            this.net = net;
        }

        // Constructor and getters
        public YearMonth getMonth() { return month; }
        public double getInflow() { return inflow; }
        public double getExpense() { return expense; }
        public double getNet() { return net; }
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
    // Add this helper method to your PredictionJavaUI class
    private boolean isInflow(IncomeExp entry) {
        // Check both possible inflow indicators
        return "40".equals(entry.getKeyIdentifier()) ||
                "Inflow".equalsIgnoreCase(entry.getType());
    }

    // Then modify your stream to use the method safely:
    Map<LocalDate, Double> historicalData = incomeList.stream()
            .filter(e -> e != null) // First filter out null entries
            .filter(this::isInflow)  // Use method reference
            .filter(e -> {
                try {
                    // Handle date parsing safely
                    if (e.getDateInput() == null || e.getDateInput().isEmpty()) {
                        return false;
                    }
                    LocalDate date = LocalDate.parse(e.getDateInput(), DateTimeFormatter.ofPattern("dd-MM-yyyy"));

                    // Apply year/month filters
                    Integer selectedYear = yearComboBox.getValue();
                    String selectedMonth = monthComboBox.getValue();

                    boolean yearMatches = selectedYear == null || date.getYear() == selectedYear;
                    boolean monthMatches = "All Months".equals(selectedMonth) ||
                            date.getMonth().name().equalsIgnoreCase(selectedMonth);

                    return yearMatches && monthMatches;
                } catch (Exception ex) {
                    return false; // Skip records with invalid dates
                }
            })
            .collect(Collectors.toMap(
                    e -> {
                        try {
                            return LocalDate.parse(e.getDateInput(), DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                        } catch (Exception ex) {
                            return LocalDate.MIN; // Shouldn't happen due to previous filters
                        }
                    },
                    IncomeExp::getAmount,
                    Double::sum // Combine amounts for same date
            ));

}