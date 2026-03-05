package edu.brandeis.cosi103a.groupk.player;


import com.google.common.collect.ImmutableList;


import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;


/**
* Automated {@link Player} that follows the "Big Money" strategy for
* Automation: The Game.
*
* <p>
* Supported strategies:
* <ul>
*   <li><b>BASIC</b>: Always buy a FRAMEWORK if possible; otherwise buy the
*       highest-value money card.</li>
*   <li><b>EXPECTED_VALUE</b>: Delay buying FRAMEWORKs until the deck has
*       sufficient money-buying power.</li>
*   <li><b>EXPECTED_VALUE_AND_NO_LOSE_END</b>: In addition to EXPECTED_VALUE,
*       avoid buying the final FRAMEWORK if it would end the game while losing.</li>
* </ul>
*
* <p>
* The strategy is chosen at construction time and remains fixed for the
* duration of the game.
*/
public final class NewAutomatedPlayer implements Player {



   private final String name;
   // how many of each this player has bought this game
   private int ethereumCount;
   private int evergreenCount;
   private int codeCount;
   private int frameworkCount; // Track FRAMEWORKs to avoid losing by buying the last one
   private int bugsGiven;
   // prices
   private final int SILVERPRICE = Card.Type.ETHEREUM.value(); // 3
   private final int EVERGREENPRICE = Card.Type.EVERGREEN_TEST.value(); // 5
   private final int CODEPRICE = Card.Type.CODE_REVIEW.value(); // 3


   /**
    * Creates a NewAutomatedPlayer with the given name and strategy.
    *
    * @param name the player's name
    * @param strategy the strategy this player will use
    */
   public NewAutomatedPlayer(String name) {
       this.name = name;
   }

   /**
    * Returns the name of this player.
    *
    * @return the player's name
    */
   @Override
   public String getName() {
       return name;
   }


   /**
    * Chooses a decision from the list of legal options provided by the Engine,
    * according to the configured Big Money strategy.
    *
    * @param state the current game state
    * @param options the list of legal decisions
    * @return the chosen decision
    * @throws IllegalStateException if no options are provided
    */
   @Override
   public Decision makeDecision(GameState state,
                                ImmutableList<Decision> options) {


       if (options.isEmpty()) {
           throw new IllegalStateException("No options");
       }

       return expectedValueNoLoseDecision(options);
   }

   /**
    * Implements the BASIC Big Money strategy.
    */
   private Decision basicDecision(ImmutableList<Decision> options) {
       BuyDecision bestMoneyBuy = null;
       int bestMoneyValue = -1;


       for (Decision decision : options) {
           if (decision instanceof BuyDecision buy) {
               Card.Type cardType = buy.cardType();


               if (cardType == Card.Type.FRAMEWORK) {
                   return buy;
               }


               if (cardType.category() == Card.Type.Category.MONEY) {
                   int value = cardType.value();
                   if (value > bestMoneyValue) {
                       bestMoneyValue = value;
                       bestMoneyBuy = buy;
                   }
               }
           }
       }


       if (bestMoneyBuy != null) {
           return bestMoneyBuy;
       }


       return options.get(0);
   }

   /**
    * Implements Advanced Strategy 2 (Avoid ending the game if losing).
    *
    * <p>
    * If purchasing the last FRAMEWORK could end the game, prefer MODULE or
    * METHOD cards instead, falling back to EXPECTED_VALUE logic otherwise.
    */
   private Decision expectedValueNoLoseDecision(
           ImmutableList<Decision> options) {

    BuyDecision buyFramework = buyFramework(options);
    if (buyFramework != null) {
        return buyFramework;
    }

       boolean hasEth =
               options.stream()
                      .filter(d -> d instanceof BuyDecision)
                      .map(d -> ((BuyDecision) d).cardType())
                      .anyMatch(t -> t == Card.Type.DOGECOIN);


       if (!hasEth) {
           return basicDecision(options);
       }


       BuyDecision bestMoneyBuy = null;
       int bestMoneyValue = -1;

       for (Decision decision : options) {
           if (decision instanceof BuyDecision buy) {
               Card.Type type = buy.cardType();
               if (type.category() == Card.Type.Category.MONEY) {
                   int value = type.value();
                   if (value > bestMoneyValue) {
                       bestMoneyValue = value;
                       bestMoneyBuy = buy;
                   }
               }
           }
       }


       if (bestMoneyBuy != null) {
           return bestMoneyBuy;
       }


       return basicDecision(options);
   }

   private BuyDecision buyFramework(ImmutableList<Decision> options) {
   long frameworkLeft =
               options.stream()
                      .filter(d -> d instanceof BuyDecision)
                      .map(d -> ((BuyDecision) d).cardType())
                      .filter(t -> t == Card.Type.FRAMEWORK)
                      .count();


       if (frameworkLeft == 1 && frameworkCount < 4 && bugsGiven < 7) { // 7 bugs override one framework that we haven't been able to buy; this avoids ties too
           for (Decision decision : options) {
               if (decision instanceof BuyDecision buy) {
                   Card.Type type = buy.cardType();
                   if (type == Card.Type.MODULE
                    || type == Card.Type.METHOD) {
                       return buy;
                   }
               }
           }
       } else { // buy frameworks if not "losing"
        for (Decision decision : options) {
               if (decision instanceof BuyDecision buy) {
                   Card.Type type = buy.cardType();
                    if (type == Card.Type.FRAMEWORK) {
                        return buy;
                    }
                }
            }
        }
    return null;
    }  
}