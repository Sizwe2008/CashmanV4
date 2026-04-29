package com.example.cashman;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.File;
import java.util.Objects;

public class WelcomePage extends Application {
    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        // Create a label with a welcome message
        Label welcomeLabel = new Label("Welcome to Cash Management System");
        welcomeLabel.setStyle("-fx-font-size: 40");
        Button loginButton =  new Button("Login");
        Button signupButton = new Button("Signup");



        //Add action for the buttons
        loginButton.setOnAction(e -> {
            LoginPage loginPage = new LoginPage();
            loginPage.start(primaryStage);
        });
        signupButton.setOnAction(e -> {
            SignupPage signupPage = new SignupPage();
            signupPage.start(primaryStage);
        });


        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(loginButton,signupButton);

        root.setTop(welcomeLabel);
        root.setCenter(buttonBox);
        root.setPrefSize(400,300);
        BorderPane.setAlignment(welcomeLabel, Pos.TOP_CENTER);

        int screenwidth = 1400;
        int screenheight = 1000;
        File css = new File("/src/Viper.css");
        // Create a scene
        Scene scene = new Scene(root, screenwidth, screenheight);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Styles.css")).toExternalForm());
        // Set the scene for the primary stage
        primaryStage.setScene(scene);

        // Set the title for the window
        primaryStage.setTitle("Welcome Page");


        // Show the window
        primaryStage.show();
    }
    private void openLoginPage() {
        // Create and show the login page (you need to implement this)
        LoginPage loginPage = new LoginPage();
        Stage loginStage = new Stage();
        loginPage.start(loginStage);
    }

    private void openSignupPage() {
        // Create and show the signup page (you need to implement this)
        SignupPage signupPage = new SignupPage();
        Stage signupStage = new Stage();
        signupPage.start(signupStage);
    }



}
