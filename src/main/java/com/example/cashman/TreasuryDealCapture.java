package com.example.cashman;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Date;
import java.sql.*;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.*;

public class TreasuryDealCapture extends Application {

    private final Map<String, TreasuryDealSlip> dealMap = new HashMap<>();
    private Stage primaryStage;
    private MenuBar menuBar;
    private Connection conn;

    @Override
    public void start(Stage primaryStage) throws SQLException {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Treasury Deal Slip");

        menuBar = createMenuBar();



        this.conn = DatabaseConnector.getConnection();

        DatabaseInitializer.initializeDatabase(conn);

        showCaptureScreen();
    }

    private MenuBar createMenuBar() {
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
        menuBar.getMenus().addAll(fileMenu, editMenu, viewMenu, helpMenu);

        return menuBar;

    }
    private void saveToDatabase(TreasuryDealSlip deal) {
        String url = "jdbc:mysql://localhost:3306/treasury_db";
        String user = "root";
        String password = "Phumi@20";

        String sql = "INSERT INTO deal_slips (institution, amount, status, interest_rate, maturity_date, start_date, interest_payment_frequency, linked_bank_account, deal_type, purpose) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            // 1. Insert into deal_slips and get generated deal_id
            int dealId = 0;
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, deal.getCounterparty());

                // Validate amount
                String amountStr = deal.getAmount();
                if (amountStr == null || amountStr.trim().isEmpty()) {
                    showAlert("Validation Error", "Amount is required.");
                    return;
                }
                stmt.setDouble(2, Double.parseDouble(amountStr.trim()));

                stmt.setString(3, deal.getStatus());

                // Validate interest rate
                String interestRateStr = deal.getInterestRate();
                if (interestRateStr == null || interestRateStr.trim().isEmpty()) {
                    showAlert("Validation Error", "Interest rate is required.");
                    return;
                }
                stmt.setDouble(4, Double.parseDouble(interestRateStr.trim()));

                stmt.setDate(5, Date.valueOf(deal.getMaturityDate()));
                stmt.setDate(6, Date.valueOf(deal.getStartDate()));
                stmt.setString(7, deal.getMaturityFrequency());
                stmt.setString(8, deal.getBankAccount());
                stmt.setString(9, deal.getDeal_Type());
                stmt.setString(10, deal.getPurpose());

                stmt.executeUpdate();

