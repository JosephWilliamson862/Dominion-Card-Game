package edu.brandeis.cosi103a.groupk.engine;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.state.CardStacks;
import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Supply}.
 */
public class SupplyTest {

    private Supply supply;

    @Before
    public void setUp() {
        supply = new Supply();
        supply.init(2);
    }

    @Test
    public void initSetsCorrectCounts() {
        assertEquals(60, supply.getCount(Card.Type.BITCOIN));
        assertEquals(40, supply.getCount(Card.Type.ETHEREUM));
        assertEquals(30, supply.getCount(Card.Type.DOGECOIN));
        assertEquals(14, supply.getCount(Card.Type.METHOD));
        assertEquals(8, supply.getCount(Card.Type.MODULE));
        assertEquals(8, supply.getCount(Card.Type.FRAMEWORK));
        assertEquals(20, supply.getCount(Card.Type.BUG)); // 10 per player * 2
        assertEquals(10, supply.getCount(Card.Type.REFACTOR));
        assertEquals(10, supply.getCount(Card.Type.CODE_REVIEW));
        assertEquals(10, supply.getCount(Card.Type.EVERGREEN_TEST));
    }

    @Test
    public void takeDecrementsCount() {
        int before = supply.getCount(Card.Type.BITCOIN);
        Card card = supply.take(Card.Type.BITCOIN, null, null, "");
        assertNotNull(card);
        assertEquals(Card.Type.BITCOIN, card.type());
        assertEquals(before - 1, supply.getCount(Card.Type.BITCOIN));
    }

    @Test
    public void takeFromEmptyReturnsNull() {
        // Exhaust all Frameworks (8 total)
        for (int i = 0; i < 8; i++) {
            assertNotNull(supply.take(Card.Type.FRAMEWORK, null, null, ""));
        }
        assertNull(supply.take(Card.Type.FRAMEWORK, null, null, ""));
    }

    @Test
    public void isFrameworkPileEmptyAfterExhausted() {
        assertFalse(supply.isFrameworkPileEmpty());
        for (int i = 0; i < 8; i++) {
            supply.take(Card.Type.FRAMEWORK, null, null, "");
        }
        assertTrue(supply.isFrameworkPileEmpty());
    }

    @Test
    public void createStartingCardsDoesNotDecrementSupply() {
        int before = supply.getCount(Card.Type.BITCOIN);
        List<Card> cards = supply.createStartingCards(Card.Type.BITCOIN, 7);
        assertEquals(7, cards.size());
        for (Card c : cards) {
            assertEquals(Card.Type.BITCOIN, c.type());
        }
        assertEquals(before, supply.getCount(Card.Type.BITCOIN));
    }

    @Test
    public void buildCardStacksFiltersAboveCost() {
        // Bitcoin cost=0, Ethereum cost=3, Framework cost=8
        CardStacks stacks = supply.buildCardStacks(3);
        // Bitcoin (cost 0) should be included
        assertTrue(stacks.getNumAvailable(Card.Type.BITCOIN) > 0);
        // Ethereum (cost 3) should be included
        assertTrue(stacks.getNumAvailable(Card.Type.ETHEREUM) > 0);
        // Framework (cost 8) should be excluded
        assertEquals(0, stacks.getNumAvailable(Card.Type.FRAMEWORK));
        // Module (cost 5) should be excluded
        assertEquals(0, stacks.getNumAvailable(Card.Type.MODULE));
    }

    @Test
    public void cardIdsAreUnique() {
        Set<Integer> ids = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            Card card = supply.take(Card.Type.BITCOIN, null, null, "");
            assertNotNull(card);
            assertTrue("Duplicate card id: " + card.id(), ids.add(card.id()));
        }
        // Also check that createStartingCards produces unique ids
        List<Card> starting = supply.createStartingCards(Card.Type.METHOD, 5);
        for (Card c : starting) {
            assertTrue("Duplicate card id: " + c.id(), ids.add(c.id()));
        }
    }
}
