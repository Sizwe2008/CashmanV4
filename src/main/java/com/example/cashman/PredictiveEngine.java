package com.example.cashman;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PredictiveEngine {
    private final FirestoreDataService dataService;
    private final PythonModelService pythonService;
    private PredictionModel currentModel;

    public enum ModelType {
        MOVING_AVERAGE,
        LINEAR_REGRESSION,
        PROPHET,
        ARIMA,
        LSTM
    }

    public PredictiveEngine(FirestoreDataService dataService) {
        this(dataService, "http://localhost:5000"); // Default Python service URL
    }

    public PredictiveEngine(FirestoreDataService dataService, String pythonServiceUrl) {
        this.dataService = dataService;
        this.pythonService = new PythonModelService(pythonServiceUrl);
        this.currentModel = new MovingAverageModel(); // Default model
    }

    /**
     * Sets the prediction model with optional parameters
     * @param type The model type to use
     * @param params Optional parameters depending on model:
     *               ARIMA: p (int), d (int), q (int)
     *               LSTM: epochs (int), batchSize (int)
     */
    public void setModel(ModelType type, Object... params) {
        switch(type) {
            case LINEAR_REGRESSION:
                this.currentModel = new LinearRegressionModel();
                break;
            case PROPHET:
                this.currentModel = new ProphetModel(pythonService);
                break;
            case ARIMA:
                if (params.length >= 3) {
                    this.currentModel = new ARIMAModel(
                            pythonService,
                            (int) params[0],  // p
                            (int) params[1],  // d
                            (int) params[2]   // q
                    );
                } else {
                    this.currentModel = new ARIMAModel(pythonService); // defaults
                }
                break;
            case LSTM:
                if (params.length >= 2) {
                    this.currentModel = new LSTMModel(
                            pythonService,
                            (int) params[0],  // epochs
                            (int) params[1]   // batchSize
                    );
                } else {
                    this.currentModel = new LSTMModel(pythonService); // defaults
                }
                break;
            default:
                this.currentModel = new MovingAverageModel();
        }
    }

    public Map<LocalDate, Double> generatePredictions(String entityId, int futureMonths) throws Exception {
        // 1. Load historical data
        Map<LocalDate, Double> history = dataService.loadHistoricalData(entityId);

        if (history.isEmpty()) {
            throw new Exception("No historical data found for entity: " + entityId);
        }

        // 2. Generate predictions using selected model
        Map<LocalDate, Double> predictions = currentModel.predict(history, futureMonths);

        // 3. Save predictions
        dataService.savePredictions(entityId, predictions);

        return predictions;
    }

    // ================== Model Interfaces ==================
    public interface PredictionModel {

        Map<LocalDate, Double> predict(Map<LocalDate, Double> history, int monthsToPredict);
    }
   // public Map<LocalDate, Double> predict(Map<LocalDate, Double> history, int monthsToPredict) {
   //     return currentModel.predict(history, monthsToPredict);
    //}


    // ================== Model Implementations ==================
    private static class MovingAverageModel implements PredictionModel {
        @Override
        public Map<LocalDate, Double> predict(Map<LocalDate, Double> historicalData, int monthsToPredict) {
            // Input validation
            if (historicalData == null || historicalData.isEmpty()) {
                throw new IllegalArgumentException("Historical data cannot be null or empty");
            }

            // Safely get last date
            LocalDate lastDate = historicalData.keySet().stream()
                    .max(LocalDate::compareTo)
                    .orElseThrow(() -> new IllegalStateException("No valid dates in historical data"));

            // Convert to sorted amounts
            List<Double> amounts = historicalData.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(Map.Entry::getValue)
                    .collect(Collectors.toList());

            // Simple moving average (replace with your actual algorithm)
            double sum = amounts.stream().mapToDouble(Double::doubleValue).sum();
            double average = sum / amounts.size();

            // Generate predictions
            Map<LocalDate, Double> predictions = new LinkedHashMap<>();
            for (int i = 1; i <= monthsToPredict; i++) {
                predictions.put(lastDate.plusMonths(i), average);
            }
            //System.out.println("historicalData size: " + historicalData.size());
            //System.out.println("historicalData keys: " + historicalData.keySet());
            return predictions;
        }
    }

    private static class LinearRegressionModel implements PredictionModel {
        @Override
        public Map<LocalDate, Double> predict(Map<LocalDate, Double> history, int monthsToPredict) {
            // Implement simple linear regression
            List<LocalDate> dates = new ArrayList<>(history.keySet());
            List<Double> amounts = new ArrayList<>(history.values());

            double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
            int n = dates.size();

            for (int i = 0; i < n; i++) {
                double x = i;
                double y = amounts.get(i);
                sumX += x;
                sumY += y;
                sumXY += x * y;
                sumXX += x * x;
            }

            double slope = (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
            double intercept = (sumY - slope * sumX) / n;

            Map<LocalDate, Double> predictions = new LinkedHashMap<>();
            LocalDate lastDate = dates.get(dates.size() - 1);

            for (int i = 1; i <= monthsToPredict; i++) {
                double prediction = intercept + slope * (n + i - 1);
                predictions.put(lastDate.plusMonths(i), prediction);
            }
            return predictions;
        }
    }

    private static class ProphetModel implements PredictionModel {
        private final PythonModelService pythonService;

        public ProphetModel(PythonModelService pythonService) {
            this.pythonService = pythonService;
        }

        @Override
        public Map<LocalDate, Double> predict(Map<LocalDate, Double> history, int monthsToPredict) {
            return pythonService.predictWithProphet(history, monthsToPredict);
        }
    }

    // In the ARIMAModel class
    private static class ARIMAModel implements PredictionModel {
        private final PythonModelService pythonService;
        private final int p;  // AR order
        private final int d;  // Differencing order
        private final int q;  // MA order

        // Constructor with default ARIMA(1,1,1) parameters
        public ARIMAModel(PythonModelService pythonService) {
            this(pythonService, 1, 1, 1);
        }

        // Constructor with custom parameters
        public ARIMAModel(PythonModelService pythonService, int p, int d, int q) {
            this.pythonService = pythonService;
            this.p = p;
            this.d = d;
            this.q = q;
        }

        @Override
        public Map<LocalDate, Double> predict(Map<LocalDate, Double> history, int monthsToPredict) {
            return pythonService.predictWithARIMA(history, monthsToPredict, p, d, q);
        }
    }

    // In the LSTMModel class
    private static class LSTMModel implements PredictionModel {
        private final PythonModelService pythonService;
        private final int epochs;
        private final int batchSize;

        // Constructor with default training parameters
        public LSTMModel(PythonModelService pythonService) {
            this(pythonService, 50, 32);
        }

        // Constructor with custom parameters
        public LSTMModel(PythonModelService pythonService, int epochs, int batchSize) {
            this.pythonService = pythonService;
            this.epochs = epochs;
            this.batchSize = batchSize;
        }

        @Override
        public Map<LocalDate, Double> predict(Map<LocalDate, Double> history, int monthsToPredict) {
            return pythonService.predictWithLSTM(history, monthsToPredict, epochs, batchSize);
        }
    }
    public Map<LocalDate, Double> predict(Map<LocalDate, Double> history, int monthsToPredict) {
        // Convert daily data to monthly if needed
        Map<YearMonth, Double> monthlyHistory = history.entrySet().stream()
                .collect(Collectors.groupingBy(
                        e -> YearMonth.from(e.getKey()),
                        Collectors.summingDouble(Map.Entry::getValue)
                ));

        // Convert back to LocalDate (first day of each month)
        Map<LocalDate, Double> monthlyInput = monthlyHistory.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> e.getKey().atDay(1),
                        Map.Entry::getValue
                ));

        // Run prediction
        Map<LocalDate, Double> predictions = currentModel.predict(monthlyInput, monthsToPredict);

        // Ensure predictions are on first day of month
        return predictions.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> YearMonth.from(e.getKey()).atDay(1),
                        Map.Entry::getValue
                ));
    }
}


