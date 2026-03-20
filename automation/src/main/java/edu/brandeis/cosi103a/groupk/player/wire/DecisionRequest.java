/** DTO for the POST /decide request body: carries the game state, list of decision options, and the player UUID. */

package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.state.GameState;

/**
 * Request body for POST /decide. Matches the DecisionRequest schema (Milestone 2 Story 2).
 * Uses ATG API types for state and options; reason is optional (Event in v2 API).
 */
public final class DecisionRequest {

    private final GameState state;
    private final ImmutableList<Decision> options;
    private final Object reason;  // Event when atg-api 2.x; optional
    @JsonProperty("player_uuid")
    private final String playerUuid;

    public DecisionRequest(
            @JsonProperty("state") GameState state,
            @JsonProperty("options") ImmutableList<Decision> options,
            @JsonProperty("reason") Object reason,
            @JsonProperty("player_uuid") String playerUuid) {
        this.state = state;
        this.options = options;
        this.reason = reason;
        this.playerUuid = playerUuid;
    }

    public GameState getState() {
        return state;
    }

    public ImmutableList<Decision> getOptions() {
        return options;
    }

    public Object getReason() {
        return reason;
    }

    public String getPlayerUuid() {
        return playerUuid;
    }
}
