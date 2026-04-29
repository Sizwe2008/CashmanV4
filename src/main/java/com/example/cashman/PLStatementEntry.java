package com.example.cashman;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class PLStatementEntry {
    private final StringProperty category;
    private final DoubleProperty income;
    private final DoubleProperty expense;

    public PLStatementEntry(String category, double income, double expense) {
        this.category = new SimpleStringProperty(category);
        this.income = new SimpleDoubleProperty(income);
        this.expense = new SimpleDoubleProperty(expense);
    }

    public String getCategory() {
        return category.get();
    }

    public StringProperty categoryProperty() {
        return category;
    }

    public void setCategory(String category) {
        this.category.set(category);
    }

    public double getIncome() {
        return income.get();
    }

    public DoubleProperty incomeProperty() {
        return income;
    }

    public void setIncome(double income) {
        this.income.set(income);
    }

    public double getExpense() {
        return expense.get();
    }

    public DoubleProperty expenseProperty() {
        return expense;
    }

    public void setExpense(double expense) {
        this.expense.set(expense);
    }
}
