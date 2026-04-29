package com.example.cashman;

import java.time.LocalDate;

public class PredictionResult {
    private final LocalDate date;
    private final double cashFlow;
    private final double expenses;
    private final double revenue;
    private final double confidence;

    public PredictionResult(LocalDate date, double cashFlow,
                            double expenses, double revenue,
                            double confidence) {
        this.date = date;
        this.cashFlow = cashFlow;
        this.expenses = expenses;
        this.revenue = revenue;
        this.confidence = confidence;
    }

    // Getters
    public LocalDate getDate() {
        return date;
    }
    public double getPredictedCashFlow() {
        return cashFlow;
    }
    public double getPredictedExpenses() {
        return expenses;
    }
    public double getPredictedRevenue() {
        return revenue;
    }
    public double getConfidence() {
        return confidence;
    }
}