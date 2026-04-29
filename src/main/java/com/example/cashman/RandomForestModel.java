package com.example.cashman;
//import smile.regression.RandomForest;
//import java.time.LocalDate;
//import java.time.DayOfWeek;
//import java.util.List;
//import java.util.stream.Collectors;
//
//public class RandomForestModel extends PredictiveModel {
//    private RandomForest cashFlowModel;
//    private RandomForest expensesModel;
//    private RandomForest revenueModel;
//    private List<FinancialRecord> trainingData;
//
//    public RandomForestModel() {
//        // Default constructor
//    }
//
//    @Override
//    public void train(List<FinancialRecord> trainingData) {
//        if (trainingData == null || trainingData.isEmpty()) {
//            throw new IllegalArgumentException("Training data cannot be null or empty");
//        }
//        this.trainingData = trainingData;
//
//        // Prepare features and labels
//        double[][] features = prepareFeatures(trainingData);
//        double[] cashFlowLabels = trainingData.stream()
//                .mapToDouble(FinancialRecord::getCashFlow)
//                .toArray();
//
//        double[] expensesLabels = trainingData.stream()
//                .mapToDouble(FinancialRecord::getExpenses)
//                .toArray();
//
//        double[] revenueLabels = trainingData.stream()
//                .mapToDouble(FinancialRecord::getRevenue)
//                .toArray();
//
//        // Train models with 100 trees and node size of 5
//        try {
//            cashFlowModel = new RandomForest.Trainer()
//                    .setNumTrees(100)
//                    .setNodeSize(5)
//                    .train(features, cashFlowLabels);
//
//            expensesModel = new RandomForest.Trainer()
//                    .setNumTrees(100)
//                    .setNodeSize(5)
//                    .train(features, expensesLabels);
//
//            revenueModel = new RandomForest.Trainer()
//                    .setNumTrees(100)
//                    .setNodeSize(5)
//                    .train(features, revenueLabels);
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to train Random Forest models", e);
//        }
//    }
//
//    private double[][] prepareFeatures(List<FinancialRecord> data) {
//        return data.stream()
//                .map(this::recordToFeatures)
//                .toArray(double[][]::new);
//    }
//
//    private double[] recordToFeatures(FinancialRecord record) {
//        // Enhanced feature vector
//        return new double[] {
//                record.getDate().getDayOfMonth(),       // 1-31
//                record.getDate().getMonthValue(),        // 1-12
//                record.getDate().getDayOfWeek().getValue(), // 1-7
//                record.getDate().getDayOfYear(),         // 1-365
//                record.getDate().getYear(),              // actual year
//                isWeekend(record.getDate()) ? 1 : 0,    // weekend flag
//                isMonthEnd(record.getDate()) ? 1 : 0    // month-end flag
//        };
//    }
//
//    private boolean isWeekend(LocalDate date) {
//        DayOfWeek day = date.getDayOfWeek();
//        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
//    }
//
//    private boolean isMonthEnd(LocalDate date) {
//        return date.getDayOfMonth() == date.lengthOfMonth();
//    }
//
//    @Override
//    public PredictionResult predict(LocalDate forecastDate) {
//        if (cashFlowModel == null || expensesModel == null || revenueModel == null) {
//            throw new IllegalStateException("Models have not been trained yet");
//        }
//
//        double[] features = prepareFeaturesForDate(forecastDate);
//
//        PredictionResult result = new PredictionResult();
//        result.setDate(forecastDate);
//
//        try {
//            result.setPredictedCashFlow(cashFlowModel.predict(features));
//            result.setPredictedExpenses(expensesModel.predict(features));
//            result.setPredictedRevenue(revenueModel.predict(features));
//
//            // Calculate confidence based on out-of-bag error
//            double confidence = 1 - ((cashFlowModel.error() +
//                    expensesModel.error() +
//                    revenueModel.error()) / 3);
//            result.setConfidence(Math.max(0, Math.min(1, confidence))); // Ensure between 0-1
//        } catch (Exception e) {
//            throw new RuntimeException("Prediction failed", e);
//        }
//
//        return result;
//    }
//
//    private double[] prepareFeaturesForDate(LocalDate date) {
//        return new double[] {
//                date.getDayOfMonth(),
//                date.getMonthValue(),
//                date.getDayOfWeek().getValue(),
//                date.getDayOfYear(),
//                date.getYear(),
//                isWeekend(date) ? 1 : 0,
//                isMonthEnd(date) ? 1 : 0
//        };
//    }
//
//    // Model getters for inspection/debugging
//    public RandomForest getCashFlowModel() {
//        return cashFlowModel;
//    }
//
//    public RandomForest getExpensesModel() {
//        return expensesModel;
//    }
//
//    public RandomForest getRevenueModel() {
//        return revenueModel;
//    }
//}