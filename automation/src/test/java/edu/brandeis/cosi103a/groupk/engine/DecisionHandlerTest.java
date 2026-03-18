package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.CardStacks;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DecisionHandler}.
 */
public class DecisionHandlerTest {

    private final DecisionHandler handler = new DecisionHandler();

    /** Build a minimal GameState for testing. */
    private GameState minimalState() {
        Hand hand = new Hand(ImmutableList.of(), ImmutableList.of());
        CardStacks stacks = new CardStacks(ImmutableMap.of());
        return new GameState("Test", hand, GameState.TurnPhase.ACTION, 1, 0, 1, stacks);
    }

    @Test
    public void validDecisionReturnsIt() throws PlayerViolationException {
        EndPhaseDecision opt = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(opt);

        // Player returns the exact same object
        Player player = new Player() {
            @Override
            public String getName() { return "Valid"; }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> opts,
                                         Optional<Event> reason) {
                return opts.get(0);
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        Decision result = handler.getValidDecision(player, minimalState(), options);
        assertSame(opt, result);
    }

    @Test(expected = PlayerViolationException.class)
    public void equalButNotSameObjectIsRejected() throws PlayerViolationException {
        EndPhaseDecision opt = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(opt);

        // Player returns a NEW EndPhaseDecision that .equals() the option but is not ==
        Player player = new Player() {
            @Override
            public String getName() { return "EqualNotSame"; }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> opts,
                                         Optional<Event> reason) {
                return new EndPhaseDecision(GameState.TurnPhase.ACTION);
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        handler.getValidDecision(player, minimalState(), options);
    }

    @Test(expected = PlayerViolationException.class)
    public void nullDecisionThrows() throws PlayerViolationException {
        EndPhaseDecision opt = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(opt);

        Player player = new Player() {
            @Override
            public String getName() { return "Null"; }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> opts,
                                         Optional<Event> reason) {
                return null;
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        handler.getValidDecision(player, minimalState(), options);
    }

    @Test
    public void playerExceptionIsWrapped() {
        EndPhaseDecision opt = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(opt);

        RuntimeException cause = new RuntimeException("boom");
        Player player = new Player() {
            @Override
            public String getName() { return "Thrower"; }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> opts,
                                         Optional<Event> reason) {
                throw cause;
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        try {
            handler.getValidDecision(player, minimalState(), options);
            fail("Expected PlayerViolationException");
        } catch (PlayerViolationException e) {
            assertSame(cause, e.getCause());
        }
    }
}
