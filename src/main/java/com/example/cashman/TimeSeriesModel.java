//package com.example.cashman;
//
//import smile.time series.ARIMA;  // Actual package has a space
//import smile.time series.ARIMAModel;
//
//import java.time.LocalDate;
//import java.util.List;
//
//public class TimeSeriesModel extends PredictiveModel {
//    private smile.time_series.ARIMAModel cashFlowModel;
//    private smile.time_series.ARIMAModel expensesModel;
//    private smile.time_series.ARIMAModel revenueModel;
//
//    @Override
//    public void train(List<FinancialRecords> data) {
//        // Convert data to arrays
//        double[] cashFlows = data.stream()
//                .mapToDouble(FinancialRecord::getCashFlow)
//                .toArray();
//        double[] expenses = data.stream()
//                .mapToDouble(FinancialRecord::getExpenses)
//                .toArray();
//        double[] revenues = data.stream()
//                .mapToDouble(FinancialRecord::getRevenue)
//                .toArray();
//
//        // Train models using fully qualified names
//        this.cashFlowModel = smile.time_series.ARIMA.fit(cashFlows, 1, 1, 1);
//        this.expensesModel = smile.time_series.ARIMA.fit(expenses, 1, 1, 1);
//        this.revenueModel = smile.time_series.ARIMA.fit(revenues, 1, 1, 1);
//    }
//
//
//
//    @Override
//    public PredictionResult predict(LocalDate forecastDate) {
//        PredictionResult result = new PredictionResult();
//        result.setDate(forecastDate);
//
//        result.setPredictedCashFlow(cashFlowModel.forecast(1)[0]);
//        result.setPredictedExpenses(expensesModel.forecast(1)[0]);
//        result.setPredictedRevenue(revenueModel.forecast(1)[0]);
//
//        return result;
//    }
//}