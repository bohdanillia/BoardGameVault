package org.example.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import org.example.dao.GameSessionDao.SessionDetails;
import tools.jackson.databind.json.JsonMapper;

public class SessionClient {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();
    private static final JsonMapper JSON = JsonMapper.builder().build();

    public List<SessionDetails> findByGroup(String serverUrl, int groupId) throws IOException, InterruptedException {
        String baseUrl = serverUrl.endsWith("/") ? serverUrl.substring(0, serverUrl.length() - 1) : serverUrl;
        var request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/groups/" + groupId + "/sessions"))
                .timeout(Duration.ofSeconds(3))
                .header("Accept", "application/json")
                .GET()
                .build();
        var response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Session API returned HTTP " + response.statusCode());
        }
        try {
            return Arrays.asList(JSON.readValue(response.body(), SessionDetails[].class));
        } catch (tools.jackson.core.JacksonException ex) {
            throw new IOException("Invalid response from the session API", ex);
        }
    }
}
