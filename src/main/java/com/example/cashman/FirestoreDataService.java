package com.example.cashman;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class FirestoreDataService {
    private final Firestore db;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public FirestoreDataService() {
        this.db = FirestoreClient.getFirestore();
    }

    public Map<LocalDate, Double> loadHistoricalData(String entityId) throws ExecutionException, InterruptedException {
        Map<LocalDate, Double> history = new HashMap<>();

        // Query with error handling
        Query query = db.collection("cashFlow")
                .whereEqualTo("entityId", entityId)
                .orderBy("date");

        ApiFuture<QuerySnapshot> querySnapshot = query.get();

        for (DocumentSnapshot doc : querySnapshot.get().getDocuments()) {
            try {
                LocalDate date = LocalDate.parse(doc.getString("date"), DATE_FORMATTER);
                Double amount = doc.getDouble("amount");
                if (date != null && amount != null) {
                    history.put(date, amount);
                }
            } catch (Exception e) {
                System.err.println("Error parsing document " + doc.getId() + ": " + e.getMessage());
            }
        }

        if (history.isEmpty()) {
            throw new IllegalStateException("No historical data found for entity: " + entityId);
        }
        return history;
    }
    

    public void savePredictions(String entityId, Map<LocalDate, Double> predictions) throws ExecutionException, InterruptedException {
        WriteBatch batch = db.batch();
        CollectionReference predictionsRef = db.collection("predictions");

        for (Map.Entry<LocalDate, Double> entry : predictions.entrySet()) {
            DocumentReference docRef = predictionsRef.document();
            Map<String, Object> data = new HashMap<>();
            data.put("entityId", entityId);
            data.put("date", entry.getKey().format(DATE_FORMATTER));
            data.put("amount", entry.getValue());
            data.put("timestamp", FieldValue.serverTimestamp());
            batch.set(docRef, data);
        }

        batch.commit().get();
        System.out.println("Saved " + predictions.size() + " predictions");
    }
    // Add this temporary method to FirestoreDataService
    public void createSampleData() throws ExecutionException, InterruptedException {
        Map<LocalDate, Double> sample = Map.of(
                LocalDate.now().minusMonths(2), 10000.0,
                LocalDate.now().minusMonths(1), 11000.0,
                LocalDate.now(), 12000.0
        );

        WriteBatch batch = db.batch();
        sample.forEach((date, amount) -> {
            DocumentReference doc = db.collection("cashFlow").document();
            batch.set(doc, Map.of(
                    "entityId", "coj-entity-1",
                    "date", date.format(DATE_FORMATTER),
                    "amount", amount,
                    "timestamp", FieldValue.serverTimestamp()
            ));
        });
        batch.commit().get();
    }
    public void registerModelVersion(String modelType, String version, String path) {
        DocumentReference doc = db.collection("modelRegistry").document();
        Map<String, Object> data = new HashMap<>();
        data.put("modelType", modelType);
        data.put("version", version);
        data.put("storagePath", path);
        data.put("timestamp", FieldValue.serverTimestamp());
        doc.set(data);
    }

    public String getLatestModelPath(String modelType) {
        Query query = db.collection("modelRegistry")
                .whereEqualTo("modelType", modelType)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1);

        try {
            QuerySnapshot snapshot = query.get().get();
            if (!snapshot.isEmpty()) {
                return snapshot.getDocuments().get(0).getString("storagePath");
            }
        } catch (Exception e) {
            System.err.println("Error accessing model registry: " + e.getMessage());
        }
        return null;
    }

}
