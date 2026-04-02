package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import org.junit.Test;

import java.util.Optional;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link GameStateBuilder}.
 */
public class GameStateBuilderTest {

    @Test
    public void buildReturnsCorrectSnapshot() {
        // Set up Supply
        Supply supply = new Supply();
        supply.init(2);

        // Set up TurnState with known values
        TurnState turnState = new TurnState();
        turnState.reset();
        turnState.setPhase(GameState.TurnPhase.BUY);
        turnState.setAvailableActions(2);
        turnState.setSpendableMoney(5);
        turnState.setAvailableBuys(3);
        Card inPlayCard = new Card(Card.Type.BITCOIN, 999);
        turnState.getInPlay().add(inPlayCard);

        // Set up PlayerState with known hand
        PlayerState playerState = new PlayerState(new Random(42));
        Card handCard1 = supply.take(Card.Type.ETHEREUM, null, null, "");
        Card handCard2 = supply.take(Card.Type.DOGECOIN, null, null, "");
        playerState.addToDiscard(handCard1);
        playerState.addToDiscard(handCard2);
        playerState.drawCards(2); // move from discard to hand via reshuffle

        // Set up Player
        Player player = new Player() {
            @Override
            public String getName() { return "TestPlayer"; }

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
        };

        // Build snapshot
        GameStateBuilder builder = new GameStateBuilder();
        GameState state = builder.build(player, turnState, playerState, supply);

        // Verify all fields
        assertEquals("TestPlayer", state.currentPlayerName());
        assertEquals(GameState.TurnPhase.BUY, state.phase());
        assertEquals(2, state.availableActions());
        assertEquals(5, state.spendableMoney());
        assertEquals(3, state.availableBuys());

        // Hand should contain played (inPlay) and unplayed (hand) cards
        assertEquals(1, state.currentPlayerHand().playedCards().size());
        assertTrue(state.currentPlayerHand().playedCards().contains(inPlayCard));
        assertEquals(2, state.currentPlayerHand().unplayedCards().size());

        // Buyable cards should be filtered by spendableMoney (5)
        // Bitcoin (cost 0) should be available
        assertTrue(state.buyableCards().getNumAvailable(Card.Type.BITCOIN) > 0);
        // Framework (cost 8) should NOT be available
        assertEquals(0, state.buyableCards().getNumAvailable(Card.Type.FRAMEWORK));
    }
}
