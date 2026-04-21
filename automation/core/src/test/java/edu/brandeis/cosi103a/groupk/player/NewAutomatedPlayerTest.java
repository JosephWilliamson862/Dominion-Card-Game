package edu.brandeis.cosi103a.groupk.player;

import org.junit.Test;

import com.google.common.collect.ImmutableList;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.state.GameState;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NewAutomatedPlayer}.
 *
 * <p>
 * These tests verify the automated player's decision-making strategy including:
 * <ul>
 *   <li>FRAMEWORK card prioritization</li>
 *   <li>ETHEREUM prioritization early game</li>
 *   <li>DOGECOIN accumulation strategy</li>
 *   <li>EVERGREEN_TEST vs CODE_REVIEW prioritization</li>
 *   <li>Fallback behavior when preferred cards unavailable</li>
 * </ul>
 */
public class NewAutomatedPlayerTest {

    /**
     * Tests that the getName() method returns the name set in the constructor.
     */
    @Test
    public void testGetName() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");
        assertEquals("Test Bot", player.getName());
    }

    /**
     * Tests that the player throws an exception when no options are provided.
     */
    @Test(expected = IllegalStateException.class)
    public void testThrowsExceptionWhenNoOptions() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");
        ImmutableList<Decision> emptyOptions = ImmutableList.of();
        player.makeDecision(null, emptyOptions);
    }

    /**
     * Tests that the player prioritizes FRAMEWORK purchases over other cards.
     */
    @Test
    public void testBuyFrameworkWhenAvailable() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");

        BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
        BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
        BuyDecision codeReview = new BuyDecision(Card.Type.CODE_REVIEW);

        ImmutableList<Decision> options = ImmutableList.of(ethereum, framework, codeReview);

        Decision chosen = player.makeDecision(null, options);

        assertEquals(framework, chosen);
    }

    /**
     * Tests that the player prioritizes ETHEREUM early in the game
     * (when count is less than 2).
     */
    @Test
    public void testPrioritizesEthereumEarly() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");

        BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
        BuyDecision codeReview = new BuyDecision(Card.Type.CODE_REVIEW);
        EndPhaseDecision endPhase = new EndPhaseDecision(GameState.TurnPhase.BUY);

        ImmutableList<Decision> options = ImmutableList.of(codeReview, ethereum, endPhase);

        // First call should buy ETHEREUM
        Decision chosen = player.makeDecision(null, options);
        assertEquals(ethereum, chosen);
    }

    /**
     * Tests that the player buys the highest-value money card when neither
     * FRAMEWORK nor high-priority money cards are available.
     */
    @Test
    public void testBuysCodeReviewWithoutPreferredOptions() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");

        // Setup: simulate having bought ETHEREUM twice and some CODE_REVIEW
        BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
        BuyDecision codeReview = new BuyDecision(Card.Type.CODE_REVIEW);
        EndPhaseDecision endPhase = new EndPhaseDecision(GameState.TurnPhase.BUY);

        // Buy ETHEREUM twice
        ImmutableList<Decision> options1 = ImmutableList.of(ethereum, endPhase);
        player.makeDecision(null, options1);
        player.makeDecision(null, options1);

        // Now CODE_REVIEW should be available and prioritized
        ImmutableList<Decision> options2 = ImmutableList.of(codeReview, endPhase);
        Decision chosen = player.makeDecision(null, options2);

        assertEquals(codeReview, chosen);
    }

    /**
     * Tests that the player prefers EndPhaseDecision when no desirable
     * buy options are available.
     */
    @Test
    public void testPrefersEndPhaseWhenNoDesirableCards() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");

        // First, buy some ETHEREUM and CODE_REVIEW to establish state
        BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
        EndPhaseDecision endPhase = new EndPhaseDecision(GameState.TurnPhase.BUY);

        ImmutableList<Decision> setupOptions = ImmutableList.of(ethereum, endPhase);
        player.makeDecision(null, setupOptions);
        player.makeDecision(null, setupOptions);

        // Now present only undesired options
        BuyDecision bug = new BuyDecision(Card.Type.BUG);
        BuyDecision refactor = new BuyDecision(Card.Type.REFACTOR);
        BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);

        ImmutableList<Decision> options = ImmutableList.of(bug, refactor, bitcoin, endPhase);

        Decision chosen = player.makeDecision(null, options);

        assertEquals(endPhase, chosen);
    }

    /**
     * Tests that the player accumulates DOGECOIN up to a limit in early game.
     */
    @Test
    public void testAccumulatesDogecoinEarly() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");

        BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
        BuyDecision dogecoin = new BuyDecision(Card.Type.DOGECOIN);
        BuyDecision codeReview = new BuyDecision(Card.Type.CODE_REVIEW);
        EndPhaseDecision endPhase = new EndPhaseDecision(GameState.TurnPhase.BUY);

        ImmutableList<Decision> options = ImmutableList.of(ethereum, dogecoin, codeReview, endPhase);

        // First decision: should prioritize ETHEREUM
        Decision first = player.makeDecision(null, options);
        assertEquals(ethereum, first);

        // Second decision: should prioritize ETHEREUM again
        Decision second = player.makeDecision(null, options);
        assertEquals(ethereum, second);

        // Third decision: ETHEREUM is exhausted, should prioritize DOGECOIN
        Decision third = player.makeDecision(null, options);
        assertEquals(dogecoin, third);
    }

    /**
     * Tests that the player prioritizes EVERGREEN_TEST when CODE_REVIEW
     * count is low relative to EVERGREEN_TEST count.
     */
    @Test
    public void testPrioritizesEvergreenWhenCodeCountIsLow() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");

        BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
        BuyDecision codeReview = new BuyDecision(Card.Type.CODE_REVIEW);
        BuyDecision evergreen = new BuyDecision(Card.Type.EVERGREEN_TEST);
        EndPhaseDecision endPhase = new EndPhaseDecision(GameState.TurnPhase.BUY);

        ImmutableList<Decision> options = 
            ImmutableList.of(ethereum, codeReview, evergreen, endPhase);

        // Get past ETHEREUM phase
        player.makeDecision(null, options);
        player.makeDecision(null, options);

        // Now EVERGREEN should be prioritized over CODE_REVIEW
        Decision chosen = player.makeDecision(null, options);
        assertEquals(evergreen, chosen);
    }

    /**
     * Tests that multiple calls to makeDecision maintain correct card counts.
     */
    @Test
    public void testMultipleDecisionsWithCardTracking() {
        NewAutomatedPlayer player = new NewAutomatedPlayer("Test Bot");

        BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
        BuyDecision dogecoin = new BuyDecision(Card.Type.DOGECOIN);
        EndPhaseDecision endPhase = new EndPhaseDecision(GameState.TurnPhase.BUY);

        ImmutableList<Decision> options = ImmutableList.of(ethereum, dogecoin, endPhase);

        // Make several decisions - should alternate between ETHEREUM and DOGECOIN
        Decision d1 = player.makeDecision(null, options);
        Decision d2 = player.makeDecision(null, options);
        Decision d3 = player.makeDecision(null, options);

        // First two should be ETHEREUM, third should be DOGECOIN
        assertEquals(ethereum, d1);
        assertEquals(ethereum, d2);
        assertEquals(dogecoin, d3);
    }
}


