package com.example.cashman;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;

import java.io.IOException;

public class httpAuth2 {

    public static void main(String[] args) {
        try {
            HttpClient httpClient = HttpClients.createDefault();

            // Construct the token request
            HttpPost tokenRequest = new HttpPost("https://login.microsoftonline.com/" + tenantId +"/oauth2/v2.0/token");
            tokenRequest.addHeader("Content-Type", "application/x-www-form-urlencoded");

            // Set the request parameters (client_id, client_secret, grant_type, etc.)
            String clientId = System.getenv("AZURE_CLIENT_ID");
            String clientSecret = System.getenv("AZURE_CLIENT_SECRET");
            String tenantId = System.getenv("AZURE_TENANT_ID");
            String tokenEndpoint = "https://login.microsoftonline.com/" + tenantId + "/oauth2/v2.0/token";
            String requestBody = "grant_type=client_credentials" +
                    "&client_id=" + clientId +
                    "&client_secret=" + clientSecret +
                    "&scope=https://graph.microsoft.com/.default";
            tokenRequest.setEntity(new StringEntity(requestBody));
            System.out.println("Request Body: " + requestBody);


            // Make the token request
            HttpResponse tokenResponse = httpClient.execute(tokenRequest);

            // Handle the token response, extract access token
            if (tokenResponse.getStatusLine().getStatusCode() == 200) {
                // Extract the Json response
                String responseBody = EntityUtils.toString(tokenResponse.getEntity());
                JSONObject jsonResponse = new JSONObject(responseBody);
                // Extract the access token
                String accessToken = jsonResponse.getString("access_token");

                System.out.println(("Access Token:" + accessToken));
            } else {
                // Handle error response
                System.err.println("Token request failed. Status code: " + tokenResponse.getStatusLine().getStatusCode());
                String responseBody = EntityUtils.toString(tokenResponse.getEntity());
                System.err.println("Error Response Body:" + responseBody);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
