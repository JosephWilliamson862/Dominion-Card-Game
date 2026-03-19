/** HTTP implementation of PlayerServerConnection: sends POST /decide and POST /log-event to the player server using Java's HttpClient. */

package edu.brandeis.cosi103a.groupk.player;

import edu.brandeis.cosi103a.groupk.player.wire.DecisionRequest;
import edu.brandeis.cosi103a.groupk.player.wire.DecisionResponse;
import edu.brandeis.cosi103a.groupk.player.wire.LogEventRequest;
import edu.brandeis.cosi103a.groupk.player.wire.WireJson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * HTTP transport for the player client: POST /decide and POST /log-event.
 * Uses exact spec property names and shared Jackson config.
 */
public final class HttpPlayerServerConnection implements PlayerServerConnection {

    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    private final String baseUrl;
    private final String playerUuid;
    private final HttpClient httpClient;

    public HttpPlayerServerConnection(String baseUrl, String playerUuid) {
        this(baseUrl, playerUuid, HttpClient.newBuilder().connectTimeout(DEFAULT_TIMEOUT).build());
    }

    public HttpPlayerServerConnection(String baseUrl, String playerUuid, HttpClient httpClient) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.playerUuid = playerUuid;
        this.httpClient = httpClient;
    }

    /**
     * POSTs a DecisionRequest to {baseUrl}/decide and returns the parsed DecisionResponse.
     *
     * @throws PlayerServerException on 4xx/5xx or network/parse errors
     */
    public DecisionResponse postDecide(DecisionRequest request) throws PlayerServerException {
        String url = baseUrl + "/decide";
        String body = serialize(request);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", CONTENT_TYPE_JSON)
                .timeout(DEFAULT_TIMEOUT)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = send(req);
        if (response.statusCode() != 200) {
            throw new PlayerServerException("POST /decide returned " + response.statusCode() + ": " + response.body());
        }
        return deserialize(response.body(), DecisionResponse.class);
    }

    /**
     * POSTs a LogEventRequest to {baseUrl}/log-event. Success (200) expects empty body.
     *
     * @throws PlayerServerException on 4xx/5xx or network errors
     */
    public void postLogEvent(LogEventRequest request) throws PlayerServerException {
        String url = baseUrl + "/log-event";
        String body = serialize(request);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", CONTENT_TYPE_JSON)
                .timeout(DEFAULT_TIMEOUT)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = send(req);
        if (response.statusCode() != 200) {
            throw new PlayerServerException("POST /log-event returned " + response.statusCode() + ": " + response.body());
        }
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getPlayerUuid() {
        return playerUuid;
    }

    private HttpResponse<String> send(HttpRequest request) throws PlayerServerException {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new PlayerServerException("Request failed: " + e.getMessage(), e);
        }
    }

    private String serialize(Object obj) throws PlayerServerException {
        try {
            return WireJson.objectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            throw new PlayerServerException("Serialization failed: " + e.getMessage(), e);
        }
    }

    private <T> T deserialize(String json, Class<T> type) throws PlayerServerException {
        try {
            return WireJson.objectMapper().readValue(json, type);
        } catch (Exception e) {
            throw new PlayerServerException("Deserialization failed: " + e.getMessage(), e);
        }
    }

    /** Thrown when the player server returns an error or the request fails. */
    public static final class PlayerServerException extends Exception {
        public PlayerServerException(String message) {
            super(message);
        }

        public PlayerServerException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
