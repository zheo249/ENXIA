package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Cliente HTTP del microservicio Python de informes (HU-05).
 * Solo sabe hablar con Python: recibe los datos ya en el formato que Python espera.
 */
public class ReportClient {
    private final String serviceUrl;
    private final HttpClient httpClient;
    private final Gson gson;

    public ReportClient(String serviceUrl) {
        this.serviceUrl = serviceUrl;
        httpClient = HttpClient.newHttpClient();
        gson = new Gson();
    }

    public String requestReport(String format, JsonObject data)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serviceUrl + "/reports/" + format))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(data)))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Report service returned an error: " + response.statusCode());
        }
        return response.body();
    }
}
