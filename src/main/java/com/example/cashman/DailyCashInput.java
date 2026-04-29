package com.example.cashman;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutionException;


public class DailyCashInput extends Application  {
    Stage window;
    TextField keyIdentifierInput, descriptionInput,headerSortInput, dateInput, amountInput;
    TableView<IncomeExp> tableView;
    BorderPane layout;
    TextField entity, costCentre, costCentreName, documentNumber, docHeaderText;

    ComboBox<String> scenarioDropdown = new ComboBox<>();
    ComboBox<String> itemType = new ComboBox<>();
    private String selectedScenario;
    private String selectedItem;


    @Override
    public void start(Stage primaryStage) {
        FirebaseManager.initialize();

        tableView = new TableView<>();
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
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());
        entity = new TextField();
        entity.setMinWidth(50);
        costCentre = new TextField();
        costCentre.setMinWidth(50);
        costCentreName = new TextField();
        costCentreName.setMinWidth(50);
        documentNumber = new TextField();
        documentNumber.setMinWidth(50);
        docHeaderText = new TextField();
        docHeaderText.setPrefWidth(300);
        Label entitylabel = new Label("Entity");
        entitylabel.setStyle("-fx-font-size: 15;-fx-fill: white");
        Label costcenterlable = new Label("Cost Centre");
        costcenterlable.setStyle("-fx-font-size: 15;-fx-fill: white");
        Label cost_centre_namelabel = new Label("Cost Centre Name");
        cost_centre_namelabel.setStyle("-fx-font-size: 15;-fx-fill: white");
        Label documentNumberLabel = new Label("Document Number");
        documentNumberLabel.setStyle("-fx-font-size: 15;-fx-fill: white");
        Label docHeaderLabel = new Label("Doc.Header Text");
        docHeaderLabel.setStyle("-fx-font-size: 15;-fx-fill: white");
        //ComboBox<String>scenarioDropdown = new ComboBox<>();
        scenarioDropdown.getItems().addAll("Actual","Budget ");
        scenarioDropdown.setPromptText("Select Actual or Budget");
        scenarioDropdown.setOnAction(event -> {
            selectedScenario = String.valueOf(scenarioDropdown.getValue());
            if (selectedScenario != null) {
                //IncomeExp incomeExp1 = new IncomeExp();
                //incomeExp1.setScenarioID(selectedScenario);
                System.out.println("Selected Scenario:" + selectedScenario);
                //try {
                    //FirebaseDatabaseOperations.pushDataToFirestore(incomeExp1);
                //} catch (ExecutionException | InterruptedException e) {
                 //   throw new RuntimeException(e);
                //}
            }
        });

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.TOP_LEFT);
        grid.setHgap(10);
        grid.setVgap(30);
        grid.setPadding(new Insets(50, 15, 10, 15));

        grid.add(entitylabel, 0, 0);
        grid.add(entity, 1, 0);
        grid.add(costcenterlable, 2, 0);
        grid.add(costCentre, 3, 0);
        grid.add(cost_centre_namelabel, 4, 0);
        grid.add(costCentreName, 5, 0);
        grid.add(new Label("Posting date"), 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(documentNumberLabel, 2, 1);
        grid.add(documentNumber, 3, 1);
        grid.add(docHeaderLabel, 0, 2);
        grid.add(docHeaderText, 1, 2);
        grid.add(scenarioDropdown,2,2);


        // Create  column
        TableColumn<IncomeExp, String> keyIdentifierColumn = new TableColumn<>("KeyIdentifier");
        keyIdentifierColumn.setMinWidth(100);
        keyIdentifierColumn.setCellValueFactory(new PropertyValueFactory<>("keyIdentifier"));

        TableColumn<IncomeExp, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setMinWidth(200);
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));


        TableColumn<IncomeExp, LocalDate> InputdateColumn = new TableColumn<>("Date Input");
        InputdateColumn.setMinWidth(150);
        InputdateColumn.setCellValueFactory(new PropertyValueFactory<>("dateInput"));

        //Actual column
        TableColumn<IncomeExp, Double> actualColumn = new TableColumn<>("Amount");
        actualColumn.setMinWidth(150);
        actualColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

        //set cell factory for formatting large numbers with Rand sign
        actualColumn.setCellFactory(new Callback<TableColumn<IncomeExp, Double>, TableCell<IncomeExp, Double>>() {
            @Override
            public TableCell<IncomeExp, Double> call(TableColumn<IncomeExp, Double> param) {
                return new TableCell<IncomeExp, Double>() {
                    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en","ZA"));

                    @Override
                    protected void updateItem(Double amount, boolean empty) {
                        super.updateItem(amount, empty);
                        if (empty || amount == null) {
                            setText(null);
                        } else {
                            setText(currencyFormat.format(amount));
                        }
                    }
                };
            }
        });


        //Projected column
        TableColumn<IncomeExp, Integer> headerSortColumn = new TableColumn<>("Item Type");
        headerSortColumn.setMinWidth(150);
        headerSortColumn.setCellValueFactory(new PropertyValueFactory<>("headerSort"));
        //headerSortColumn.setOnEditCommit(event -> {
        //    TablePosition<IncomeExp,Integer> position = event.getTablePosition();
        //    int newScenario = event.getNewValue();
        //    int row = position.getRow();
        //    IncomeExp entry = event.getTableView().getItems().get(row);
        //    entry.setScenarioID(String.valueOf(newScenario));
        //});

        //tableView.setItems(getSampleData());
        tableView.getColumns().addAll(keyIdentifierColumn, descriptionColumn,headerSortColumn, InputdateColumn, actualColumn);
        //tableView.getItems().addAll(new IncomeExp(1), new IncomeExp(2), new IncomeExp(3),
        //        new IncomeExp(4), new IncomeExp(5), new IncomeExp(6), new   IncomeExp(7), new IncomeExp(8),
        //        new IncomeExp(9), new IncomeExp(10), new IncomeExp(11), new IncomeExp(12), new IncomeExp(13),
        //        new IncomeExp(14), new IncomeExp(15)
        //);

        keyIdentifierInput = new TextField();
        keyIdentifierInput.setPromptText("keyIdentifier");
        keyIdentifierInput.setMinWidth(50);

        descriptionInput = new TextField();
        descriptionInput.setPromptText("description");
        descriptionInput.setMinWidth(200);

        dateInput = new TextField();
        dateInput.setPromptText("yyyy-mm-dd");
        dateInput.setMinWidth(100);

        amountInput = new TextField();
        amountInput.setPromptText("amount");
        amountInput.setMinWidth(100);

        itemType.getItems().addAll(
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
        itemType.setPromptText("Select Line item type");
        itemType.setOnAction(event -> {
            selectedItem = itemType.getValue();
            if(selectedItem != null) {
                System.out.println("Selected Scenario:" + selectedItem);
                //System.out.println("Description:" + selectedItem.getDescription());
            }

            //IncomeExp incomeExp1 = new IncomeExp();
            //incomeExp1.setScenarioID(selectedScenario);

            //try {
            //FirebaseDatabaseOperations.pushDataToFirestore(incomeExp1);
            //} catch (ExecutionException | InterruptedException e) {
            //   throw new RuntimeException(e);
            //}
        });



        Button addButton = new Button("Add");
        addButton.setOnAction(e -> {
            try {
                addButtonClicked();
            } catch (ExecutionException | InterruptedException ex) {
                throw new RuntimeException(ex);
            }
        });

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> {
            try {
                deleteButtonClicked();
            } catch (ExecutionException ex) {
                throw new RuntimeException(ex);
            } catch (InterruptedException ex) {
                throw new RuntimeException(ex);
            }
        });

        HBox hBox = new HBox();
        hBox.setPadding(new Insets(50, 50, 50, 50));
        hBox.setSpacing(10);
        hBox.getChildren().addAll(keyIdentifierInput, descriptionInput,itemType, dateInput, amountInput, addButton, deleteButton);

        VBox root = new VBox(); //add the tableview to the box
        root.getChildren().addAll(tableView, hBox);
        root.setSpacing(25);
        layout.setTop(menuBar);
        layout.setCenter(grid);
        layout.setBottom(root);


        Scene scene = new Scene(layout, 1400, 1000);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("Viper.css")).toExternalForm());

        // Create a TableView
        window = primaryStage;
        window.setScene(scene);
        window.setTitle("Daily Cash Input");
        window.show();

    }

    public void addButtonClicked() throws ExecutionException, InterruptedException {
        IncomeExp incomeExp = new IncomeExp();

        incomeExp.setKeyIdentifier(keyIdentifierInput.getText());
        incomeExp.setDescription(descriptionInput.getText());
        incomeExp.setAmount(Double.valueOf(amountInput.getText()));//Check if the amounts that are loaded are correct
        incomeExp.setHeaderSort(selectedItem);
        String userinput = dateInput.getText();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            LocalDate date = LocalDate.parse(userinput,format);
            String dateText = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
            incomeExp.setDateInput(dateText);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        incomeExp.setEntity((entity.getText()));
        incomeExp.setCostCentre(costCentre.getText());
        incomeExp.setCostCentreName(costCentreName.getText());
        incomeExp.setDocumentNumber(documentNumber.getText());
        incomeExp.setDocHeader(docHeaderText.getText());
        incomeExp.setScenarioID(selectedScenario);
        String incomeExpString = FirebaseDatabaseOperations.incomeExpToString(incomeExp);

        tableView.getItems().add(incomeExp);
        //FirebaseDatabaseOperations.getDataFirestore(incomeExp);
        FirebaseDatabaseOperations.pushIncomeExpense(incomeExp);

        // Clear input fields
        keyIdentifierInput.clear();
        descriptionInput.clear();
        dateInput.clear();
        amountInput.clear();
        //projectedInput.clear();
        entity.clear();
        costCentre.clear();
        costCentreName.clear();
        documentNumber.clear();
        docHeaderText.clear();
    }

    public void deleteButtonClicked() throws ExecutionException, InterruptedException {
        ObservableList<IncomeExp> incomeExpsSelected, allIncomeExp;
        allIncomeExp = tableView.getItems();
        incomeExpsSelected = tableView.getSelectionModel().getSelectedItems();

        if(!incomeExpsSelected.isEmpty()) {
            //for(IncomeExp incomeExp : incomeExpsSelected){
            //delete frm firebase
            FirebaseDatabaseOperations.deleteIncomeExpense(incomeExpsSelected.toString());
            //Remove from Tableview
            incomeExpsSelected.forEach(item -> tableView.getItems().remove(item));
            Platform.runLater(() -> tableView.getItems().remove(incomeExpsSelected));

        }else {
            System.out.println("Please select an item to delete");
        }

    }


}