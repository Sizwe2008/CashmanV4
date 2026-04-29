package com.example.cashman;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.util.Objects;

public class MonthlyCashReport extends Application {
    BorderPane layout;
    @Override
    public void start(Stage primaryStage) {
        // Create a grid layout for the tiles
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.BOTTOM_CENTER);
        grid.setHgap(25);
        grid.setVgap(25);
        grid.setPadding(new Insets(25, 25, 25, 25));

        Menu fileMenu = new Menu("File");
        //menu items
        fileMenu.getItems().add(new MenuItem("New..."));
        fileMenu.getItems().add(new MenuItem("Open..."));
        fileMenu.getItems().add(new MenuItem("Save..."));
        fileMenu.getItems().add(new SeparatorMenuItem());
        fileMenu.getItems().add(new MenuItem("Settings..."));
        fileMenu.getItems().add(new SeparatorMenuItem());
        MenuItem exitMenu = new MenuItem("Exit");
        exitMenu.setOnAction(e -> {
            LoginPage loginPage = new LoginPage();
            loginPage.start(primaryStage);
        });

        fileMenu.getItems().add(exitMenu);

        //Edit menu
        Menu editMenu = new Menu("_Edit");//underscore is for shortcut to view menu" press ALT and E
        //Edit menu
        editMenu.getItems().add(new MenuItem("Undo"));
        editMenu.getItems().add(new MenuItem("Redo"));
        editMenu.getItems().add(new SeparatorMenuItem());
        editMenu.getItems().add(new MenuItem("Copy"));
        editMenu.getItems().add(new MenuItem("Cut"));
        editMenu.getItems().add(new MenuItem("Paste"));
        editMenu.getItems().add(new SeparatorMenuItem());
        editMenu.getItems().add(new MenuItem("AutoFill Form"));
        // View menu
        Menu viewMenu = new Menu("_View");//underscore is for shortcut to view menu" press ALT and V
        viewMenu.getItems().add(new MenuItem("Rotate View"));
        viewMenu.getItems().add(new MenuItem("Page Navigation"));
        viewMenu.getItems().add(new SeparatorMenuItem());
        viewMenu.getItems().add(new MenuItem("Page display "));
        viewMenu.getItems().add(new MenuItem("Zoom"));
        // Help menu
        Menu helpMenu = new Menu("Help");

        helpMenu.getItems().add(new MenuItem("Cash Management"));
        helpMenu.getItems().add(new SeparatorMenuItem());
        helpMenu.getItems().add(new MenuItem("feedback"));
        helpMenu.getItems().add(new SeparatorMenuItem());
        helpMenu.getItems().add(new MenuItem("Check for updates"));

        //Maedin menu bar
        MenuBar menuBar = new MenuBar();
        menuBar.setStyle("-fx-background-color: white;");
        menuBar.getMenus().addAll(fileMenu,editMenu,viewMenu,helpMenu);



        // Create buttons for each section
        Button dailyCashInputButton = createTile("Daily Cash Input");
        Button CashReportButton = createTile("Cash Report");
        Button TreasuryDealSlipButton = createTile("Deal Slip Input");
        Button dashboardButton = createTile("Dashboard");
        Button marketDataButton = createTile("Market Data");
        Button budgetButton = createTile("Budget");
        Button analysisButton = createTile("Analysis");

        //create a comboBox for the user dropdown menu
        ComboBox<String> userDropdown = new ComboBox<>(
                FXCollections.observableArrayList("User Profile","Messages","Logout")
        );
        // Create a label for the logged-in user (replace "John Doe" with the actual username)
        Label userLabel = new Label("Logged in as: John Doe");

        // Create an HBox to hold the user label and the dropdown
        HBox userBox = new HBox(10);
        userBox.setAlignment(Pos.BOTTOM_RIGHT);
        userBox.getChildren().addAll(userLabel, userDropdown);

        // Creating Arrow Labels
        Label arrowRight = new Label("→");
        Label arrowDown = new Label("↓");
        Label arrowDiagonal = new Label("↘");



