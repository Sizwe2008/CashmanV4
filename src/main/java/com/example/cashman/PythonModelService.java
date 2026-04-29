package com.example.cashman;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class PythonModelService {
    private static final Gson gson = new Gson();
    private final String serviceUrl;

    public PythonModelService(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }

    // ================ Prophet ================
    public Map<LocalDate, Double> predictWithProphet(
            Map<LocalDate, Double> historicalData,
            int monthsToPredict) {
        return callPythonService("/predict/prophet", historicalData, monthsToPredict);
    }

    // ================ ARIMA ================
    public Map<LocalDate, Double> predictWithARIMA(
            Map<LocalDate, Double> historicalData,
            int monthsToPredict,
            int p, int d, int q) {  // ARIMA parameters

        JsonObject params = new JsonObject();
        params.addProperty("p", p);
        params.addProperty("d", d);
        params.addProperty("q", q);

        return callPythonService("/predict/arima", historicalData, monthsToPredict, params);
    }

    // ================ LSTM ================
    public Map<LocalDate, Double> predictWithLSTM(
            Map<LocalDate, Double> historicalData,
            int monthsToPredict,
            int epochs,
            int batchSize) {

        JsonObject params = new JsonObject();
        params.addProperty("epochs", epochs);
        params.addProperty("batch_size", batchSize);

        return callPythonService("/predict/lstm", historicalData, monthsToPredict, params);
    }

    // ================ Shared Core Method ================
    private Map<LocalDate, Double> callPythonService(
            String endpoint,
            Map<LocalDate, Double> historicalData,
            int monthsToPredict,
            JsonObject additionalParams) {

        try {
            // 1. Prepare base request
            JsonObject requestJson = convertToBaseJson(historicalData, monthsToPredict);

            // 2. Add model-specific parameters
            additionalParams.entrySet().forEach(entry ->
                    requestJson.add(entry.getKey(), entry.getValue()));

            // 3. Call service
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(serviceUrl + endpoint))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(requestJson)))
                    .build();

            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString());

            // 4. Parse response
            return parseResponse(response.body());

        } catch (Exception e) {
            throw new RuntimeException("Python service call to " + endpoint + " failed", e);
        }
    }

    // Overload for models without additional parameters
    private Map<LocalDate, Double> callPythonService(
            String endpoint,
            Map<LocalDate, Double> historicalData,
            int monthsToPredict) {
        return callPythonService(endpoint, historicalData, monthsToPredict, new JsonObject());
    }

    // ================ Helper Methods ================
    private JsonObject convertToBaseJson(Map<LocalDate, Double> data, int months) {
        JsonObject json = new JsonObject();
        JsonArray dates = new JsonArray();
        JsonArray values = new JsonArray();

        data.forEach((date, value) -> {
            dates.add(date.toString());
            values.add(value);
        });

        json.add("dates", dates);
        json.add("values", values);
        json.addProperty("months_to_predict", months);
        return json;
    }

    private Map<LocalDate, Double> parseResponse(String json) {
        Map<LocalDate, Double> predictions = new LinkedHashMap<>();
        JsonObject response = gson.fromJson(json, JsonObject.class);

        for (JsonElement item : response.getAsJsonArray("predictions")) {
            JsonObject prediction = item.getAsJsonObject();
            LocalDate date = LocalDate.parse(prediction.get("date").getAsString());
            double value = prediction.get("prediction").getAsDouble();
            predictions.put(date, value);
        }

        return predictions;
    }
}