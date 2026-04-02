package edu.brandeis.cosi103a.groupk.player;

import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi103a.groupk.player.wire.DecisionRequest;
import edu.brandeis.cosi103a.groupk.player.wire.DecisionResponse;
import edu.brandeis.cosi103a.groupk.player.wire.LogEventRequest;

/**
 * Test double: returns a configurable decision for postDecide; postLogEvent is a no-op.
 */
public final class StubPlayerServerConnection implements PlayerServerConnection {

    private static final String TEST_UUID = "test-uuid";

    private Decision decisionToReturn;
    private DecisionRequest lastDecideRequest;
    private LogEventRequest lastLogEventRequest;

    public void setDecisionToReturn(Decision decision) {
        this.decisionToReturn = decision;
    }

    public DecisionRequest getLastDecideRequest() {
        return lastDecideRequest;
    }

    public LogEventRequest getLastLogEventRequest() {
        return lastLogEventRequest;
    }

    @Override
    public DecisionResponse postDecide(DecisionRequest request) throws HttpPlayerServerConnection.PlayerServerException {
        this.lastDecideRequest = request;
        if (decisionToReturn == null) {
            throw new HttpPlayerServerConnection.PlayerServerException("No decision configured");
        }
        return new DecisionResponse(decisionToReturn);
    }

    @Override
    public void postLogEvent(LogEventRequest request) throws HttpPlayerServerConnection.PlayerServerException {
        this.lastLogEventRequest = request;
    }

    @Override
    public String getPlayerUuid() {
        return TEST_UUID;
    }
}
