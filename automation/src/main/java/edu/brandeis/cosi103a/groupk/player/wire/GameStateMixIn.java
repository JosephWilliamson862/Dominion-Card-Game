package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Jackson mix-in for {@link edu.brandeis.cosi.atg.state.GameState}. Allows the server to
 * deserialize request bodies even if the client sends extra or derived fields (e.g. from
 * a different API version or Jackson config).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
interface GameStateMixIn {
}
