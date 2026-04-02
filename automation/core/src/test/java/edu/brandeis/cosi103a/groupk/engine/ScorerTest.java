package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.PlayerResult;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Scorer}.
 */
public class ScorerTest {

    private static final class StubPlayer implements Player {
        private final String name;

        StubPlayer(String name) {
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
            throw new UnsupportedOperationException("stub");
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    }

    private final Scorer scorer = new Scorer();
    private final Supply supply = new Supply();

    @Test
    public void victoryPointCalculatorCountsOnlyVictoryCardsIncludingBugPenalty() {
        List<Card> cards = Arrays.asList(
                new Card(Card.Type.BITCOIN, 1),
                new Card(Card.Type.METHOD, 2),
                new Card(Card.Type.BUG, 3),
                new Card(Card.Type.FRAMEWORK, 4)
        );

        // METHOD (+1) + BUG (-1) + FRAMEWORK (+6) = 6; BITCOIN is not a victory card.
        assertEquals(6, VictoryPointCalculator.computeOwnedCardVp(cards));
    }

    @Test
    public void scoreCountsOnlyVictoryCards() {
        supply.init(2);
        PlayerState ps = new PlayerState(new Random(42));
        // Add Bitcoin (money, value=1 but should NOT count), Method (+1), Module (+3)
        ps.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        ps.addToDiscard(supply.take(Card.Type.METHOD, null, null, ""));
        ps.addToDiscard(supply.take(Card.Type.MODULE, null, null, ""));

        List<Player> players = Arrays.asList(new StubPlayer("A"));
        List<PlayerState> states = Arrays.asList(ps);

        GameResult result = scorer.buildGameResult(players, states);
        // Method(1) + Module(3) = 4; Bitcoin ignored
        assertEquals(4, result.playerResults().get(0).score());
    }

    @Test
    public void bugCardsSubtractPoints() {
        supply.init(2);
        PlayerState ps = new PlayerState(new Random(42));
        ps.addToDiscard(supply.take(Card.Type.METHOD, null, null, ""));  // +1
        ps.addToDiscard(supply.take(Card.Type.BUG, null, null, ""));     // -1

        List<Player> players = Arrays.asList(new StubPlayer("A"));
        List<PlayerState> states = Arrays.asList(ps);

        GameResult result = scorer.buildGameResult(players, states);
        assertEquals(0, result.playerResults().get(0).score());
    }

    @Test
    public void resultsSortedByScoreDescending() {
        supply.init(2);
        // Player A: Method (+1)
        PlayerState psA = new PlayerState(new Random(1));
        psA.addToDiscard(supply.take(Card.Type.METHOD, null, null, ""));

        // Player B: Framework (+6)
        PlayerState psB = new PlayerState(new Random(2));
        psB.addToDiscard(supply.take(Card.Type.FRAMEWORK, null, null, ""));

        List<Player> players = Arrays.asList(new StubPlayer("A"), new StubPlayer("B"));
        List<PlayerState> states = Arrays.asList(psA, psB);

        GameResult result = scorer.buildGameResult(players, states);
        List<PlayerResult> sorted = result.playerResults();
        assertEquals("B", sorted.get(0).playerName());
        assertEquals(6, sorted.get(0).score());
        assertEquals("A", sorted.get(1).playerName());
        assertEquals(1, sorted.get(1).score());
    }

    @Test
    public void emptyDeckScoresZero() {
        PlayerState ps = new PlayerState(new Random(42));
        // No cards at all

        List<Player> players = Arrays.asList(new StubPlayer("Empty"));
        List<PlayerState> states = Arrays.asList(ps);

        GameResult result = scorer.buildGameResult(players, states);
        assertEquals(0, result.playerResults().get(0).score());
    }
}
