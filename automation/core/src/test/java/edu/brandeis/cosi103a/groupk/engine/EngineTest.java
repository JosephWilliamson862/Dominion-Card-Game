package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi103a.groupk.engine.testutils.BuyingDummyPlayer;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameEndEvent;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.event.GameStartEvent;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.PlayerResult;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Engine}.
 */
public class EngineTest {

    /**
     * Dummy player that always returns the first option.
     * Used to run a full game without human input.
     */
    private static final class FirstOptionPlayer implements Player {
        private final String name;

        FirstOptionPlayer(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public Decision makeDecision(GameState state,
                                     ImmutableList<Decision> options,
                                     Optional<Event> reason) {
            if (options.isEmpty()) {
                throw new IllegalStateException("No options");
            }
            return options.get(0);
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    }

    /**
     * Dummy player that always returns the last option (typically EndPhase).
     */
    private static final class EndPhasePlayer implements Player {
        private final String name;

        EndPhasePlayer(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public Decision makeDecision(GameState state,
                                     ImmutableList<Decision> options,
                                     Optional<Event> reason) {
            if (options.isEmpty()) {
                throw new IllegalStateException("No options");
            }
            return options.get(options.size() - 1);
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    }

    /**
     * Mock player that returns a decision not in the options list (invalid).
     */
    private static final class InvalidDecisionPlayer implements Player {
        @Override
        public String getName() {
            return "Invalid";
        }

        @Override
        public Decision makeDecision(GameState state,
                                     ImmutableList<Decision> options,
                                     Optional<Event> reason) {
            return new edu.brandeis.cosi.atg.decisions.EndPhaseDecision(edu.brandeis.cosi.atg.state.GameState.TurnPhase.ACTION);
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    }

    /**
     * Mock player that returns null.
     */
    private static final class NullDecisionPlayer implements Player {
        @Override
        public String getName() {
            return "Null";
        }

        @Override
        public Decision makeDecision(GameState state,
                                     ImmutableList<Decision> options,
                                     Optional<Event> reason) {
            return null;
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    }

    /**
     * Mock player that throws from makeDecision.
     */
    private static final class ThrowingPlayer implements Player {
        @Override
        public String getName() {
            return "Throw";
        }

        @Override
        public Decision makeDecision(GameState state,
                                     ImmutableList<Decision> options,
                                     Optional<Event> reason) {
            throw new RuntimeException("test exception");
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNull() {
        new Engine(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsMoreThanFourPlayers() {
        List<Player> five = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            five.add(new FirstOptionPlayer("P" + i));
        }
        new Engine(five);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsFewerThanTwoPlayers() {
        List<Player> one = new ArrayList<>();
        one.add(new FirstOptionPlayer("Only"));
        new Engine(one);
    }

    @Test
    public void playWithTwoDummyPlayersCompletesAndReturnsGameResult() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new BuyingDummyPlayer("A"));
        players.add(new BuyingDummyPlayer("B"));
        Engine engine = new Engine(players);
        GameResult result = engine.play();
        assertNotNull(result);
        assertNotNull(result.playerResults());
        assertEquals(2, result.playerResults().size());
        for (PlayerResult pr : result.playerResults()) {
            assertNotNull(pr.playerName());
            assertNotNull(pr.endingDeck());
        }
    }

    @Test
    public void playWithTwoFirstOptionPlayersCompletes() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new FirstOptionPlayer("P1"));
        players.add(new FirstOptionPlayer("P2"));
        Engine engine = new Engine(players);
        GameResult result = engine.play();
        assertNotNull(result);
        assertEquals(2, result.playerResults().size());
        assertTrue(result.playerResults().get(0).score() >= result.playerResults().get(1).score());
    }

    @Test(expected = PlayerViolationException.class)
    public void invalidDecisionThrowsPlayerViolationException() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new InvalidDecisionPlayer());
        players.add(new EndPhasePlayer("B"));
        Engine engine = new Engine(players);
        engine.play();
    }

    @Test(expected = PlayerViolationException.class)
    public void nullDecisionThrowsPlayerViolationException() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new NullDecisionPlayer());
        players.add(new EndPhasePlayer("B"));
        Engine engine = new Engine(players);
        engine.play();
    }

    @Test(expected = PlayerViolationException.class)
    public void throwingPlayerThrowsPlayerViolationException() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new ThrowingPlayer());
        players.add(new EndPhasePlayer("B"));
        Engine engine = new Engine(players);
        engine.play();
    }

    @Test
    public void gameResultSortedByScoreDescending() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new BuyingDummyPlayer("A"));
        players.add(new BuyingDummyPlayer("B"));
        Engine engine = new Engine(players);
        GameResult result = engine.play();
        List<PlayerResult> list = result.playerResults();
        for (int i = 1; i < list.size(); i++) {
            assertTrue(list.get(i - 1).score() >= list.get(i).score());
        }
    }

    @Test
    public void turnStartLogsVictoryPointsImmediatelyAfterTurnBanner() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new EndPhasePlayer("P1"));
        players.add(new EndPhasePlayer("P2"));

        List<String> events = new ArrayList<>();
        Engine engine = new Engine(players);
        engine.setEventLogger(events::add);
        engine.play();

        int p1FirstTurnBannerIndex = -1;
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).equals("\n--- P1's Turn ---")) {
                p1FirstTurnBannerIndex = i;
                break;
            }
        }
        assertTrue(p1FirstTurnBannerIndex >= 0);
        assertTrue(p1FirstTurnBannerIndex + 1 < events.size());
        assertEquals("Victory Points: 3", events.get(p1FirstTurnBannerIndex + 1));

        boolean sawTurnBanner = false;
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).contains("'s Turn ---")) {
                sawTurnBanner = true;
                assertTrue(i + 1 < events.size());
                assertTrue(events.get(i + 1).matches("Victory Points: -?\\d+"));
            }
        }
        assertTrue(sawTurnBanner);
    }

    @Test
    public void eventHistoryObserverCapturesLifecycleEvents() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new EndPhasePlayer("P1"));
        players.add(new EndPhasePlayer("P2"));

        Engine engine = new Engine(players);
        engine.play();

        List<EventHistoryObserver.ObservedEvent> observed = engine.getObservedEvents();
        assertFalse(observed.isEmpty());
        assertTrue(observed.stream().anyMatch(e -> e.event() instanceof GameStartEvent));
        assertTrue(observed.stream().anyMatch(e -> e.event() instanceof GameEndEvent));
    }

    @Test
    public void externalObserverStillReceivesEventsWhileHistoryIsRecorded() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new EndPhasePlayer("P1"));
        players.add(new EndPhasePlayer("P2"));

        Engine engine = new Engine(players);
        AtomicInteger forwardedCount = new AtomicInteger(0);
        engine.setObserver((state, event) -> forwardedCount.incrementAndGet());

        engine.play();

        assertTrue(forwardedCount.get() > 0);
        assertEquals(engine.getObservedEvents().size(), forwardedCount.get());
    }
}
