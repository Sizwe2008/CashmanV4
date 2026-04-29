package com.example.cashman;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PredictionService {
    private static final String PREDICTION_API_URL = "http://localhost:5000/predict";

    public List<PredictionResult> getPredictions(int monthsToForecast) throws PredictionException {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            // 1. Prepare the request
            HttpPost post = new HttpPost(PREDICTION_API_URL);
            JSONObject requestJson = new JSONObject();
            requestJson.put("periods", monthsToForecast);
            post.setEntity(new StringEntity(requestJson.toString()));
            post.setHeader("Content-Type", "application/json");

            // 2. Execute the request and get response
            CloseableHttpResponse response = client.execute(post);

            // 3. Read the response body
            String responseBody;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.getEntity().getContent(), StandardCharsets.UTF_8))) {
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                responseBody = result.toString();
            }

            // 4. Verify successful response
            if (response.getStatusLine().getStatusCode() != 200) {
                throw new PredictionException("API Error: " + response.getStatusLine().getStatusCode());
            }

            // 5. Parse the JSON response
            JSONObject jsonResponse = new JSONObject(responseBody);
            return parsePredictionResults(jsonResponse);

        } catch (Exception e) {
            throw new PredictionException("Prediction failed: " + e.getMessage(), e);
        }
    }

    private List<PredictionResult> parsePredictionResults(JSONObject response) {
        List<PredictionResult> results = new ArrayList<>();

        JSONArray dates = response.getJSONArray("dates");
        JSONArray cashFlows = response.getJSONArray("cashFlow");
        JSONArray expenses = response.getJSONArray("expenses");
        JSONArray revenues = response.getJSONArray("revenue");
        JSONArray confidences = response.getJSONArray("confidence");

        for (int i = 0; i < dates.length(); i++) {
            results.add(new PredictionResult(
                    LocalDate.parse(dates.getString(i)),
                    cashFlows.getDouble(i),
                    expenses.getDouble(i),
                    revenues.getDouble(i),
                    confidences.getDouble(i)
            ));
        }

        return results;
    }

    public static class PredictionException extends Exception {
        public PredictionException(String message) { super(message); }
        public PredictionException(String message, Throwable cause) { super(message, cause); }
    }
}