                // Get the generated deal_id
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        dealId = rs.getInt(1);
                        System.out.println("Generated deal_id: " + dealId);
                    } else {
                        showAlert("Database Error", "Could not retrieve generated deal ID.");
                        return;
                    }
                }
            }

            // 2. Now insert into borrowings or investments
            String dealType = deal.getDeal_Type();
            if ("Borrowing".equalsIgnoreCase(dealType)) {
                String borrowingSQL = "INSERT INTO borrowings (deal_id, lender, instrument, amount, interestRate, start_date, maturityDate) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement borrowStmt = conn.prepareStatement(borrowingSQL)) {
                    borrowStmt.setInt(1, dealId);
                    borrowStmt.setString(2, deal.getCounterparty());
                    borrowStmt.setString(3, deal.getDeal_Type());
                    borrowStmt.setDouble(4, Double.parseDouble(deal.getAmount()));
                    borrowStmt.setDouble(5, Double.parseDouble(deal.getInterestRate()));
                    borrowStmt.setDate(6, Date.valueOf(deal.getStartDate()));
                    borrowStmt.setDate(7, Date.valueOf(deal.getMaturityDate()));
                    borrowStmt.executeUpdate();
                }
            } else if ("Investment".equalsIgnoreCase(dealType)) {
                String investmentSQL = "INSERT INTO investments (deal_id, institution, instrument, principalAmount, interestRate, start_date, maturityDate) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement investStmt = conn.prepareStatement(investmentSQL)) {
                    investStmt.setInt(1, dealId);
                    investStmt.setString(2, deal.getCounterparty());
                    investStmt.setString(3, deal.getDeal_Type());
                    investStmt.setDouble(4, Double.parseDouble(deal.getAmount()));
                    investStmt.setDouble(5, Double.parseDouble(deal.getInterestRate()));
                    investStmt.setDate(6, Date.valueOf(deal.getStartDate()));
                    investStmt.setDate(7, Date.valueOf(deal.getMaturityDate()));
                    investStmt.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not save deal: " + e.getMessage());
        }
    }
    private List<TreasuryDealSlip> retrieveDeals() {
        List<TreasuryDealSlip> deals = new ArrayList<>();

        String url = "jdbc:mysql://localhost:3306/treasury_db";
        String user = "root";
        String password = "Phumi@20";

        String sql = "SELECT * FROM deal_slips";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                TreasuryDealSlip deal = new TreasuryDealSlip(
                        rs.getString("deal_id"),
                        rs.getString("institution"),
                        rs.getString("amount"),
                        rs.getString("status"),
                        rs.getString("interest_rate"),
                        rs.getString("maturity_date"),
                        rs.getString("start_date"),
                        rs.getString("purpose"),
                        rs.getString("interest_payment_frequency"),
                        rs.getString("linked_bank_account"),
                        rs.getString("deal_Type")
                );
                deals.add(deal);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return deals;
    }

    public void showCaptureScreen() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField dealIdField = new TextField();
        TextField institutionField = new TextField();
        TextField principalAmountField = new TextField();
        TextField interestRateField = new TextField();
        DatePicker startDatePicker = new DatePicker();
        DatePicker maturityDatePicker = new DatePicker();
        TextField purposeField = new TextField();
        //TextField maturityFrequencyCombo = new ComboBox<>(FXCollections.observableArrayList("Monthly", "Quarterly", "6 months", "Year")).getEditor();
        TextField bankAccountField = new TextField();
        TextField deal_TypeField = new TextField();

        grid.add(new Label("DealID:"), 0, 0);
        grid.add(dealIdField, 1, 0);

        grid.add(new Label("Institution:"), 0, 1);
        grid.add(institutionField, 1, 1);

        grid.add(new Label("Principal Amount:"), 0, 2);
        grid.add(principalAmountField, 1, 2);

        grid.add(new Label("Interest Rate (%):"), 0, 3);
        grid.add(interestRateField, 1, 3);

        grid.add(new Label("Start Date:"), 0, 4);
        grid.add(startDatePicker, 1, 4);

        grid.add(new Label("Maturity Date:"), 0, 5);
        grid.add(maturityDatePicker, 1, 5);

        grid.add(new Label("Purpose:"), 0, 6);
        grid.add(purposeField, 1, 6);

        ComboBox<String> maturityFrequencyCombo = new ComboBox<>(
                FXCollections.observableArrayList("Monthly", "Quarterly", "6 months", "Year")
        );
        grid.add(new Label("Maturity Frequency:"), 0, 7);
        grid.add(maturityFrequencyCombo, 1, 7);

        grid.add(new Label("Bank Account:"), 0, 8);
        grid.add(bankAccountField, 1, 8);

        grid.add(new Label("Deal Type:"), 0, 9);
        grid.add(deal_TypeField, 1, 9);

        Button captureButton = new Button("Capture Deal Slip");
        captureButton.setMaxWidth(Double.MAX_VALUE);
        Button goToEditButton = new Button("Go to Edit Screen");
        goToEditButton.setMaxWidth(Double.MAX_VALUE);
        Button viewAllButton = new Button("View All Deals");
        viewAllButton.setMaxWidth(Double.MAX_VALUE);
        Button goToBorrowingDealSlipView =  new Button("Borrowings");
        goToBorrowingDealSlipView.setMaxWidth(Double.MAX_VALUE);
        Button goToInvestmentDealSlipView =  new Button("Investment");
        goToInvestmentDealSlipView.setMaxWidth(Double.MAX_VALUE);
        Button viewInvestementButton = new Button("View All Investments");
        viewInvestementButton.setMaxWidth(Double.MAX_VALUE);
        Button viewBorrowingsButton = new Button("View All Borrowings");
        viewBorrowingsButton.setMaxWidth(Double.MAX_VALUE);

        HBox buttons = new HBox(10, captureButton, goToEditButton, viewAllButton,goToBorrowingDealSlipView, goToInvestmentDealSlipView,viewBorrowingsButton,viewInvestementButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(menuBar,new Label("Capture a Deal Slip"), grid, buttons);

        Scene scene = new Scene(layout, 1400, 1000);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();

        captureButton.setOnAction(e -> captureDeal(dealIdField,institutionField,principalAmountField,interestRateField,
                startDatePicker,maturityDatePicker,purposeField,bankAccountField ,maturityFrequencyCombo,deal_TypeField
        ));

        goToEditButton.setOnAction(e -> showEditScreen());
        viewAllButton.setOnAction(e -> showViewAllDealsScreen(conn));
        goToBorrowingDealSlipView.setOnAction(e -> showBorrowingDealSlipView());
        goToInvestmentDealSlipView.setOnAction(e -> showInvestmentDealSlipView());
        viewInvestementButton.setOnAction(e -> showViewAllinvestmentScreen(conn));
        viewBorrowingsButton.setOnAction(e -> showAllBorrowingsScreen(conn));


    }




        private void captureDeal (TextField dealIDField,
                                  TextField institutionField,
                                  TextField principalAmountField,
                                  TextField interestRateField,
                                  DatePicker maturityDateField,
                                  DatePicker startDatePicker,
                                  TextField purposeField,
                                  TextField bankAccountField,
                                  ComboBox<String> maturityFrequencyCombo,
                                  TextField deal_TypeField){

            String dealID = dealIDField.getText();
            String counterparty = institutionField.getText();
            String amount = principalAmountField.getText();
            String interestRate = interestRateField.getText();
            String purpose = purposeField.getText();
            String maturityDate = String.valueOf(maturityDateField.getValue());
            String startDate = String.valueOf(startDatePicker.getValue());
            String maturityFrequency = maturityFrequencyCombo.getValue();
            String bankAccount = bankAccountField.getText();
            String deal_Type = deal_TypeField.getText();

            TreasuryDealSlip deal = new TreasuryDealSlip(
                    dealID,
                    counterparty,
                    amount,
                    "Not Approved", // status
                    interestRate,
                    maturityDate,
                    startDate,
                    purpose,
                    maturityFrequency,
                    bankAccount,
                    deal_Type
            );
            saveToDatabase(deal);

            clearFields(dealIDField, institutionField, principalAmountField, interestRateField, maturityDateField, startDatePicker, purposeField, bankAccountField, maturityFrequencyCombo,deal_TypeField);
            showAlert("Deal Captured", "Deal ID " + dealID + " has been captured.");
        }


    public void showEditScreen() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField dealIdField = new TextField();
        TextField institutionField = new TextField();
        TextField principalAmountField = new TextField();
        TextField interestRateField = new TextField();
        DatePicker startDatePicker = new DatePicker();
        DatePicker maturityDatePicker = new DatePicker();
        TextField purposeField = new TextField();
        TextField maturityFrequencyCombo = new TextField();
        TextField bankAccountField = new TextField();
        TextField deal_TypeField = new TextField();

        grid.add(new Label("DealID:"), 0, 0);
        grid.add(dealIdField, 1, 0);

        grid.add(new Label("Institution:"), 0, 1);
        grid.add(institutionField, 1, 1);

        grid.add(new Label("Principal Amount:"), 0, 2);
        grid.add(principalAmountField, 1, 2);

        grid.add(new Label("Interest Rate (%):"), 0, 3);
        grid.add(interestRateField, 1, 3);

        grid.add(new Label("Start Date:"), 0, 4);
        grid.add(startDatePicker, 1, 4);

        grid.add(new Label("Maturity Date:"), 0, 5);
        grid.add(maturityDatePicker, 1, 5);

        grid.add(new Label("Purpose:"), 0, 6);
        grid.add(purposeField, 1, 6);

        //ComboBox<String> maturityFrequencyCombo = new ComboBox<>(
        //        FXCollections.observableArrayList("Monthly", "Quarterly", "6 months", "Year")
        //);
        grid.add(new Label("Maturity Frequency:"), 0, 7);
        grid.add(maturityFrequencyCombo, 1, 7);

        grid.add(new Label("Bank Account:"), 0, 8);
        grid.add(bankAccountField, 1, 8);

        grid.add(new Label("Deal Type:"), 0, 9);
        grid.add(deal_TypeField, 1, 9);



        Button loadButton = new Button("Load Deal");
        loadButton.setMaxWidth(Double.MAX_VALUE);
        Button approveButton = new Button("Approve Deal");
        approveButton.setMaxWidth(Double.MAX_VALUE);
        Button rejectButton = new Button("Reject Deal");
        rejectButton.setMaxWidth(Double.MAX_VALUE);
        Button goToCaptureButton = new Button("Go to Capture Screen");
        goToCaptureButton.setMaxWidth(Double.MAX_VALUE);
        Button viewAllButton = new Button("View All Deals");
        viewAllButton.setMaxWidth(Double.MAX_VALUE);


        HBox buttons = new HBox(10, loadButton,approveButton, rejectButton, goToCaptureButton, viewAllButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(menuBar,new Label("Edit a Deal Slip"), grid, buttons);

        Scene scene = new Scene(layout, 1400, 1000);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();

        loadButton.setOnAction(e -> loadDeal(dealIdField,institutionField,principalAmountField,interestRateField,
                startDatePicker,maturityDatePicker,purposeField,bankAccountField ,maturityFrequencyCombo,deal_TypeField));//startDatePicker,maturityDatePicker,purposeField,bankAccountField));
        approveButton.setOnAction(e -> approveDeal(dealIdField));
        rejectButton.setOnAction(e -> rejectDeal(dealIdField));
        goToCaptureButton.setOnAction(e -> showCaptureScreen());
        viewAllButton.setOnAction(e -> showViewAllDealsScreen(conn));

    }
    private void showAllBorrowingsScreen(Connection conn) {
        BorderPane layout = new BorderPane();
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        TableView<TreasuryDealSlip> tableView = new TableView<>();

        TableColumn<TreasuryDealSlip, String> dealIdColumn = new TableColumn<>("Deal ID");
        dealIdColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> lenderColumn = new TableColumn<>("Lender");
        lenderColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> instrumentColumn = new TableColumn<>("Instrument");
        instrumentColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> amountColumn = new TableColumn<>("Principal Amount");
        amountColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> rateColumn = new TableColumn<>("Interest Rate");
        rateColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> startDateColumn = new TableColumn<>("Start Date");
        startDateColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> maturityColumn = new TableColumn<>("Matury Date");
        maturityColumn.setPrefWidth(200);

        dealIdColumn.setCellValueFactory(cellData -> cellData.getValue().dealIDProperty());
        lenderColumn.setCellValueFactory(cellData -> cellData.getValue().counterpartyProperty());
        instrumentColumn.setCellValueFactory(cellData -> cellData.getValue().dealTypeProperty());
        amountColumn.setCellValueFactory(cellData -> cellData.getValue().amountProperty());
        rateColumn.setCellValueFactory(cellData -> cellData.getValue().interestRateProperty());
        startDateColumn.setCellValueFactory(cellData -> cellData.getValue().startDateProperty());
        maturityColumn.setCellValueFactory(cellData -> cellData.getValue().maturityDateProperty());

        tableView.getColumns().addAll(dealIdColumn, lenderColumn, instrumentColumn, amountColumn, rateColumn,startDateColumn,maturityColumn);

        ObservableList<TreasuryDealSlip> borrowingsList = FXCollections.observableArrayList();
        String query = "SELECT * FROM borrowings";


        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                TreasuryDealSlip b = new TreasuryDealSlip();
                b.setDealID(rs.getString("deal_id"));
                b.setCounterparty(rs.getString("lender"));
                b.setDeal_Type(rs.getString("instrument"));
                b.setAmount(rs.getBigDecimal("amount").toString());
                b.setInterestRate(rs.getBigDecimal("interestRate").toString());
                b.setStartDate(rs.getString("start_date"));
                b.setMaturityDate(rs.getString("maturityDate"));

                System.out.println("Loaded deal: " + b.getDealID() + " - " + b.getCounterparty());


                borrowingsList.add(b);

            }

        } catch (SQLException e) {
            System.err.println("❌ Error retrieving borrowings.");
            e.printStackTrace();
        }

        tableView.setItems(borrowingsList);

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> showCaptureScreen());

        //Button showAllBorrowingsButton = new Button("Show all borrowings");
        //showAllBorrowingsButton.setMaxWidth(Double.MAX_VALUE);
        //showAllBorrowingsButton.setOnAction(e -> showAllBorrowingsScreen(conn));


        content.getChildren().addAll(new Label("💸 All Borrowings"), tableView, backButton);
        layout.setTop(menuBar);
        layout.setCenter(content);

        Scene scene = new Scene(layout, 1400, 1000);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showViewAllDealsScreen(Connection conn) {
        BorderPane layout = new BorderPane();
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        TableView<TreasuryDealSlip> tableView = new TableView<>();

        // Define table columns
        TableColumn<TreasuryDealSlip, String> idColumn = new TableColumn<>("Deal ID");
        idColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> counterpartyColumn = new TableColumn<>("Institution");
        counterpartyColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> amountColumn = new TableColumn<>("Principal Amount");
        amountColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> startDateColumn = new TableColumn<>("Start Date");
        startDateColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> maturityColumn = new TableColumn<>("Matury Date");
        maturityColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> dealTypeColumn = new TableColumn<>("Deal Type");
        dealTypeColumn.setPrefWidth(200);

        // Bind properties
        idColumn.setCellValueFactory(cellData -> cellData.getValue().dealIDProperty());
        counterpartyColumn.setCellValueFactory(cellData -> cellData.getValue().counterpartyProperty());
        amountColumn.setCellValueFactory(cellData -> cellData.getValue().amountProperty());
        statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        startDateColumn.setCellValueFactory(cellData -> cellData.getValue().startDateProperty());
        maturityColumn.setCellValueFactory(cellData -> cellData.getValue().maturityDateProperty());
        dealTypeColumn.setCellValueFactory(cellData -> cellData.getValue().dealTypeProperty());


        // Add columns to table
        tableView.getColumns().addAll(idColumn, counterpartyColumn, amountColumn, statusColumn,startDateColumn,maturityColumn,dealTypeColumn);

        // 🔁 Load data from DB
        ObservableList<TreasuryDealSlip> dealList = FXCollections.observableArrayList();

        String queryAll = "SELECT * FROM deal_slips WHERE deal_type NOT IN ('Borrowing', 'Investment')";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(queryAll)) {
            while (rs.next()) {
                TreasuryDealSlip deal = new TreasuryDealSlip(
                        rs.getString("deal_id"),
                        rs.getString("institution"),
                        rs.getBigDecimal("amount").toString(), // assuming amountProperty is StringProperty
                        rs.getString("status"),
                        rs.getString("interest_rate"),
                        rs.getString("maturity_date"),
                        rs.getString("start_date"),
                        rs.getString("purpose"),
                        rs.getString("interest_payment_frequency"),
                        rs.getString("linked_bank_account"),
                        rs.getString("deal_Type")

                );
                dealList.add(deal);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving deals.");
            e.printStackTrace();
        }

        // Set items to table
        tableView.setItems(dealList);

        // Back button
        Button backButton = new Button("Back to Main Screen");
        backButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setOnAction(e -> showCaptureScreen());

        // Layout and scene
        content.getChildren().addAll(new Label("📋 All Deal Slips"), tableView, backButton);
        layout.setTop(menuBar);
        layout.setCenter(content);

        Scene scene = new Scene(layout, 1400, 1000);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }



    private void showViewAllinvestmentScreen(Connection conn) {
        BorderPane layout = new BorderPane();
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        TableView<TreasuryDealSlip> tableView = new TableView<>();

        TableColumn<TreasuryDealSlip, String> dealIdColumn = new TableColumn<>("Deal ID");
        dealIdColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> lenderColumn = new TableColumn<>("Institution");
        lenderColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> instrumentColumn = new TableColumn<>("Instrument");
        instrumentColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> amountColumn = new TableColumn<>("Principal Amount");
        amountColumn.setPrefWidth(200);
        TableColumn<TreasuryDealSlip, String> rateColumn = new TableColumn<>("Interest Rate");
        rateColumn.setPrefWidth(200);

        dealIdColumn.setCellValueFactory(cellData -> cellData.getValue().dealIDProperty());
        lenderColumn.setCellValueFactory(cellData -> cellData.getValue().counterpartyProperty());
        instrumentColumn.setCellValueFactory(cellData -> cellData.getValue().dealTypeProperty());
        amountColumn.setCellValueFactory(cellData -> cellData.getValue().amountProperty());
        rateColumn.setCellValueFactory(cellData -> cellData.getValue().interestRateProperty());

        tableView.getColumns().addAll(dealIdColumn, lenderColumn, instrumentColumn, amountColumn, rateColumn);

        ObservableList<TreasuryDealSlip> borrowingsList = FXCollections.observableArrayList();
        String query = "SELECT * FROM investments";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                TreasuryDealSlip b = new TreasuryDealSlip(
                        rs.getString("deal_id"),
                        rs.getString("institution"),
                        rs.getBigDecimal("amount").toString(), // assuming amountProperty is StringProperty
                        rs.getString("status"),
                        rs.getString("interest_rate"),
                        rs.getString("maturity_date"),
                        rs.getString("start_date"),
                        rs.getString("purpose"),
                        rs.getString("interest_payment_frequency"),
                        rs.getString("linked_bank_account"),
                        rs.getString("deal_Type")
                );
                borrowingsList.add(b);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving investment.");
            e.printStackTrace();
        }

        tableView.setItems(borrowingsList);

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> showCaptureScreen());

        Button showAllInvestmentButton = new Button("Show all Investments");
        showAllInvestmentButton.setMaxWidth(Double.MAX_VALUE);
        showAllInvestmentButton.setOnAction(e -> showViewAllinvestmentScreen(conn));


        content.getChildren().addAll(new Label("💸 All Investments"), tableView, backButton,showAllInvestmentButton);
        layout.setTop(menuBar);
        layout.setCenter(content);

        Scene scene = new Scene(layout, 1400, 1000);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }



    private void loadDeal (TextField dealIDField, TextField institutionField, TextField principalAmountField, TextField
        interestRateField, DatePicker maturityDateField, DatePicker startDatePickerField, TextField purposeField, TextField bankAccountField,
                               TextField maturityFrequencyCombo, TextField deal_TypeField){
            String dealID = dealIDField.getText();
            List<TreasuryDealSlip> deals = retrieveDeals();

            TreasuryDealSlip foundDeal = null;
            for (TreasuryDealSlip deal : deals) {
                if (deal.getDealID().equals(dealID)) {
                    foundDeal = deal;
                    break;
                }
            }

            if (foundDeal != null) {
                institutionField.setText(foundDeal.getCounterparty());
                principalAmountField.setText(foundDeal.getAmount());
                interestRateField.setText(foundDeal.getInterestRate());
                maturityDateField.setValue(LocalDate.ofEpochDay(foundDeal.getStartDate().toEpochDay()));
                startDatePickerField.setValue(LocalDate.ofEpochDay(foundDeal.getStartDate().toEpochDay()));
                purposeField.setText(foundDeal.getPurpose());
                maturityDateField.setValue(LocalDate.ofEpochDay(foundDeal.getMaturityDate().toEpochDay()));
                bankAccountField.setText(foundDeal.getBankAccount());
                deal_TypeField.setText(foundDeal.getDeal_Type());

            } else {
                showAlert("Error", "No deal found for Deal ID: " + dealID);
            }
        }

        private void approveDeal (TextField dealIDField){
            String dealID = dealIDField.getText();
            TreasuryDealSlip deal = dealMap.get(dealID);

            if (deal != null) {
                deal.setStatus("Approved");
                showAlert("Deal Approved", "Deal ID " + dealID + " has been approved.");
            } else {
                showAlert("Error", "No deal found to approve for Deal ID: " + dealID);
            }
        }

        private void rejectDeal (TextField dealIDField){
            String dealID = dealIDField.getText();
            TreasuryDealSlip deal = dealMap.get(dealID);

            if (deal != null) {
                deal.setStatus("Rejected");
                showAlert("Deal Rejected", "Deal ID " + dealID + " has been rejected.");
            } else {
                showAlert("Error", "No deal found to reject for Deal ID: " + dealID);
            }
        }

        private void clearFields (Control... controls){
            for (Control control : controls) {
                if (control instanceof TextField) {
                    ((TextField) control).clear();
                } else if (control instanceof DatePicker) {
                ((DatePicker) control).setValue(null);
            } else if (control instanceof ComboBox) {
                    ((ComboBox<?>) control).getSelectionModel().clearSelection();
                }

            }
        }

        private void showAlert (String title, String content){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        }
        public void showBorrowingDealSlipView() {
            GridPane grid = new GridPane();
            grid.setPadding(new Insets(20));
            grid.setHgap(10);
            grid.setVgap(10);

            TextField dealIdField = new TextField();
            TextField institutionField = new TextField();
            TextField principalAmountField = new TextField();
            TextField interestRateField = new TextField();
            DatePicker startDatePicker = new DatePicker();
            DatePicker maturityDatePicker = new DatePicker();
            TextField purposeField = new TextField();
            //ComboBox<String> maturityFrequencyCombo = new ComboBox<>();
            TextField bankAccountField = new TextField();
            TextField deal_TypeField = new TextField();


            grid.add(new Label("Deal ID:"), 0, 0);
            grid.add(deal_TypeField, 1, 0);

            grid.add(new Label("Institution:"), 0, 1);
            grid.add(institutionField, 1, 1);

            grid.add(new Label("Principal Amount:"), 0, 2);
            grid.add(principalAmountField, 1, 2);

            grid.add(new Label("Interest Rate (%):"), 0, 3);
            grid.add(interestRateField, 1, 3);

            grid.add(new Label("Start Date:"), 0, 4);
            grid.add(startDatePicker, 1, 4);

            grid.add(new Label("Maturity Date:"), 0, 5);
            grid.add(maturityDatePicker, 1, 5);

            grid.add(new Label("Purpose:"), 0, 6);
            grid.add(purposeField, 1, 6);

            ComboBox<String> maturityFrequencyCombo = new ComboBox<>(
                    FXCollections.observableArrayList("Monthly", "Quarterly", "6 months", "Year")
            );
            grid.add(new Label("Maturity Frequency:"), 0, 7);
            grid.add(maturityFrequencyCombo, 1, 7);

            grid.add(new Label("Bank Account:"), 0, 8);
            grid.add(bankAccountField, 1, 8);

            grid.add(new Label("Upload Loan Agreement:"), 0, 9);
            grid.add(new Button("Upload"), 1, 9);

            Button backButton = new Button("Back to Main Screen");
            backButton.setMaxWidth(Double.MAX_VALUE);
            Button viewBorrowingsButton = new Button("View All Borrowings");
            viewBorrowingsButton.setMaxWidth(Double.MAX_VALUE);
            Button saveButton = new Button("Save");
            saveButton.setMaxWidth(Double.MAX_VALUE);


            HBox buttons = new HBox(10, new Button("Submit for Approval"), new Button("Print"), backButton,viewBorrowingsButton,saveButton);
            buttons.setAlignment(Pos.CENTER_RIGHT);

            VBox layout = new VBox(10);
            layout.setPadding(new Insets(15));
            layout.getChildren().addAll(menuBar,new Label("Borrowings Deal Slip"), grid, buttons);

            Scene scene = new Scene(layout, 1400, 1000);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.show();

            backButton.setOnAction(e -> showCaptureScreen());
            viewBorrowingsButton.setOnAction(e -> showAllBorrowingsScreen(conn));
            saveButton.setOnAction(e -> captureDeal(dealIdField,institutionField,principalAmountField,interestRateField,
                    startDatePicker,maturityDatePicker,purposeField,bankAccountField ,maturityFrequencyCombo,deal_TypeField
            ));

        }
    public void showInvestmentDealSlipView() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Deal ID:"), 0, 0);
        grid.add(new TextField(), 1, 0);

        grid.add(new Label("Institution:"), 0, 1);
        grid.add(new TextField(), 1, 1);

        grid.add(new Label("Principal Amount:"), 0, 2);
        grid.add(new TextField(), 1, 2);

        grid.add(new Label("Interest Rate (%):"), 0, 3);
        grid.add(new TextField(), 1, 3);

        grid.add(new Label("Start Date:"), 0, 4);
        grid.add(new DatePicker(), 1, 4);

        grid.add(new Label("Maturity Date:"), 0, 5);
        grid.add(new DatePicker(), 1, 5);

        grid.add(new Label("Purpose:"), 0, 6);
        grid.add(new TextField(), 1, 6);

        grid.add(new Label("Maturity Frequency:"), 0, 7);
        grid.add(new ComboBox<>(FXCollections.observableArrayList("Monthly", "Quarterly","Half Year","Year")), 1, 7);

        grid.add(new Label("Bank Account:"), 0, 8);
        grid.add(new TextField(), 1, 8);

        grid.add(new Label("Upload Investment Agreement:"), 0, 9);
        grid.add(new Button("Upload"), 1, 9);

        Button backButton = new Button("Back to Main Screen");
        backButton.setMaxWidth(Double.MAX_VALUE);
        Button viewInvestmentButton = new Button("View All Investment");
        viewInvestmentButton.setMaxWidth(Double.MAX_VALUE);


        HBox buttons = new HBox(10, new Button("Save"), new Button("Submit for Approval"), new Button("Print"), backButton, viewInvestmentButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(menuBar,new Label("Investment Deal Slip"), grid, buttons);

        Scene scene = new Scene(layout, 1400, 1000);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();

        backButton.setOnAction(e -> showCaptureScreen());
        viewInvestmentButton.setOnAction(e -> showViewAllinvestmentScreen(conn));

    }
}




