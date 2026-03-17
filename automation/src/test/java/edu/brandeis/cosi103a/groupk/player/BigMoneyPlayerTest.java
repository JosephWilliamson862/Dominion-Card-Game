package edu.brandeis.cosi103a.groupk.player;


import org.junit.Test;


import com.google.common.collect.ImmutableList;


import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.state.GameState;


import static org.junit.Assert.*;


/**
* Unit tests for {@link BigMoneyPlayer}.
*
* <p>
* These tests verify:
* <ul>
*   <li>The BASIC Big Money strategy behavior</li>
*   <li>Advanced Strategy 1 (Expected Value heuristic)</li>
*   <li>Advanced Strategy 2 (Avoid ending the game if losing)</li>
* </ul>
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
    * BASIC strategy:
    * Tests that the player chooses a FRAMEWORK card if one is available.
    */
   @Test
   public void buysFrameworkWhenAvailable() {
       BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");


       BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);
       BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
       BuyDecision dogecoin = new BuyDecision(Card.Type.DOGECOIN);


       ImmutableList<Decision> options =
               ImmutableList.of(bitcoin, framework, dogecoin);


       Decision chosen = player.makeDecision(null, options);


       assertEquals(framework, chosen);
   }


   /**
    * BASIC strategy:
    * Tests that the player buys the highest-value money card
    * when no FRAMEWORK is available.
    */
   @Test
   public void buysHighestValueMoneyCard() {
       BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");


       BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);
       BuyDecision ethereum = new BuyDecision(Card.Type.ETHEREUM);
       BuyDecision dogecoin = new BuyDecision(Card.Type.DOGECOIN);


       ImmutableList<Decision> options =
               ImmutableList.of(bitcoin, ethereum, dogecoin);


       Decision chosen = player.makeDecision(null, options);


       assertEquals(dogecoin, chosen);
   }


   /**
    * BASIC strategy:
    * Tests fallback behavior when no BuyDecisions are available.
    */
   @Test
   public void fallsBackToFirstOptionIfNoBuyDecisions() {
       BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");


       EndPhaseDecision endPhase =
               new EndPhaseDecision(GameState.TurnPhase.BUY);


       ImmutableList<Decision> options =
               ImmutableList.of(endPhase);


       Decision chosen = player.makeDecision(null, options);


       assertEquals(endPhase, chosen);
   }


   /**
    * BASIC strategy:
    * Tests that when multiple money cards have the same value,
    * the first highest-value card is chosen.
    */
   @Test
   public void buysFirstHighestValueMoneyCardWhenTie() {
       BigMoneyPlayer player = new BigMoneyPlayer("Big Money Bot");


       BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);
       BuyDecision dogecoin1 = new BuyDecision(Card.Type.DOGECOIN);
       BuyDecision dogecoin2 = new BuyDecision(Card.Type.DOGECOIN);


       ImmutableList<Decision> options =
               ImmutableList.of(bitcoin, dogecoin1, dogecoin2);


       Decision chosen = player.makeDecision(null, options);


       assertEquals(dogecoin1, chosen);
   }


   /**
    * ADVANCED STRATEGY 2:
    * Tests that EXPECTED_VALUE_AND_NO_LOSE_END avoids buying
    * the last FRAMEWORK and chooses a MODULE instead.
    */
   @Test
   public void noLoseStrategyAvoidsLastFramework() {
       BigMoneyPlayer player = new BigMoneyPlayer(
               "Careful Bot",
               BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE_AND_NO_LOSE_END
       );


       BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
       BuyDecision module = new BuyDecision(Card.Type.MODULE);


       ImmutableList<Decision> options =
               ImmutableList.of(framework, module);


       Decision chosen = player.makeDecision(null, options);


       assertEquals(module, chosen);
   }


   /**
    * Tests that the randomStrategy factory method creates
    * a valid BigMoneyPlayer instance.
    */
   @Test
   public void randomStrategyCreatesValidPlayer() {
       BigMoneyPlayer player =
               BigMoneyPlayer.randomStrategy("Random Bot");


       assertNotNull(player);
       assertEquals("Random Bot", player.getName());
   }
   @Test
   public void strategyDoesNotChangeBetweenDecisions() {
       BigMoneyPlayer player = new BigMoneyPlayer(
           "Stable Bot",
           BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE
       );


       BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
       BuyDecision dogecoin = new BuyDecision(Card.Type.DOGECOIN);


       ImmutableList<Decision> options =
       ImmutableList.of(framework, dogecoin);


       Decision first = player.makeDecision(null, options);
       Decision second = player.makeDecision(null, options);


       assertEquals(first, second);
   }
   @Test
   public void advancedStrategyFallsBackWhenNoBuyDecisions() {
       BigMoneyPlayer player = new BigMoneyPlayer(
           "Safe Bot",
           BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE
       );


       EndPhaseDecision endPhase =
           new EndPhaseDecision(GameState.TurnPhase.BUY);


       ImmutableList<Decision> options =
           ImmutableList.of(endPhase);


       Decision chosen = player.makeDecision(null, options);


       assertEquals(endPhase, chosen);
   }
   @Test
    public void expectedValueDelaysFrameworkEarlyGame() {
        BigMoneyPlayer player = new BigMoneyPlayer(
            "EV Bot",
            BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE
        );

        BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
        BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);

        ImmutableList<Decision> options =
        ImmutableList.of(framework, bitcoin);

        Decision chosen = player.makeDecision(null, options);

        // Should prefer money early instead of framework
    assertEquals(bitcoin, chosen);
    }
    @Test
    public void expectedValueEventuallyBuysFramework() {
        BigMoneyPlayer player = new BigMoneyPlayer(
            "EV Bot",
            BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE
        );

        BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
        BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);

        ImmutableList<Decision> options =
        ImmutableList.of(framework, bitcoin);

        Decision chosen = null;

        // Simulate multiple turns
        for (int i = 0; i < 10; i++) {
            chosen = player.makeDecision(null, options);
        }

        // Eventually should switch to framework
        assertEquals(framework, chosen);
    }
    @Test
    public void expectedValueFallsBackToFrameworkWithoutGoodMoney() {
        BigMoneyPlayer player = new BigMoneyPlayer(
            "EV Bot",
            BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE
        );

        BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
        BuyDecision weakMoney = new BuyDecision(Card.Type.BITCOIN); // adjust if needed

        ImmutableList<Decision> options =
        ImmutableList.of(framework, weakMoney);

        // Force multiple calls to bypass early phase
        for (int i = 0; i < 10; i++) {
            player.makeDecision(null, options);
        }

        Decision chosen = player.makeDecision(null, options);

        assertEquals(framework, chosen);
    }
    @Test
    public void noLoseStrategyAvoidsFrameworkWhenBehind() {
        BigMoneyPlayer player = new BigMoneyPlayer(
            "Careful Bot",
            BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE_AND_NO_LOSE_END
        );

        BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
        BuyDecision module = new BuyDecision(Card.Type.MODULE);

        ImmutableList<Decision> options =
        ImmutableList.of(framework, module);

        Decision chosen = player.makeDecision(null, options);

        assertEquals(module, chosen);
    }
    @Test
        public void basicNeverDelaysFramework() {
        BigMoneyPlayer player = new BigMoneyPlayer("Basic Bot");

        BuyDecision framework = new BuyDecision(Card.Type.FRAMEWORK);
        BuyDecision bitcoin = new BuyDecision(Card.Type.BITCOIN);

        ImmutableList<Decision> options =
        ImmutableList.of(framework, bitcoin);

        Decision chosen = player.makeDecision(null, options);

        assertEquals(framework, chosen);
    }
}
