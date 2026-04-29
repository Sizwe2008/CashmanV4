package com.example.cashman;

import java.time.LocalDate;
import java.util.Map;

public class PredictiveDemo {
    public static void main(String[] args) {
        try {
            // 1. Initialize Firebase
            FirebaseManager.initialize();

            // 2. Set up services
            FirestoreDataService dataService = new FirestoreDataService();
            PredictiveEngine engine = new PredictiveEngine(dataService);

            // 3. Verify/create test data (remove after confirmation)
            dataService.createSampleData();
            // In your application code (e.g., controller or main class):
            PredictiveEngine engine1 = new PredictiveEngine(dataService);

            // 4. Generate predictions
            String entityId = "coj-entity-1";
            Map<LocalDate, Double> predictions = engine.generatePredictions(entityId, 3);

            // 5. Print results
            System.out.println("\n=== Predictions ===");
            predictions.forEach((date, amount) ->
                    System.out.printf("%s: $%.2f%n", date, amount)
            );

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}