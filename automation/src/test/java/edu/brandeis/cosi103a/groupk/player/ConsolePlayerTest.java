package edu.brandeis.cosi103a.groupk.player;

import org.junit.Test;
import org.junit.Before;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.*;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;
import edu.brandeis.cosi.atg.state.CardStacks;

import java.io.StringReader;
import java.io.StringWriter;

import static org.junit.Assert.*;


/**
 * Unit tests for {@link ConsolePlayer}.
 * 
 * Tests the console-controlled player functionality:
 * - Constructor and name retrieval
 * - Valid user input selection
 * - Invalid input handling (non-numeric, out of range)
 * - Edge cases (single option, last option selection)
 * - Error handling for empty options list
 */
public class ConsolePlayerTest {

    private ConsolePlayer player;
    private StringWriter output;
    private ImmutableList<Decision> twoOptions;
    private ImmutableList<Decision> singleOption;
    private ImmutableList<Decision> emptyOptions;
    private GameState dummyState;

    @Before
    public void setUp() {
        output = new StringWriter();
        
        // Create sample decisions for testing
        EndPhaseDecision end = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        BuyDecision buy = new BuyDecision(Card.Type.BITCOIN);
        
        twoOptions = ImmutableList.of(end, buy);
        singleOption = ImmutableList.of(end);
        emptyOptions = ImmutableList.of();

        // Build a minimal, non-null game state to satisfy ConsolePlayer's logging
        Hand hand = new Hand(ImmutableList.of(), ImmutableList.of());
        CardStacks stacks = new CardStacks(ImmutableMap.of());
        dummyState = new GameState("Dummy", hand, GameState.TurnPhase.ACTION, 0, 0, 0, stacks);
    }

    /**
     * Tests that the constructor sets the player name correctly.
     */
    @Test
    public void testConstructorSetsName() {
        player = new ConsolePlayer("Test Player", new StringReader(""), output);
        assertEquals("Test Player", player.getName());
    }

    /**
     * Ensures that when the user input corresponds to a play-card option, the
     * returned decision contains the expected card and that the card descriptions
     * are printed in the prompt.
     */
    @Test
    public void testPlayCorrectCardBasedOnInput() {
        // two cards in hand
        Card card1 = new Card(Card.Type.BITCOIN, 0);
        Card card2 = new Card(Card.Type.ETHEREUM, 0);

        // build a state containing them so the output will list the hand
        Hand hand = new Hand(ImmutableList.of(), ImmutableList.of(card1, card2));
        CardStacks stacks = new CardStacks(ImmutableMap.of());
        GameState state = new GameState("Test", hand, GameState.TurnPhase.ACTION, 1, 0, 1, stacks);

        // options mirror a PhaseRunner implementation: play either card
        Decision opt1 = new PlayCardDecision(card1);
        Decision opt2 = new PlayCardDecision(card2);
        ImmutableList<Decision> options = ImmutableList.of(opt1, opt2);

        // simulate user choosing the first option
        player = new ConsolePlayer("Test Player", new StringReader("1\n"), output);
        Decision result = player.makeDecision(state, options);

        assertSame(opt1, result);
        assertTrue(output.toString().contains(card1.description()));
        assertTrue(output.toString().contains(card2.description()));
    }

    /**
     * Tests that getName() returns the name passed to the constructor.
     */
    @Test
    public void testGetName() {
        player = new ConsolePlayer("Console Master", new StringReader(""), output);
        assertEquals("Console Master", player.getName());
    }

    /**
     * Tests that the player selects the second option when user inputs "2".
     */
    @Test
    public void testSelectSecondOption() {
        player = new ConsolePlayer("Test Player", new StringReader("2\n"), output);
        
        Decision result = player.makeDecision(dummyState, twoOptions);
        
        assertEquals(twoOptions.get(1), result);
    }

    /**
     * Tests that the player selects the only option when there is just one choice.
     */
    @Test
    public void testSelectSingleOption() {
        player = new ConsolePlayer("Test Player", new StringReader("1\n"), output);
        
        Decision result = player.makeDecision(dummyState, singleOption);
        
        assertEquals(singleOption.get(0), result);
    }

    /**
     * State and options are required; null arguments should trigger NPE.
     */
    @Test(expected = NullPointerException.class)
    public void testNullStateThrows() {
        player = new ConsolePlayer("Test Player", new StringReader("1\n"), output);
        player.makeDecision(null, twoOptions);
    }

    @Test(expected = NullPointerException.class)
    public void testNullOptionsThrows() {
        player = new ConsolePlayer("Test Player", new StringReader("1\n"), output);
        player.makeDecision(dummyState, null);
    }

    /**
     * Tests that invalid (non-numeric) input returns the default last option.
     */
    @Test
    public void testInvalidInputReturnsDefaultOption() {
        player = new ConsolePlayer("Test Player", new StringReader("abc\n"), output);
        
        Decision result = player.makeDecision(dummyState, twoOptions);
        
        // Should return the last option (default behavior on error)
        assertEquals(twoOptions.get(twoOptions.size() - 1), result);
    }

    /**
     * Tests that out-of-range input (too low) returns the default last option.
     */
    @Test
    public void testOutOfRangeInputTooLowReturnsDefaultOption() {
        player = new ConsolePlayer("Test Player", new StringReader("0\n"), output);
        
        Decision result = player.makeDecision(dummyState, twoOptions);
        
        // Should return the last option (default behavior on error)
        assertEquals(twoOptions.get(twoOptions.size() - 1), result);
    }

    /**
     * Tests that out-of-range input (too high) returns the default last option.
     */
    @Test
    public void testOutOfRangeInputTooHighReturnsDefaultOption() {
        player = new ConsolePlayer("Test Player", new StringReader("99\n"), output);
        
        Decision result = player.makeDecision(dummyState, twoOptions);
        
        // Should return the last option (default behavior on error)
        assertEquals(twoOptions.get(twoOptions.size() - 1), result);
    }

    /**
     * Tests that empty options list throws IllegalStateException.
     */
    @Test
    public void testEmptyOptionsThrowsException() {
        player = new ConsolePlayer("Test Player", new StringReader("1\n"), output);
        
        try {
            player.makeDecision(dummyState, emptyOptions);
            fail("Expected IllegalStateException for empty options");
        } catch (IllegalStateException e) {
            // Expected behavior
            assertTrue(true);
        }
    }

   
    /**
     * Tests that input with leading whitespace is handled correctly.
     */
    @Test
    public void testInputWithWhitespace() {
        player = new ConsolePlayer("Test Player", new StringReader("  2  \n"), output);
        
        Decision result = player.makeDecision(dummyState, twoOptions);
        
        assertEquals(twoOptions.get(1), result);
    }

    /**
     * Tests that negative input returns the default last option.
     */
    @Test
    public void testNegativeInputReturnsDefaultOption() {
        player = new ConsolePlayer("Test Player", new StringReader("-1\n"), output);
        
        Decision result = player.makeDecision(dummyState, twoOptions);
        
        // Should return the last option (default behavior on error)
        assertEquals(twoOptions.get(twoOptions.size() - 1), result);
    }
}