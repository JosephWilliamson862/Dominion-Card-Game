/** DTO for the POST /log-event request body: carries the game state, the event that occurred, and the player UUID. */

package edu.brandeis.cosi103a.groupk.player;

import com.fasterxml.jackson.annotation.JsonProperty;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.state.GameState;

/**
 * Request body for POST /log-event. Matches the LogEventRequest schema (Milestone 2 Story 2).
 * The {@code event} field is serialized with ATG's {@code @JsonTypeInfo} discriminator ({@code type}).
 */
public final class LogEventRequest {

    private final GameState state;
    private final Event event;
    @JsonProperty("player_uuid")
    private final String playerUuid;

    public LogEventRequest(
            @JsonProperty("state") GameState state,
            @JsonProperty("event") Event event,
            @JsonProperty("player_uuid") String playerUuid) {
        this.state = state;
        this.event = event;
        this.playerUuid = playerUuid;
    }

    public GameState getState() {
        return state;
    }

    public Event getEvent() {
        return event;
    }

    public String getPlayerUuid() {
        return playerUuid;
    }
}
