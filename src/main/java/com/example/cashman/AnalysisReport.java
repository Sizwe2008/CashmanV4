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

import java.util.Objects;

public class AnalysisReport extends Application {
    Text entityName, fiscalYear, companyCode, companyCodeValue, year, month, actMont;
    BorderPane layout;
    private WebEngine webEngine;
    private WebView webView;

    public void start(Stage primaryStage) throws InterruptedException {
        System.out.println("analysis started");
        //File menu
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
            FirstPage firstPage = new FirstPage();
            firstPage.start(primaryStage);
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
        menuBar.getMenus().addAll(fileMenu,editMenu,viewMenu,helpMenu);


        layout = new BorderPane();
        entityName = new Text("COJ ENTITIES");
        entityName.setStyle("-fx-font-size: 25");
        fiscalYear = new Text("Fiscal year");
        fiscalYear.setStyle("-fx-font-size: 15");
        year = new Text("2024");
        year.setStyle("-fx-font-size: 15");
        companyCode = new Text("Company code");
        companyCode.setStyle("-fx-font-size: 15");
        companyCodeValue = new Text("444-205");
        companyCodeValue.setStyle("-fx-font-size: 15");
        month = new Text("Month");
        month.setStyle("-fx-font-size: 15");
        actMont = new Text("January");
        actMont.setStyle("-fx-font-size: 15");
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.TOP_LEFT);
        //grid.setMaxHeight(100);
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refreshPowerBIReports(webView));

        grid.setHgap(50);
        grid.setVgap(30);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(companyCode, 0, 0);
        grid.add(companyCodeValue, 1, 0);
        grid.add(entityName, 4, 0);
        grid.add(fiscalYear, 0, 2);
        grid.add(year, 1, 2);
        grid.add(refreshButton,4,2);
        grid.add(month, 0, 1);
        grid.add(actMont, 1, 1);



        // Create the WebView and wrap it with navigation
        webView = new WebView();
        webEngine = webView.getEngine();
        webView.prefWidthProperty().bind(primaryStage.widthProperty());
        webView.prefHeightProperty().bind(primaryStage.heightProperty());

        // Create a Toggle Button to switch to full-screen mode
        ToggleButton fullScreenToggle = new ToggleButton("Full-Screen Report");
        fullScreenToggle.setOnAction(e -> {
            if (fullScreenToggle.isSelected()) {
                // Hide all headers
                layout.setTop(null); // Hide menu bar
                layout.setCenter(null); // Hide grid with filters
                webView.setPrefWidth(1400);
                webView.setPrefHeight(900);
            } else {
                // Restore headers
                layout.setTop(menuBar);
                layout.setCenter(grid);
                webView.setPrefWidth(1450);
                webView.setPrefHeight(600);
            }
        });

        // Add toggle button to the grid or somewhere visible
        grid.add(fullScreenToggle, 5, 2);

        webView = new WebView();
        webEngine = webView.getEngine();
        //webView.setPrefWidth(1400);
        //webView.setPrefHeight(600);
        //webEngine.setJavaScriptEnabled(true);
        webView.prefWidthProperty().bind(primaryStage.widthProperty());
        webView.prefHeightProperty().bind(primaryStage.heightProperty());

        //Load Power BI report into Webview
        webEngine.load("https://app.powerbi.com/view?r=eyJrIjoiMTIzY2U5N2QtYTJlZS00YzdjLWE3MGUtYWRiMjkwMTRlMThhIiwidCI6IjA4MjRkNzc5LWFiNmUtNGIyZi1iMDAxLWNmMjk5NWZjN2RiNiIsImMiOjl9");
        webEngine.documentProperty().addListener((obs, oldDoc, newDoc) -> {
            if (newDoc != null) {
                webEngine.executeScript(
                        "var style = document.createElement('style');"
                                + "style.innerHTML = 'body { font-size: 8px !important; }';"
                                + "document.head.appendChild(style);"
                );
            }
        });
        webEngine.documentProperty().addListener((observable, oldDoc, newDoc) -> {
            if (newDoc != null) {
                webEngine.executeScript(
                        "setTimeout(function() {" +
                                "   var btnContainer = document.createElement('div');" +
                                "   btnContainer.style.position = 'fixed';" +
                                "   btnContainer.style.bottom = '20px';" +
                                "   btnContainer.style.left = '50%';" +
                                "   btnContainer.style.transform = 'translateX(-50%)';" +
                                "   btnContainer.style.zIndex = '9999';" +
                                "   " +
                                "   var prevBtn = document.createElement('button');" +
                                "   prevBtn.innerText = 'Previous';" +
                                "   prevBtn.style.margin = '5px';" +
                                "   prevBtn.onclick = function() {" +
                                "       var prev = document.querySelector('[aria-label=\"Previous Page\"]');" +
                                "       if (prev) prev.click();" +
                                "   };" +
                                "   " +
                                "   var nextBtn = document.createElement('button');" +
                                "   nextBtn.innerText = 'Next';" +
                                "   nextBtn.style.margin = '5px';" +
                                "   nextBtn.onclick = function() {" +
                                "       var next = document.querySelector('[aria-label=\"Next Page\"]');" +
                                "       if (next) next.click();" +
                                "   };" +
                                "   " +
                                "   btnContainer.appendChild(prevBtn);" +
                                "   btnContainer.appendChild(nextBtn);" +
                                "   document.body.appendChild(btnContainer);" +
                                "}, 3000);"
                );
            }
        });


        layout.setTop(menuBar);
        layout.setBottom(webView);
        layout.setCenter(grid);

        VBox root = new VBox(layout);
        Scene scene = new Scene(root, 1400, 1000);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("What-if analysis");

        primaryStage.show();
    }

    public void refreshPowerBIReports(WebView webView) {
        webEngine.reload();
    }


}