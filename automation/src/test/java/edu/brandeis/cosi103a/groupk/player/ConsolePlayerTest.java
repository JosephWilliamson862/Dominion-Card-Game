package edu.brandeis.cosi103a.groupk.player;

import org.junit.Test;
import org.junit.Before;

import com.google.common.collect.ImmutableList;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.*;
import edu.brandeis.cosi.atg.state.GameState;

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

    @Before
    public void setUp() {
        output = new StringWriter();
        
        // Create sample decisions for testing
        EndPhaseDecision end = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        BuyDecision buy = new BuyDecision(Card.Type.BITCOIN);
        
        twoOptions = ImmutableList.of(end, buy);
        singleOption = ImmutableList.of(end);
        emptyOptions = ImmutableList.of();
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
     * Tests that getName() returns the name passed to the constructor.
     */
    @Test
    public void testGetName() {
        player = new ConsolePlayer("Console Master", new StringReader(""), output);
        assertEquals("Console Master", player.getName());
    }

    /**
     * Tests that the player selects the first option when user inputs "1".
     */
    @Test
    public void testSelectFirstOption() {
        player = new ConsolePlayer("Test Player", new StringReader("1\n"), output);
        
        Decision result = player.makeDecision(null, twoOptions);
        
        assertEquals(twoOptions.get(0), result);
    }

    /**
     * Tests that the player selects the second option when user inputs "2".
     */
    @Test
    public void testSelectSecondOption() {
        player = new ConsolePlayer("Test Player", new StringReader("2\n"), output);
        
        Decision result = player.makeDecision(null, twoOptions);
        
        assertEquals(twoOptions.get(1), result);
    }

    /**
     * Tests that the player selects the only option when there is just one choice.
     */
    @Test
    public void testSelectSingleOption() {
        player = new ConsolePlayer("Test Player", new StringReader("1\n"), output);
        
        Decision result = player.makeDecision(null, singleOption);
        
        assertEquals(singleOption.get(0), result);
    }

    /**
     * Tests that invalid (non-numeric) input returns the default last option.
     */
    @Test
    public void testInvalidInputReturnsDefaultOption() {
        player = new ConsolePlayer("Test Player", new StringReader("abc\n"), output);
        
        Decision result = player.makeDecision(null, twoOptions);
        
        // Should return the last option (default behavior on error)
        assertEquals(twoOptions.get(twoOptions.size() - 1), result);
    }

    /**
     * Tests that out-of-range input (too low) returns the default last option.
     */
    @Test
    public void testOutOfRangeInputTooLowReturnsDefaultOption() {
        player = new ConsolePlayer("Test Player", new StringReader("0\n"), output);
        
        Decision result = player.makeDecision(null, twoOptions);
        
        // Should return the last option (default behavior on error)
        assertEquals(twoOptions.get(twoOptions.size() - 1), result);
    }

    /**
     * Tests that out-of-range input (too high) returns the default last option.
     */
    @Test
    public void testOutOfRangeInputTooHighReturnsDefaultOption() {
        player = new ConsolePlayer("Test Player", new StringReader("99\n"), output);
        
        Decision result = player.makeDecision(null, twoOptions);
        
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
            player.makeDecision(null, emptyOptions);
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
        
        Decision result = player.makeDecision(null, twoOptions);
        
        assertEquals(twoOptions.get(1), result);
    }

    /**
     * Tests that negative input returns the default last option.
     */
    @Test
    public void testNegativeInputReturnsDefaultOption() {
        player = new ConsolePlayer("Test Player", new StringReader("-1\n"), output);
        
        Decision result = player.makeDecision(null, twoOptions);
        
        // Should return the last option (default behavior on error)
        assertEquals(twoOptions.get(twoOptions.size() - 1), result);
    }
}