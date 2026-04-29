package com.example.cashman;


import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

public class PredictiveAnalysisReport extends Application {
    Text entityName, fiscalYear, companyCode, companyCodeValue;
    BorderPane layout;
    private WebEngine webEngine;
    private WebView webView;
    private ComboBox<String> yearComboBox;
    private ComboBox<String> monthComboBox;
    private ComboBox<String> predictionTypeComboBox;

    @Override
    public void start(Stage primaryStage) {
        // Create menu bar (similar to your other reports)
        MenuBar menuBar = createMenuBar(primaryStage);

        layout = new BorderPane();

        // Create UI components
        createHeaderComponents();
        createPredictionControls();

        // Create grid layout
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.TOP_LEFT);
        grid.setHgap(50);
        grid.setVgap(30);
        grid.setPadding(new Insets(25, 25, 25, 25));

        // Add components to grid
        grid.add(companyCode, 0, 0);
        grid.add(companyCodeValue, 1, 0);
        grid.add(entityName, 4, 0);
        grid.add(fiscalYear, 0, 2);
        grid.add(yearComboBox, 1, 2);
        grid.add(new Label("Month:"), 0, 1);
        grid.add(monthComboBox, 1, 1);
        grid.add(new Label("Prediction Type:"), 2, 1);
        grid.add(predictionTypeComboBox, 3, 1);

        // Create refresh button with prediction capability
        Button predictButton = new Button("Generate Prediction");
        predictButton.setOnAction(e -> generatePrediction());
        grid.add(predictButton, 4, 2);

        // Initialize WebView for Power BI reports
        webView = new WebView();
        webEngine = webView.getEngine();

        // Load default Power BI report
        loadDefaultReport();

        // Set up layout
        layout.setTop(menuBar);
        layout.setBottom(webView);
        layout.setCenter(grid);

        VBox root = new VBox(layout);
        Scene scene = new Scene(root, 1200, 1000);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Predictive Analysis - Operational Efficiency");
        primaryStage.show();
    }

    private MenuBar createMenuBar(Stage primaryStage) {
        // File menu
        Menu fileMenu = new Menu("File");
        MenuItem exitMenu = new MenuItem("Exit");
        exitMenu.setOnAction(e -> {
            FirstPage firstPage = new FirstPage();
            firstPage.start(primaryStage);
        });
        fileMenu.getItems().addAll(
                new MenuItem("New..."),
                new MenuItem("Open..."),
                new MenuItem("Save..."),
                new SeparatorMenuItem(),
                new MenuItem("Settings..."),
                new SeparatorMenuItem(),
                exitMenu
        );

        // Edit menu
        Menu editMenu = new Menu("_Edit");
        editMenu.getItems().addAll(
                new MenuItem("Undo"),
                new MenuItem("Redo"),
                new SeparatorMenuItem(),
                new MenuItem("Copy"),
                new MenuItem("Cut"),
                new MenuItem("Paste"),
                new SeparatorMenuItem(),
                new MenuItem("AutoFill Form")
        );

        // View menu
        Menu viewMenu = new Menu("_View");
        viewMenu.getItems().addAll(
                new MenuItem("Rotate View"),
                new MenuItem("Page Navigation"),
                new SeparatorMenuItem(),
                new MenuItem("Page display"),
                new MenuItem("Zoom")
        );

        // Help menu
        Menu helpMenu = new Menu("Help");
        helpMenu.getItems().addAll(
                new MenuItem("Cash Management"),
                new SeparatorMenuItem(),
                new MenuItem("Feedback"),
                new SeparatorMenuItem(),
                new MenuItem("Check for updates")
        );

        MenuBar menuBar = new MenuBar();
        menuBar.getMenus().addAll(fileMenu, editMenu, viewMenu, helpMenu);
        return menuBar;
    }

    private void createHeaderComponents() {
        entityName = new Text("COJ ENTITIES - PREDICTIVE ANALYSIS");
        entityName.setStyle("-fx-font-size: 25");

        fiscalYear = new Text("Fiscal Year:");
        fiscalYear.setStyle("-fx-font-size: 15");

        companyCode = new Text("Company Code:");
        companyCode.setStyle("-fx-font-size: 15");

        companyCodeValue = new Text("444-205");
        companyCodeValue.setStyle("-fx-font-size: 15");
    }

    private void createPredictionControls() {
        // Year selection
        yearComboBox = new ComboBox<>();
        yearComboBox.getItems().addAll(
                "2024", "2025", "2026", "2027", "2028"
        );
        yearComboBox.setValue("2024");

        // Month selection
        monthComboBox = new ComboBox<>();
        monthComboBox.getItems().addAll(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        );
        monthComboBox.setValue("January");

        // Prediction type selection
        predictionTypeComboBox = new ComboBox<>();
        predictionTypeComboBox.getItems().addAll(
                "Cash Flow Forecast",
                "Expense Trend Analysis",
                "Revenue Projection",
                "Operational Efficiency",
                "Risk Assessment"
        );
        predictionTypeComboBox.setValue("Operational Efficiency");
    }

    private void loadDefaultReport() {
        // Load a default Power BI report for predictive analysis
        webEngine.load("https://app.powerbi.com/view?r=eyJrIjoiNTZlOWE0MmItZmQ0Yi00YTg3LTllM2EtY2I4YzIxZDA2MjJhIiwidCI6IjA4MjRkNzc5LWFiNmUtNGIyZi1iMDAxLWNmMjk5NWZjN2RiNiIsImMiOjl9");
    }

    private void generatePrediction() {
        String selectedYear = yearComboBox.getValue();
        String selectedMonth = monthComboBox.getValue();
        String selectedPredictionType = predictionTypeComboBox.getValue();

        // Here you would typically:
        // 1. Call your prediction service/algorithm
        // 2. Update the Power BI report with new parameters
        // 3. Refresh the report

        // For now, we'll just reload the report with a query string
        String reportUrl = "https://app.powerbi.com/view?r=eyJrIjoiNTZlOWE0MmItZmQ0Yi00YTg3LTllM2EtY2I4YzIxZDA2MjJhIiwidCI6IjA4MjRkNzc5LWFiNmUtNGIyZi1iMDAxLWNmMjk5NWZjN2RiNiIsImMiOjl9" +
                "&year=" + selectedYear +
                "&month=" + selectedMonth +
                "&type=" + selectedPredictionType.replace(" ", "%20");

        webEngine.load(reportUrl);

        // Show confirmation
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Prediction Generated");
        alert.setHeaderText("Prediction Parameters Set");
        alert.setContentText("Showing " + selectedPredictionType + " for " + selectedMonth + " " + selectedYear);
        alert.showAndWait();
    }

    public void refreshPowerBIReports(WebView webView) {
        webEngine.reload();
    }
}