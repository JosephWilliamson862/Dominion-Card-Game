/** Interface abstracting communication with the player server, allowing real HTTP or stub implementations in tests. */

package edu.brandeis.cosi103a.groupk.player;

import edu.brandeis.cosi103a.groupk.player.wire.DecisionRequest;
import edu.brandeis.cosi103a.groupk.player.wire.DecisionResponse;
import edu.brandeis.cosi103a.groupk.player.wire.LogEventRequest;

/**
 * Abstraction for communicating with the player server (decide and log-event).
 * Allows tests to use a stub instead of real HTTP.
 */
public interface PlayerServerConnection {

    DecisionResponse postDecide(DecisionRequest request) throws HttpPlayerServerConnection.PlayerServerException;

    void postLogEvent(LogEventRequest request) throws HttpPlayerServerConnection.PlayerServerException;

    String getPlayerUuid();
}
