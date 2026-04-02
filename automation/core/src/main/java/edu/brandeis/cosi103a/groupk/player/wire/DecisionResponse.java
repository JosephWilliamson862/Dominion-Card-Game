/** DTO for the POST /decide response body: wraps the Decision chosen by the player. */

package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonProperty;
import edu.brandeis.cosi.atg.decisions.Decision;

/**
 * Response body for POST /decide 200. Matches the DecisionResponse schema (Milestone 2 Story 2).
 */
public final class DecisionResponse {

    private final Decision decision;

    public DecisionResponse(@JsonProperty("decision") Decision decision) {
        this.decision = decision;
    }

    public Decision getDecision() {
        return decision;
    }
}
