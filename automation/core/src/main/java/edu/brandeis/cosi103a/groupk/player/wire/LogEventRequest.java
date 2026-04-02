/** DTO for the POST /log-event request body: carries the game state, the event that occurred, and the player UUID. */

package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonProperty;
import edu.brandeis.cosi.atg.state.GameState;

/**
 * Request body for POST /log-event. Matches the LogEventRequest schema (Milestone 2 Story 2).
 * event is Event in atg-api 2.x; Object for compatibility with 1.x.
 */
public final class LogEventRequest {

    private final GameState state;
    private final Object event;  // Event when atg-api 2.x
    @JsonProperty("player_uuid")
    private final String playerUuid;

    public LogEventRequest(
            @JsonProperty("state") GameState state,
            @JsonProperty("event") Object event,
            @JsonProperty("player_uuid") String playerUuid) {
        this.state = state;
        this.event = event;
        this.playerUuid = playerUuid;
    }

    public GameState getState() {
        return state;
    }

    public Object getEvent() {
        return event;
    }

    public String getPlayerUuid() {
        return playerUuid;
    }
}
