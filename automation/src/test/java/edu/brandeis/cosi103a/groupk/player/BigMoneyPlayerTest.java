package edu.brandeis.cosi103a.groupk.player;

import org.junit.Test;

import com.google.common.collect.ImmutableList;

import edu.brandeis.cosi.atg.decisions.*;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.cards.Card;
import static org.junit.Assert.*;


/**
 * Unit tests for {@link BigMoneyPlayer}.
 * 
 * Tests the "Big Money" basic strategy:
 * - Always buy a FRAMEWORK if available
 * - Otherwise, buy the highest-value money card
 * - Fallback to the first legal option if no buy decisions are available
 */
public class BigMoneyPlayerTest {

     /**
     * Tests that the getName() method returns the name set in the constructor.
     */
    @Test
    public void testGetName() {
        BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");
        assertEquals("Big Money Bot", player.getName());
    }

    /**
     * Tests that the player chooses a FRAMEWORK card if one is available among buy options.
     */
    @Test
    public void buysFrameworkWhenAvailable() {
        BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");

        // Create a list of buy decisions including a FRAMEWORK
        BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);
        BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
        BuyDecision dogecoin = new BuyDecision(Card.Type.DOGECOIN);

        ImmutableList<Decision> options =
                ImmutableList.of(bitcoin, framework, dogecoin);

        // Player should choose FRAMEWORK over all other money cards
        Decision chosen = player.makeDecision(null, options);

        assertEquals(framework, chosen);
    }

    /**
     * Tests that if no FRAMEWORK is available, the player chooses the highest-value money card.
     */
    @Test
    public void buysHighestValueMoneyCard() {
        BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");

    
        BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);
        BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
        BuyDecision dogecoin = new BuyDecision(Card.Type.DOGECOIN);

        ImmutableList<Decision> options =
                ImmutableList.of(bitcoin, ethereum, dogecoin);

        // Player should choose DOGECOIN (value 3) as the highest money card      
        Decision chosen = player.makeDecision(null, options);

        assertEquals(dogecoin, chosen);
    }

    /**
     * Tests that if no BuyDecisions are available, the player falls back to the first legal option.
     */
    @Test
    public void fallsBackToFirstOptionIfNoBuyDecisions() {
        BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");

        EndPhaseDecision endPhase = new EndPhaseDecision(GameState.TurnPhase.BUY);

        ImmutableList<Decision> options =
                ImmutableList.of(endPhase);

        // Player should return the only option available
        Decision chosen = player.makeDecision(null, options);

        assertEquals(endPhase, chosen);
    }

    /**
    * Tests the scenario where multiple money cards have the same highest value.
    * The player should choose the first one in the list with the highest value.
    */
    @Test
    public void buysFirstHighestValueMoneyCardWhenTie() {
        BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");

        // Both DOGECOIN and another DOGECOIN are present
        BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);
        BuyDecision dogecoin1 = new BuyDecision(Card.Type.DOGECOIN);
        BuyDecision dogecoin2 = new BuyDecision(Card.Type.DOGECOIN);

        // Place dogecoin2 after dogecoin1 to test that first occurrence is chosen
        ImmutableList<Decision> options = ImmutableList.of(bitcoin, dogecoin1, dogecoin2);

        Decision chosen = player.makeDecision(null, options);

        // The player should pick the first DOGECOIN
        assertEquals(dogecoin1, chosen);
    }   
}