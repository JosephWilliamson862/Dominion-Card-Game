/**
 * Jackson mix-in for GameState. A mix-in lets us attach Jackson annotations to an ATG API class
 * we can't modify. GameState may expose derived accessor fields that are not constructor parameters;
 * @JsonIgnoreProperties(ignoreUnknown=true) prevents deserialization failures when those extra
 * fields appear in the incoming JSON (e.g. from a different API version or Jackson config).
 */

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
