package com.example.cashman;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class WeeklyReportItem extends Application {
    private final SimpleStringProperty description;
    private final LocalDate date;
    private final String keyIdentifier;
    private final double actuals;
    private final double projected;


    public WeeklyReportItem(String description, LocalDate date, double actuals, double  projected, String keyIdentifier) {
        this.description = new SimpleStringProperty(description);
        this.date = date;
        this.actuals = actuals;
        this.projected = projected;
        this.keyIdentifier = keyIdentifier;
    }

    public String getDescription() {
        return description.get();
    }

    public LocalDate getDate() {
        return date;
    }

    public double getActuals() {
        return actuals;
    }

    public double getProjected() {
        return projected;
    }

    public String getProperty(String propertyName) {
        return propertyName;
    }
    public  String getKeyIdentifier() {
        return keyIdentifier;
    }


    public static WeeklyReportItem merge(WeeklyReportItem item1, WeeklyReportItem item2) {
        // Create a new WeeklyReportItem with merged values
        WeeklyReportItem mergedItem = new WeeklyReportItem(
                        item1.getKeyIdentifier(),
                item1.getDate(),
                        item1.getActuals() + item2.getActuals(),
                        item1.getProjected() + item2.getProjected(),
                item1.getDescription() // You can decide how to handle the date
                );


        // You can add more merging logic here as needed

        return mergedItem;
    }

    private void setProjected(double v) {
    }

    private void setActuals(double v) {
    }


    private String calculateWeekFromDate(LocalDate date) {
        return null;
    }
    // Define a method to aggregate weekly data
    DailyCashDataService.DataCallback callback = new DailyCashDataService.DataCallback() {


        @Override
        public void onDataFetched(List<IncomeExp> data) {

            // Aggregation Logic
            Map<String, Map<String, WeeklyReportItem>> weeklyReportData = new HashMap<>();

            // Data collection


            for (IncomeExp dailyInput : data) {
                String keyIdentifier = dailyInput.getKeyIdentifier();
                if (keyIdentifier != null) {
                    String descriptionItem = dailyInput.getDescription();
                    //LocalDate date = dailyInput.getDate();

                    // Calculate the week based on the date (you may need to adjust this logic)
                    String week = calculateWeekFromDate(date);

                  //  double actuals = dailyInput.getActuals();
                  //  double projections = dailyInput.getProjections();

                    // Update the weekly report data
                  //  weeklyReportData
                 //           .computeIfAbsent(week, k -> new HashMap<>())
                //            .merge(descriptionItem, new WeeklyReportItem(keyIdentifier, date, actuals, projections, descriptionItem), WeeklyReportItem::merge);
                }
            }
            DailyCashDataService.fetchDataFromDailyInput(callback);

        }

        @Override
        public void onError(String errorMessage) {

        }
    };

    @Override
    public void start(Stage stage) throws Exception {

    }
}
