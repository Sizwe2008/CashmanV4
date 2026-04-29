package com.example.cashman;

import java.time.LocalDate;
import java.util.*;

public class PredictionModel {
    // Simple linear regression for demonstration
    // Replace with your actual model later
    private double slope;
    private double intercept;

    public PredictionModel(double slope, double intercept) {
        this.slope = slope;
        this.intercept = intercept;
    }

    /**
     * Train model with historical data
     * @param dates List of dates
     * @param values Corresponding cash flow values
     */
    public void train(List<LocalDate> dates, List<Double> values) {
        // Simplified training - replace with actual ML logic
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        int n = dates.size();

        for (int i = 0; i < n; i++) {
            double x = dates.get(i).toEpochDay();
            double y = values.get(i);
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXX += x * x;
        }

        this.slope = (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
        this.intercept = (sumY - slope * sumX) / n;
    }

    /**
     * Predict future values
     * @param startDate Starting date for predictions
     * @param periods Number of periods to predict
     * @return Map of dates to predicted values
     */
    public Map<LocalDate, Double> predict(LocalDate startDate, int periods) {
        Map<LocalDate, Double> predictions = new LinkedHashMap<>();
        for (int i = 0; i < periods; i++) {
            LocalDate date = startDate.plusMonths(i);
            double x = date.toEpochDay();
            double y = slope * x + intercept;
            predictions.put(date, y);
        }
        return predictions;
    }

    // Getters for model parameters
    public double getSlope() { return slope; }
    public double getIntercept() { return intercept; }
}