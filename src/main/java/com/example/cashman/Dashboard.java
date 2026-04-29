package com.example.cashman;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.util.Objects;


public class Dashboard extends Application {
    private WebEngine webEngine;
    private WebView webView;
    BorderPane layout;
    @Override
    public void start(Stage primaryStage) {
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


            webView = new WebView();
            webEngine = webView.getEngine();
            //webView.setPrefWidth(1400);
            //webView.setPrefHeight(700);
            //webEngine.setJavaScriptEnabled(true);
            webView.prefWidthProperty().bind(primaryStage.widthProperty());
            webView.prefHeightProperty().bind(primaryStage.heightProperty());

            // Create a Toggle Button to switch to full-screen mode


            // Add this before loading the report
            webEngine.executeScript(
                    "console.log('Current access token: ' + " +
                            "(document.querySelector('iframe')?.getAttribute('powerbi-access-token') || 'Not found'));"
            );


            //Load Power BI report into Webview
            webEngine.load(

                    "https://app.powerbi.com/view?r=eyJrIjoiNzBlOTJhMWEtMzE4Yi00YzU4LWFmNjQtMDZlMTljODE1OTIwIiwidCI6IjA4MjRkNzc5LWFiNmUtNGIyZi1iMDAxLWNmMjk5NWZjN2RiNiIsImMiOjl9"
            );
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


        Button refreshButton = new Button("Refresh");
            refreshButton.setOnAction(e -> refreshPowerBIReports(webView));
            GridPane grid = new GridPane();
            grid.setPadding(new Insets(10));
            grid.setHgap(10);
            grid.setVgap(10);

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
            grid.add(refreshButton, 0, 0);
            grid.add(fullScreenToggle, 1, 0);

            layout = new BorderPane();
            layout.setTop(menuBar);
            layout.setBottom(webView);
            layout.setCenter(grid);

            VBox root = new VBox(layout);

            Scene scene = new Scene(root, 1400, 1000);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.setTitle("Dashboard");

            primaryStage.show();
    }
    public void refreshPowerBIReports(WebView webView) {
        webEngine.reload();
    }



}
