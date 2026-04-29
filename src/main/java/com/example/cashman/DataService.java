package com.example.cashman;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ExecutionException;

public class DataService {
    private final Firestore db;

    public DataService() {
        this.db = FirestoreClient.getFirestore();
    }

    public List<FinancialRecords> loadHistoricalData(LocalDate startDate, LocalDate endDate)
            throws ExecutionException, InterruptedException {

        // Convert LocalDate to Date for Firestore query
        Date start = Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        Query query = db.collection("financialRecords")
                .whereGreaterThanOrEqualTo("date", start)
                .whereLessThanOrEqualTo("date", end)
                .orderBy("date");

        ApiFuture<QuerySnapshot> querySnapshot = query.get();
        List<FinancialRecords> records = new ArrayList<>();

        for (DocumentSnapshot document : querySnapshot.get().getDocuments()) {
            FinancialRecords record = document.toObject(FinancialRecords.class);
            if (record != null) {
                record.setDocumentId(document.getId());
                records.add(record);
            }
        }

        return records;
    }

    public void saveForecast(PredictionResult result) throws ExecutionException, InterruptedException {
        Map<String, Object> forecastData = new HashMap<>();
        forecastData.put("date", result.getDate());
        forecastData.put("predictedCashFlow", result.getPredictedCashFlow());
        forecastData.put("predictedExpenses", result.getPredictedExpenses());
        forecastData.put("predictedRevenue", result.getPredictedRevenue());
        forecastData.put("confidence", result.getConfidence());
        forecastData.put("timestamp", FieldValue.serverTimestamp());

        ApiFuture<DocumentReference> future = db.collection("forecasts").add(forecastData);
        future.get(); // Wait for completion
    }
}