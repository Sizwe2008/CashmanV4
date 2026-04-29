package com.example.cashman;

import com.google.api.core.ApiFuture;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class IncomeStatementTemplate extends Application {
    private TableView<IncomeExp> tableView;

    private final List<String> descriptions = Arrays.asList(
            "1 - Opening Balance",
            "2 - Non Sweeping",
            "4 - Revenue",
            "5 - Other Revenue",
            "6 - Grants",
            "7 - Long Term Funding",
            "9 - Loans",
            "10 - Salaries",
            "11 - General Expenses",
            "12 - Core",
            "13 - Bulk Purchase(Electricity)",
            "14 - Bulk Purchase(Water)",
            "15 - Contracted Service",
            "16 - Capex",
            "17 - Vat",
            "20 - Projected closing balance incl non-sweeping",
            "21 - Projected closing balance excl non-sweeping"
    );

    @Override
    public void start(Stage primaryStage) {
        tableView = new TableView<>();
        tableView.setPrefWidth(800);
        tableView.setPrefHeight(600);

        TableColumn<IncomeExp, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));

        for (int i = 1; i <= 12; i++) {
            final int month = i;
            TableColumn<IncomeExp, String> dateColumn = new TableColumn<>(String.format("Date %d", month));
            dateColumn.setCellValueFactory(data -> {
                LocalDate date = LocalDate.parse(data.getValue().getDateInput());
                return new SimpleStringProperty(date != null ? date.toString() : "");
            });

            TableColumn<IncomeExp, Number> amountColumn = new TableColumn<>(String.format("Amount %d", month));
            amountColumn.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getAmount()));

            descriptionColumn.getColumns().addAll(dateColumn, amountColumn);
        }

        tableView.getColumns().add(descriptionColumn);

        fetchFirestoreData(); // Fetch data from Firestore and populate TableView

        VBox root = new VBox(tableView);
        Scene scene = new Scene(root, 1000, 800);

        primaryStage.setTitle("Income Statement");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    public  static void initialize() {
        try {
            FileInputStream serviceAccount =
                    new FileInputStream("serviceAccount.json");

            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    //.setDatabaseUrl("https://cashman-7df41-default-rtdb.firebaseio.com")
                    .build();

            FirebaseApp.initializeApp(options);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }
    private void fetchFirestoreData() {
        Firestore db = FirestoreClient.getFirestore();
        CollectionReference incomeExpRef = db.collection("incomeExp"); // Replace "incomeExp" with your collection name

        try {
            ApiFuture<QuerySnapshot> future = incomeExpRef.get(); // Use QuerySnapshot
            QuerySnapshot querySnapshot = future.get();

            List<QueryDocumentSnapshot> documents = querySnapshot.getDocuments();

            ObservableList<IncomeExp> incomeExpList = FXCollections.observableArrayList();

            for (DocumentSnapshot document : documents) {
                IncomeExp incomeExp = document.toObject(IncomeExp.class);
                int index = (int) (Math.random() * descriptions.size());
                incomeExp.setDescription(descriptions.get(index));
                incomeExpList.add(incomeExp);
            }

            tableView.setItems(incomeExpList);

        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}