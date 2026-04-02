package edu.brandeis.cosi103a.groupk.engine;

import edu.brandeis.cosi.atg.cards.Card;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PlayerState}.
 */
public class PlayerStateTest {

    private PlayerState playerState;
    private Supply supply;

    @Before
    public void setUp() {
        playerState = new PlayerState(new Random(42));
        supply = new Supply();
        supply.init(2);
    }

    @Test
    public void initDeckAndDrawHand() {
        List<Card> starting = new ArrayList<>();
        starting.addAll(supply.createStartingCards(Card.Type.BITCOIN, 7));
        starting.addAll(supply.createStartingCards(Card.Type.METHOD, 3));
        playerState.initDeck(starting, 5);

        assertEquals(5, playerState.getHand().size());
        // Total cards should still be 10 (5 in hand, 5 in deck)
        assertEquals(10, playerState.getAllCards().size());
    }

    @Test
    public void drawCardsReshufflesDiscard() {
        // Start with empty deck, put cards in discard
        Card c1 = supply.take(Card.Type.BITCOIN, null, null, "");
        Card c2 = supply.take(Card.Type.BITCOIN, null, null, "");
        Card c3 = supply.take(Card.Type.BITCOIN, null, null, "");
        playerState.addToDiscard(c1);
        playerState.addToDiscard(c2);
        playerState.addToDiscard(c3);

        assertEquals(0, playerState.getHand().size());
        // Draw should reshuffle discard into deck
        playerState.drawCards(2);
        assertEquals(2, playerState.getHand().size());
        // Total cards still 3
        assertEquals(3, playerState.getAllCards().size());
    }

    @Test
    public void drawFromEmptyDeckAndEmptyDiscardDrawsNothing() {
        // Fresh PlayerState, no cards anywhere
        playerState.drawCards(5);
        assertEquals(0, playerState.getHand().size());
        assertEquals(0, playerState.getAllCards().size());
    }

    @Test
    public void removeFromHand() {
        List<Card> starting = supply.createStartingCards(Card.Type.BITCOIN, 5);
        playerState.initDeck(starting, 5);
        assertEquals(5, playerState.getHand().size());

        Card toRemove = playerState.getHand().get(0);
        playerState.removeFromHand(toRemove);
        assertEquals(4, playerState.getHand().size());
        assertFalse(playerState.getHand().contains(toRemove));
    }

    @Test
    public void addToDiscard() {
        Card card = supply.take(Card.Type.ETHEREUM, null, null, "");
        assertNotNull(card);
        playerState.addToDiscard(card);
        assertTrue(playerState.getAllCards().contains(card));
        assertEquals(1, playerState.getAllCards().size());
    }

    @Test
    public void cleanupDiscardsHandAndInPlay() {
        // Set up: 10 cards in deck, draw 5 to hand
        List<Card> starting = supply.createStartingCards(Card.Type.BITCOIN, 10);
        playerState.initDeck(starting, 5);
        assertEquals(5, playerState.getHand().size());

        // Simulate some in-play cards
        List<Card> inPlay = new ArrayList<>();
        inPlay.add(supply.take(Card.Type.METHOD, null, null, ""));
        inPlay.add(supply.take(Card.Type.METHOD, null, null, ""));

        // Cleanup: discard hand + inPlay, draw 5 new
        playerState.cleanup(inPlay, 5);
        assertEquals(5, playerState.getHand().size());
        // Total: 10 original + 2 inPlay = 12
        assertEquals(12, playerState.getAllCards().size());
    }

    @Test
    public void getAllCardsReturnsDeckPlusHandPlusDiscard() {
        List<Card> starting = supply.createStartingCards(Card.Type.BITCOIN, 8);
        playerState.initDeck(starting, 3);
        // 3 in hand, 5 in deck
        Card extra = supply.take(Card.Type.ETHEREUM, null, null, "");
        playerState.addToDiscard(extra);
        // 3 hand + 5 deck + 1 discard = 9
        assertEquals(9, playerState.getAllCards().size());
    }
}
