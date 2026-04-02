/** REST controller exposing the player server HTTP API: POST /decide and POST /log-event. */

package edu.brandeis.cosi103a.groupk.server;

import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi103a.groupk.player.DecisionRequest;
import edu.brandeis.cosi103a.groupk.player.DecisionResponse;
import edu.brandeis.cosi103a.groupk.player.LogEventRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/**
 * Player server HTTP API: POST /decide and POST /log-event. Backing players are created lazily on first
 * request per {@code player_uuid} (see {@link PlayerRegistry#getOrCreateRobot}).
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
        Player player = playerRegistry.getOrCreateRobot(uuidOpt.get());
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
        playerRegistry.getOrCreateRobot(uuidOpt.get());
        try {
            // When atg-api 2.x: player.getObserver().ifPresent(o -> o.notifyEvent(request.getState(), request.getEvent()));
            // For 1.x there is no getObserver; no-op.
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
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
