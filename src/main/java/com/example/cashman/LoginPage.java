package com.example.cashman;

import com.google.firebase.auth.FirebaseAuth;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Scanner;

public class LoginPage extends Application {
    FirebaseAuth auth;
    TextField emailTextField;
    PasswordField passwordField;
    Button backButton;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Login Page");

        // Create the login form layout using a GridPane
        GridPane grid = new GridPane();
        grid.setAlignment(javafx.geometry.Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        // Create form fields
        Label emailLabel = new Label("Email:");
        emailTextField = new TextField();

        Label passwordLabel = new Label("Password:");
        passwordField = new PasswordField();

        // Add form fields to the grid
        grid.add(emailLabel, 0, 0);
        grid.add(emailTextField, 1, 0);
        grid.add(passwordLabel, 0, 1);
        grid.add(passwordField, 1, 1);

        // Create a login button
        Button loginButton = new Button("Login");

        // Create a back button
        Button backButton = new Button("Back");

        loginButton.setOnAction(e -> {
            try {
                loginUserAccount(primaryStage);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }

        });

        // Create a layout for buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(loginButton, backButton);
        grid.add(buttonBox, 1, 2);

        // Create a scene and set it in the stage
        Scene scene = new Scene(grid, 1400, 800);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Styles.css")).toExternalForm());
        // Set the scene for the primary stage
        primaryStage.setScene(scene);

        // Set the stage title
        primaryStage.setTitle("Login");
        //primaryStage.initStyle(StageStyle.valueOf("-fx-background-color: #617E80"));

        // Show the stage
        primaryStage.show();

        //auth = FirebaseAuth.getInstance();

        // Handle back button click
        backButton.setOnAction(event -> {
            // Navigate back to the entry page (list of application pages)
            WelcomePage welcomePage = new WelcomePage();
            welcomePage.start(primaryStage);
        });

    }
    // firebaseAuth = FirebaseAuth.getInstance();

    // Handle login button click
    private void loginUserAccount(Stage primaryStage) throws IOException {
        String email = emailTextField.getText();
        String password = passwordField.getText();

        //Check if email and password are non empty
        if (email.isEmpty() || password.isEmpty()) {
            System.out.println("Error: Email and password cannot be empty");
            //show error message to the user
            showErrorAlert("Email and password cannot be empty");
            return;
        }

        HttpURLConnection connection = null;
        try {
            //Firebase authentication REST API for creating a new user
            String firebaseUrl = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=AIzaSyAyeqiJjeT5y5HhnoEAWKIxc8vMJtCDnCI";

            //JSON payload for user registration
            String payload = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\", \"reyturnSecureToken\": true}";
            System.out.println("Request payload:" + payload);

            //HttpURLConnection connection = null;
            try {
                //Make a post request to Firebase REST API
                URL url = new URL(firebaseUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);

                //Write payload to the request body
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = payload.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
                //Read the response from the server
                int responseCode = connection.getResponseCode();
                System.out.println("responseCode" + responseCode);
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    //Success   login
                    try (Scanner scanner = new Scanner(connection.getInputStream())) {
                        String response = scanner.useDelimiter("\\A").next();
                        System.out.println(response);
                    }
                    //Close the connection
                    connection.disconnect();
                    //Proceed to the next page
                    FirstPage firstPage = new FirstPage();
                    firstPage.start(primaryStage);
                } else {
                    //Invalid credentials
                    System.out.println("Error: Invalid: " + readResponse(connection));
                    //Show Alert
                    showErrorAlert("Incorrecct username or password");
                }

            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error:" + readResponse(connection));
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
        private String readResponse (HttpURLConnection connection) throws IOException {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {

                    response.append(line);
                }
                return response.toString();
            } catch (IOException e) {
                //if there's an error trying to reading from error stream
                try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(connection.getErrorStream()))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String errorLine;
                    while ((errorLine = errorReader.readLine()) != null) {
                        errorResponse.append(errorLine);
                    }
                    return "Error: " + errorResponse.toString();

                } catch (IOException ex) {
                    return "Error reading both response and error";
                }
            }

        }
        private void showErrorAlert(String message){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Login Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }

    }

