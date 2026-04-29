package com.example.cashman;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class FirebaseDatabaseOperations {
    private static final Firestore db = FirestoreClient.getFirestore();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    // ================== IncomeExpense Operations ==================
    public static void pushIncomeExpense(IncomeExp incomeExp) throws ExecutionException, InterruptedException {
        Map<String, Object> data = createIncomeExpMap(incomeExp);
        ApiFuture<DocumentReference> result = db.collection("IncomeExpense").add(data);
        logResult("IncomeExpense", result.get().getId());
    }
    public void getIncomeExpense(Consumer<List<IncomeExp>> callback) {
        ApiFuture<QuerySnapshot> query = db.collection("IncomeExpense").get();

        Executors.newSingleThreadExecutor().submit(() -> {
            try {
                List<IncomeExp> list = new ArrayList<>();
                for (DocumentSnapshot doc : query.get().getDocuments()) {
                    IncomeExp item = doc.toObject(IncomeExp.class);
                    if (item != null) {
                        list.add(item);
                    }
                }
                callback.accept(list);
            } catch (Exception e) {
                e.printStackTrace();
                callback.accept(Collections.emptyList()); // fallback
            }
        });
    }

    public static IncomeExp getIncomeExpense(String documentId) throws ExecutionException, InterruptedException {
        DocumentSnapshot document = db.collection("IncomeExpense").document(documentId).get().get();
        return document.exists() ? document.toObject(IncomeExp.class) : null;
    }

    public static void updateIncomeExpense(String documentId, IncomeExp incomeExp)
            throws ExecutionException, InterruptedException {
        Map<String, Object> data = createIncomeExpMap(incomeExp);
        ApiFuture<WriteResult> result = db.collection("IncomeExpense").document(documentId).set(data);
        logResult("IncomeExpense updated", result.get().getUpdateTime().toString());
    }

    public static void deleteIncomeExpense(String documentId) throws ExecutionException, InterruptedException {
        ApiFuture<WriteResult> result = db.collection("IncomeExpense").document(documentId).delete();
        logResult("IncomeExpense deleted", result.get().getUpdateTime().toString());
    }

    // ================== CashFlow Operations ==================
    public static void pushCashFlow(String entityId, LocalDate date, double amount)
            throws ExecutionException, InterruptedException {
        Map<String, Object> data = new HashMap<>();
        data.put("entityId", entityId);
        data.put("date", date.format(DATE_FORMATTER));
        data.put("amount", amount);
        data.put("timestamp", FieldValue.serverTimestamp());

        ApiFuture<DocumentReference> result = db.collection("cashFlow").add(data);
        logResult("cashFlow", result.get().getId());
    }

    public static Map<LocalDate, Double> getCashFlowHistory(String entityId)
            throws ExecutionException, InterruptedException {
        Map<LocalDate, Double> history = new HashMap<>();
        QuerySnapshot query = db.collection("cashFlow")
                .whereEqualTo("entityId", entityId)
                .orderBy("date")
                .get()
                .get();

        for (DocumentSnapshot document : query.getDocuments()) {
            LocalDate date = LocalDate.parse(document.getString("date"), DATE_FORMATTER);
            Double amount = document.getDouble("amount");
            history.put(date, amount);
        }
        return history;
    }

    // ================== Helper Methods ==================
    private static Map<String, Object> createIncomeExpMap(IncomeExp incomeExp) {
        Map<String, Object> data = new HashMap<>();
        data.put("keyIdentifier", incomeExp.getKeyIdentifier());
        data.put("description", incomeExp.getDescription());
        data.put("amount", incomeExp.getAmount());
        data.put("Entity", incomeExp.getEntity());
        data.put("CostCentre", incomeExp.getCostCentre()); // Fixed field name
        data.put("DocumentNumber", incomeExp.getDocumentNumber()); // Fixed field name
        data.put("DocHeader", incomeExp.getDocHeader());
        data.put("HeaderLink", incomeExp.getHeaderSort());
        data.put("dateInput", incomeExp.getDateInput());
        data.put("scenarioID", incomeExp.getScenarioID());
        data.put("Category", incomeExp.getCategory());
        return data;
    }

    private static void logResult(String operation, String details) {
        System.out.printf("%s operation successful: %s%n", operation, details);
    }

    // ================== String Conversion ==================
    public static String incomeExpToString(IncomeExp incomeExp) {
        if (incomeExp == null) return "IncomeExp object is null";

        return String.format(
                "IncomeExp[ID: %s, Desc: %s, Amount: %.2f, Entity: %s, Date: %s]",
                incomeExp.getKeyIdentifier(),
                incomeExp.getDescription(),
                incomeExp.getAmount(),
                incomeExp.getEntity(),
                incomeExp.getDateInput()
        );
    }
}