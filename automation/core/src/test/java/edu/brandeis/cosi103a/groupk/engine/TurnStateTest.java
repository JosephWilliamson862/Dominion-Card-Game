package edu.brandeis.cosi103a.groupk.engine;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.state.GameState;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link TurnState}.
 */
public class TurnStateTest {

    private TurnState turnState;

    @Before
    public void setUp() {
        turnState = new TurnState();
    }

    @Test
    public void resetSetsDefaults() {
        // Mutate everything first
        turnState.setPhase(GameState.TurnPhase.BUY);
        turnState.setAvailableActions(5);
        turnState.setSpendableMoney(10);
        turnState.setAvailableBuys(3);
        turnState.getInPlay().add(new Card(Card.Type.BITCOIN, 0));

        // Reset
        turnState.reset();

        assertEquals(GameState.TurnPhase.ACTION, turnState.getPhase());
        assertEquals(1, turnState.getAvailableActions());
        assertEquals(0, turnState.getSpendableMoney());
        assertEquals(1, turnState.getAvailableBuys());
        assertTrue(turnState.getInPlay().isEmpty());
    }

    @Test
    public void addAvailableActions() {
        turnState.reset();
        assertEquals(1, turnState.getAvailableActions());
        turnState.addAvailableActions(2);
        assertEquals(3, turnState.getAvailableActions());
    }

    @Test
    public void spendableMoneyOperations() {
        turnState.reset();
        assertEquals(0, turnState.getSpendableMoney());
        turnState.addSpendableMoney(5);
        assertEquals(5, turnState.getSpendableMoney());
        turnState.subtractSpendableMoney(3);
        assertEquals(2, turnState.getSpendableMoney());
    }

    @Test
    public void advancePlayerWrapsAround() {
        turnState.setCurrentPlayerIndex(2);
        assertEquals(2, turnState.getCurrentPlayerIndex());
        turnState.advancePlayer(3);
        assertEquals(0, turnState.getCurrentPlayerIndex());
    }

    @Test
    public void inPlayListIsMutable() {
        turnState.reset();
        Card card = new Card(Card.Type.BITCOIN, 99);
        turnState.getInPlay().add(card);
        assertEquals(1, turnState.getInPlay().size());
        assertSame(card, turnState.getInPlay().get(0));
    }
}
