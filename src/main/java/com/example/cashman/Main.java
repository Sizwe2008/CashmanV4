package com.example.cashman;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {


    WelcomePage welcomePage = new WelcomePage();
    welcomePage.start(primaryStage);
    }
    public static void main(String[] args) {

        // Call the initialize() method to initialize Firebase
        FirebaseManager.initialize();
    }

}
