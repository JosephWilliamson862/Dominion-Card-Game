/** REST controller exposing the player server HTTP API: POST /decide, POST /log-event, GET /players, POST /players. */

package edu.brandeis.cosi103a.groupk.server;

import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
import edu.brandeis.cosi103a.groupk.player.ConsolePlayer;
import edu.brandeis.cosi103a.groupk.player.DecisionRequest;
import edu.brandeis.cosi103a.groupk.player.DecisionResponse;
import edu.brandeis.cosi103a.groupk.player.LogEventRequest;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Player server HTTP API: POST /decide, POST /log-event, GET /players (list), POST /players (add).
 */
@RestController
public class PlayerServerController {

    private final PlayerRegistry playerRegistry;

    public PlayerServerController(PlayerRegistry playerRegistry) {
        this.playerRegistry = playerRegistry;
    }

    @PostMapping(value = "/decide", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DecisionResponse> decide(@RequestBody DecisionRequest request) {
        if (request == null || request.getState() == null || request.getOptions() == null || request.getPlayerUuid() == null) {
            return ResponseEntity.badRequest().build();
        }
        Optional<UUID> uuidOpt = parsePlayerUuid(request.getPlayerUuid());
        if (uuidOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Player> playerOpt = playerRegistry.get(uuidOpt.get());
        if (playerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Player player = playerOpt.get();
        try {
            Decision decision = player.makeDecision(
                    request.getState(),
                    request.getOptions(),
                    Optional.empty());
            return ResponseEntity.ok(new DecisionResponse(decision));
        } catch (Exception e) {
            System.err.println("[/decide] Player " + request.getPlayerUuid() + " threw: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping(value = "/log-event", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> logEvent(@RequestBody LogEventRequest request) {
        if (request == null || request.getState() == null || request.getEvent() == null || request.getPlayerUuid() == null) {
            return ResponseEntity.badRequest().build();
        }
        Optional<UUID> uuidOpt = parsePlayerUuid(request.getPlayerUuid());
        if (uuidOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Player> playerOpt = playerRegistry.get(uuidOpt.get());
        if (playerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        try {
            // When atg-api 2.x: player.getObserver().ifPresent(o -> o.notifyEvent(request.getState(), request.getEvent()));
            // For 1.x there is no getObserver; no-op.
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns the list of registered players (player_uuid and name) so the harness can build clients.
     */
    @GetMapping(value = "/players", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PlayerInfo>> listPlayers() {
        // Registry does not expose list; we add a simple in-memory list for "add" and return it.
        // For now we return empty and rely on POST /players to add; we need to store (uuid, name) pairs.
        return ResponseEntity.ok(PlayerRegistryListHolder.getList());
    }

    /**
     * Adds a backing player (human or robot) and returns its player_uuid and name.
     * Body: optional JSON with "type": "human" | "robot", "name": string (optional).
     */
    @PostMapping(value = "/players", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PlayerInfo> addPlayer(
            @RequestParam(value = "type", defaultValue = "robot") String type,
            @RequestParam(value = "name", required = false) String name) {
        UUID uuid = UUID.randomUUID();
        String uuidStr = uuid.toString();
        String displayName = name != null && !name.isBlank() ? name : type + "-" + uuidStr.substring(0, 8);
        Player player;
        if ("human".equalsIgnoreCase(type)) {
            player = new ConsolePlayer(displayName, new InputStreamReader(System.in), System.out);
        } else {
            player = new BigMoneyPlayer(displayName);
        }
        playerRegistry.register(uuid, player);
        PlayerInfo info = new PlayerInfo(uuidStr, displayName);
        PlayerRegistryListHolder.add(info);
        return ResponseEntity.ok(info);
    }

    /** DTO for GET /players and POST /players response. */
    public static final class PlayerInfo {
        private final String playerUuid;
        private final String name;

        public PlayerInfo(String playerUuid, String name) {
            this.playerUuid = playerUuid;
            this.name = name;
        }

        @JsonProperty("player_uuid")
        public String getPlayerUuid() {
            return playerUuid;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Holder for the list of PlayerInfo returned by GET /players. Controllers add via POST /players.
     */
    private static final class PlayerRegistryListHolder {
        private static final List<PlayerInfo> list = new ArrayList<>();

        static synchronized List<PlayerInfo> getList() {
            return new ArrayList<>(list);
        }

        static synchronized void add(PlayerInfo info) {
            list.add(info);
        }
    }

    private static Optional<UUID> parsePlayerUuid(String playerUuid) {
        try {
            return Optional.of(UUID.fromString(playerUuid));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
