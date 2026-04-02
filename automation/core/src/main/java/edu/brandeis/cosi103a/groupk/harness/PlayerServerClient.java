package edu.brandeis.cosi103a.groupk.harness;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Harness-side client to add players on the player server and get their UUIDs.
 */
public final class PlayerServerClient {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080";
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String baseUrl;
    private final HttpClient httpClient;

    public PlayerServerClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    }

    public static String defaultBaseUrl() {
        return DEFAULT_BASE_URL;
    }

    /**
     * Adds a backing player on the server and returns its player_uuid and name.
     *
     * @param type "human" or "robot"
     * @param name optional display name
     * @return AddPlayerResponse with player_uuid and name
     */
    public AddPlayerResponse addPlayer(String type, String name) throws Exception {
        String query = "type=" + type;
        if (name != null && !name.isBlank()) {
            query += "&name=" + java.net.URLEncoder.encode(name, StandardCharsets.UTF_8);
        }
        URI uri = URI.create(baseUrl + "/players?" + query);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(TIMEOUT)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Player server returned " + response.statusCode() + ": " + response.body());
        }
        return MAPPER.readValue(response.body(), AddPlayerResponse.class);
    }

    /** Response from POST /players. */
    public static final class AddPlayerResponse {
        @JsonProperty("player_uuid")
        private String playerUuid;
        private String name;

        public String getPlayerUuid() {
            return playerUuid;
        }

        public String getName() {
            return name;
        }
    }
}
