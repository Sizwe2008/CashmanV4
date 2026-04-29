package com.example.cashman;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.PropertyName;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class FinancialRecords {
    @DocumentId
    private String documentId;
    private LocalDate date;
    private double cashFlow;
    private double expenses;
    private double revenue;
    private Map<String, Double> expenseCategories;
    private Map<String, Double> revenueStreams;

    // Firestore requires a no-arg constructor
    public FinancialRecords() {
        this.expenseCategories = new HashMap<>();
        this.revenueStreams = new HashMap<>();
    }

    public FinancialRecords(LocalDate date, double cashFlow, double expenses, double revenue) {
        this();
        this.date = date;
        this.cashFlow = cashFlow;
        this.expenses = expenses;
        this.revenue = revenue;
    }

    // Document ID
    @PropertyName("documentId")
    public String getDocumentId() {
        return documentId;
    }

    @PropertyName("documentId")
    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    // Date
    @PropertyName("date")
    public LocalDate getDate() {
        return date;
    }

    @PropertyName("date")
    public void setDate(LocalDate date) {
        this.date = date;
    }

    // Cash Flow
    @PropertyName("cashFlow")
    public double getCashFlow() {
        return cashFlow;
    }

    @PropertyName("cashFlow")
    public void setCashFlow(double cashFlow) {
        this.cashFlow = cashFlow;
    }

    // Expenses
    @PropertyName("expenses")
    public double getExpenses() {
        return expenses;
    }

    @PropertyName("expenses")
    public void setExpenses(double expenses) {
        this.expenses = expenses;
    }

    // Revenue
    @PropertyName("revenue")
    public double getRevenue() {
        return revenue;
    }

    @PropertyName("revenue")
    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }

    // Expense Categories
    @PropertyName("expenseCategories")
    public Map<String, Double> getExpenseCategories() {
        return expenseCategories;
    }

    @PropertyName("expenseCategories")
    public void setExpenseCategories(Map<String, Double> expenseCategories) {
        this.expenseCategories = expenseCategories;
    }

    // Revenue Streams
    @PropertyName("revenueStreams")
    public Map<String, Double> getRevenueStreams() {
        return revenueStreams;
    }

    @PropertyName("revenueStreams")
    public void setRevenueStreams(Map<String, Double> revenueStreams) {
        this.revenueStreams = revenueStreams;
    }

    // Utility Methods
    public void addExpenseCategory(String category, double amount) {
        if (expenseCategories == null) {
            expenseCategories = new HashMap<>();
        }
        expenseCategories.put(category, amount);
    }

    public void addRevenueStream(String stream, double amount) {
        if (revenueStreams == null) {
            revenueStreams = new HashMap<>();
        }
        revenueStreams.put(stream, amount);
    }

    public Double getExpenseCategory(String category) {
        return expenseCategories != null ? expenseCategories.get(category) : null;
    }

    public Double getRevenueStream(String stream) {
        return revenueStreams != null ? revenueStreams.get(stream) : null;
    }

    public void removeExpenseCategory(String category) {
        if (expenseCategories != null) {
            expenseCategories.remove(category);
        }
    }

    public void removeRevenueStream(String stream) {
        if (revenueStreams != null) {
            revenueStreams.remove(stream);
        }
    }

    @Override
    public String toString() {
        return "FinancialRecord{" +
                "documentId='" + documentId + '\'' +
                ", date=" + date +
                ", cashFlow=" + cashFlow +
                ", expenses=" + expenses +
                ", revenue=" + revenue +
                ", expenseCategories=" + expenseCategories +
                ", revenueStreams=" + revenueStreams +
                '}';
    }

    // Helper method for Firestore timestamp conversion
    public static LocalDate toLocalDate(com.google.cloud.Timestamp timestamp) {
        return timestamp.toDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    // Helper method to convert to Firestore timestamp
    public static com.google.cloud.Timestamp toTimestamp(LocalDate date) {
        return com.google.cloud.Timestamp.of(java.sql.Date.valueOf(date));
    }
}
