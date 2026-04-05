package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.event.EndTurnEvent;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;
import edu.brandeis.cosi.atg.state.CardStacks;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NetworkPlayerClient}.
 */
public class NetworkPlayerClientTest {

    private static GameState minimalState() {
        Hand hand = new Hand(ImmutableList.of(), ImmutableList.of());
        CardStacks stacks = new CardStacks(ImmutableMap.of());
        return new GameState("Test", hand, GameState.TurnPhase.ACTION, 1, 0, 1, stacks);
    }

    @Test
    public void getNameReturnsDisplayName() {
        StubPlayerServerConnection stub = new StubPlayerServerConnection();
        NetworkPlayerClient client = new NetworkPlayerClient(stub, "Alice");
        assertEquals("Alice", client.getName());
    }

    @Test
    public void makeDecisionReturnsSameOptionReferenceAsFromServer() {
        EndPhaseDecision option = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(option);
        StubPlayerServerConnection stub = new StubPlayerServerConnection();
        stub.setDecisionToReturn(option);
        NetworkPlayerClient client = new NetworkPlayerClient(stub, "Test");

        Decision result = client.makeDecision(minimalState(), options);

        assertSame(option, result);
        assertNotNull(stub.getLastDecideRequest());
        assertEquals("test-uuid", stub.getLastDecideRequest().getPlayerUuid());
        assertEquals(minimalState(), stub.getLastDecideRequest().getState());
        assertEquals(options, stub.getLastDecideRequest().getOptions());
    }

    @Test
    public void makeDecisionReturnsFirstMatchingOptionByEquals() {
        EndPhaseDecision option0 = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        EndPhaseDecision option1 = new EndPhaseDecision(GameState.TurnPhase.BUY);
        ImmutableList<Decision> options = ImmutableList.of(option0, option1);
        StubPlayerServerConnection stub = new StubPlayerServerConnection();
        stub.setDecisionToReturn(new EndPhaseDecision(GameState.TurnPhase.BUY));
        NetworkPlayerClient client = new NetworkPlayerClient(stub, "Test");

        Decision result = client.makeDecision(minimalState(), options);

        assertSame(option1, result);
    }

    @Test(expected = RuntimeException.class)
    public void makeDecisionThrowsWhenServerReturnsDecisionNotInOptions() {
        EndPhaseDecision option = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(option);
        StubPlayerServerConnection stub = new StubPlayerServerConnection();
        stub.setDecisionToReturn(new EndPhaseDecision(GameState.TurnPhase.BUY));
        NetworkPlayerClient client = new NetworkPlayerClient(stub, "Test");

        client.makeDecision(minimalState(), options);
    }

    @Test(expected = RuntimeException.class)
    public void makeDecisionThrowsWhenServerFails() {
        StubPlayerServerConnection stub = new StubPlayerServerConnection();
        stub.setDecisionToReturn(null);
        NetworkPlayerClient client = new NetworkPlayerClient(stub, "Test");
        ImmutableList<Decision> options = ImmutableList.of(new EndPhaseDecision(GameState.TurnPhase.ACTION));

        client.makeDecision(minimalState(), options);
    }

    @Test
    public void getObserverReturnsPresentStableInstance() {
        StubPlayerServerConnection stub = new StubPlayerServerConnection();
        NetworkPlayerClient client = new NetworkPlayerClient(stub, "Test");
        Optional<GameObserver> a = client.getObserver();
        Optional<GameObserver> b = client.getObserver();
        assertTrue(a.isPresent());
        assertSame(a.get(), b.get());
    }

    @Test
    public void notifyEventPostsLogEventRequestWithAtgEvent() {
        GameState state = minimalState();
        EndTurnEvent event = new EndTurnEvent();
        StubPlayerServerConnection stub = new StubPlayerServerConnection();
        stub.setDecisionToReturn(new EndPhaseDecision(GameState.TurnPhase.ACTION));
        NetworkPlayerClient client = new NetworkPlayerClient(stub, "Test");

        client.getObserver().get().notifyEvent(state, event);

        LogEventRequest recorded = stub.getLastLogEventRequest();
        assertNotNull(recorded);
        assertEquals(state, recorded.getState());
        assertEquals(event, recorded.getEvent());
        assertEquals("test-uuid", recorded.getPlayerUuid());
    }

    @Test(expected = RuntimeException.class)
    public void notifyEventWrapsPlayerServerException() {
        StubPlayerServerConnection stub = new StubPlayerServerConnection();
        stub.setDecisionToReturn(new EndPhaseDecision(GameState.TurnPhase.ACTION));
        stub.setLogEventExceptionToThrow(
                new HttpPlayerServerConnection.PlayerServerException("log failed"));
        NetworkPlayerClient client = new NetworkPlayerClient(stub, "Test");

        client.getObserver().get().notifyEvent(minimalState(), new EndTurnEvent());
    }
}
