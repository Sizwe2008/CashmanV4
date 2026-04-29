package com.example.cashman;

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


public class SignupPage extends Application {
    private TextField nameTextField, surnameTextField, emailTextField;
    private PasswordField passwordField;

    @Override
    public void start(Stage primaryStage) {
        //create the signup form layout using a GridPane
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        // Create form fields
        Label nameLabel = new Label("Name:");
        nameTextField = new TextField();

        Label surnameLabel = new Label("Surname:");
        surnameTextField = new TextField();

        Label usernameLabel = new Label("Username:");
        emailTextField = new TextField();

        Label passwordLabel = new Label("Password:");
        passwordField = new PasswordField();

        // Add form fields to the grid
        grid.add(nameLabel, 0, 0);
        grid.add(nameTextField, 1, 0);
        grid.add(surnameLabel, 0, 1);
        grid.add(surnameTextField, 1, 1);
        grid.add(usernameLabel, 0, 2);
        grid.add(emailTextField, 1, 2);
        grid.add(passwordLabel, 0, 3);
        grid.add(passwordField, 1, 3);

        //Create a signup button
        Button signupButton = new Button("Sign Up");
        // Create a back button
        Button backButton = new Button("Back");

        HBox hBox = new HBox(10);
        hBox.setAlignment(Pos.BOTTOM_CENTER);
        hBox.getChildren().addAll(signupButton, backButton);
        grid.add(hBox, 1, 4);

        // Create a scene and set it in the stage
        Scene scene = new Scene(grid, 1400, 800);
        primaryStage.setScene(scene);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Styles.css")).toExternalForm());

        // Set the stage title
        primaryStage.setTitle("Sign Up");

        // Show the stage
        primaryStage.show();

        // Handle signup button click (e.g., perform user registration)
        signupButton.setOnAction(event -> {
            try {
                registerNewUser();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            //Display a registration successful pop message
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(null);
            alert.setContentText("You have successfully registered");

            //show the alert and wait for the user to close
            alert.showAndWait();

            // Navigate to the login page
            LoginPage loginPage = new LoginPage();
            loginPage.start(primaryStage);



        });


        // Handle back button click
        backButton.setOnAction(event -> {
            // Navigate back to the homepage
            WelcomePage welcomePage = new WelcomePage();
            welcomePage.start(primaryStage);
        });
    }
    private void registerNewUser() throws IOException {
        String name = nameTextField.getText();
        String surname = surnameTextField.getText();
        String email = emailTextField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Invalid email", "Invalid password");
            return;
        }
        //Firebase authentication REST API for creating a new user
        String firebaseUrl = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=AIzaSyAyeqiJjeT5y5HhnoEAWKIxc8vMJtCDnCI";

        //JSON payload for user registration
        String payload = "{\"email\": \"" + email + "\" , \"password\": \"" + password + "\", \"returnSecureToken\": true}";

        HttpURLConnection connection = null;
        try {
            //Make a post request to Firebase REST API
            URL url = new URL(firebaseUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            //Write payload to the request body
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = payload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            //Read the response from the server
            try (Scanner scanner = new Scanner(connection.getInputStream())) {
                String response = scanner.useDelimiter("\\A").next();
                System.out.println(response);
            }
            //Close the connection
            connection.disconnect();

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error: " + readResponse(connection));
        }
    }
    private void showAlert(String message, String title) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText("You have successfully registered");
        alert.showAndWait();
    }
    private String readResponse(HttpURLConnection connection) throws IOException {
       try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
           StringBuilder response = new StringBuilder();
           String line;
           while ((line = reader.readLine()) != null) {

               response.append(line);
           }
           return response.toString();
       }catch (IOException e) {
           //if there's an error trying to reading from error stream
           try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(connection.getErrorStream()))) {
               StringBuilder errorResponse = new StringBuilder();
               String errorLine;
               while ((errorLine = errorReader.readLine()) != null) {
                   errorResponse.append(errorLine);
               }
               return "Error: " + errorResponse.toString();

           }catch (IOException ex) {
               return "Error reading both response and error";
           }
       }
    }
}