        // Add buttons to the grid
        grid.add(dailyCashInputButton, 0, 1);
        grid.add(CashReportButton, 0, 2);
        grid.add(TreasuryDealSlipButton, 1, 1);
        grid.add(dashboardButton, 0, 3);
        grid.add(marketDataButton, 1, 2);
        grid.add(budgetButton, 2, 1);
        grid.add(analysisButton, 1, 3);
        grid.add(userBox, 0, 4, 4, 1);

        // Wrap GridPane inside a VBox for proper centering
        VBox centerBox = new VBox(grid);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(50)); // Adds spacing around the layout


        layout = new BorderPane();
        layout.setTop(menuBar);
        layout.setCenter(centerBox);
        layout.getStyleClass().add("border-pane-style");

        VBox root = new VBox(layout);
        root.setAlignment(Pos.TOP_CENTER);
        root.setSpacing(20);
        root.getStyleClass().add("vbox-style");
        // Create a scene and set it in the stage
        Scene scene = new Scene(root, 1400, 800);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Styles.css")).toExternalForm());
        primaryStage.setScene(scene);

        // Set the stage title
        primaryStage.setTitle("Entry Page");

        // Show the stage
        primaryStage.show();

        //Handle dropdown menu options
        userDropdown.setOnAction(event -> {
            String selectedOption = userDropdown.getSelectionModel().getSelectedItem();
            if (selectedOption != null) {
                // Handle the selected option (e.g., navigate to profile, show messages, or logout)
                if (selectedOption.equals("User Profile")) {
                    System.out.println("Navigate to User Profile");
                } else if (selectedOption.equals("Messages")) {
                    System.out.println("Show Messages");
                } else if (selectedOption.equals("Logout")) {
                    // Implement logout logic here
                    primaryStage.close();
                }
            }
            // Clear the selection to prepare for the next interaction
            userDropdown.getSelectionModel().clearSelection();
        });

        // Handle button clicks to navigate to respective pages
        dailyCashInputButton.setOnAction(event -> {
            // Navigate to the Daily Cash Input page (you can implement this)
            // For now, let's just print a message
            DailyCashInput dailyCashInput = new DailyCashInput();
            Stage dailyCashInputstage = new Stage();
            dailyCashInput.start(dailyCashInputstage);

        });

        CashReportButton.setOnAction(event -> {
            // Navigate to the Weekly Cash Report page (you can implement this)
            WeeklyCashReport cashReport = new WeeklyCashReport();
            Stage cashReportstage = new Stage();
            cashReport.start(cashReportstage);

        });

        TreasuryDealSlipButton.setOnAction(event -> {
            // Navigate to the Monthly Cash Report page (you can implement this)
            TreasuryDealCapture captureReport= new TreasuryDealCapture();
            Stage treasuryDealCapturestage = new Stage();
            try {
                captureReport.start(treasuryDealCapturestage);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });

        dashboardButton.setOnAction(event -> {
            // Navigate to the Dashboard page (you can implement this)
            Dashboard dashboard= new Dashboard();
            Stage dashboardstage = new Stage();
            dashboard.start(dashboardstage);

        });

        marketDataButton.setOnAction(event -> {
            try {
                File marketData = new File("/Users/sizwe/IdeaProjects/CashMan/src/main/java/com/example/cashman/marketDataWebPage.html");
                if(Desktop.isDesktopSupported()) {
                    Desktop desktop = Desktop.getDesktop();
                    if (marketData.exists()) {
                        desktop.open(marketData);
                    }else {
                        System.out.println("File not found: " + marketData.getAbsolutePath());
                    }
                }else {
                    System.out.println("Desktop is not supported");
                }
            }catch (Exception e) {
                e.printStackTrace();
            }

        });

        budgetButton.setOnAction(event -> {
            // Navigate to the Budget page (you can implement this)
            // For now, let's just print a message
            System.out.println("Navigate to Budget");
        });

        analysisButton.setOnAction(event -> {

            try {
                AnalysisReport analysisReport = new AnalysisReport();
                Stage analysisStage = new Stage();
                analysisReport.start(analysisStage);
            } catch (Exception e) {
                e.printStackTrace();
            }

        });
    }

    // Helper method to create a tile button
    private Button createTile(String text) {
        Button button = new Button(text);
        button.setMinSize(200, 100); // Set the tile size
        return button;
    }



}
