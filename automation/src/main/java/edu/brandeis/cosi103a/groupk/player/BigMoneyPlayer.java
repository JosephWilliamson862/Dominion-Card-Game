package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;

import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.cards.Card;

/**
 * Automated {@link Player} that follows the "Big Money" strategy for Automation: The Game.
 * <p>
 * See <b>Milestone 1 instructions.md</b> (repo root), Story 3. Basic strategy: always buy a
 * Framework card if possible; otherwise buy the highest-valued money card that can be afforded.
 * Advanced strategies (expected value, avoid ending game when losing) are optional.
 */
public final class BigMoneyPlayer implements Player {

    private final String name;
    /**
     * Creates a BigMoneyPlayer with the given name
     * @param name the name of the player
     */
    public BigMoneyPlayer(String name) {
        this.name = name;
    }
    /**
     * Returns the name of this player
     * 
     * @return the player's name
     */
    @Override
    public String getName() {
        return name;
    }
    /**
     * Makes a decision following the basic strategy:
     * <ul>
     *  <li> Always buys a framework if available. </li>
     *  <li> If not, buys the highest value money card. </li>
     *  <li> If neither is available, falls back to the first legal option. </li>
     * </ul>
     * 
     * @param state the current GameState
     * @param options the list of legal decisions provided by the Engine
     * @return the chosen Decision to execute 
     * @throws IllegalStateException if no options are provided
     */
    
    @Override
    public Decision makeDecision(GameState state, ImmutableList<Decision> options) {
        // Throws exception if no options
        if (options.isEmpty()) {
            throw new IllegalStateException("No options");
        }
        // Initializes variables to track bestMoneyBuy - the best money buying option and 
        // bestMoneyValue - its value
        BuyDecision bestMoneyBuy = null;
        int bestMoneyValue = -1;

        // Iterate over all options
        for (Decision decision: options) {
            // Ignores non-buy decisions
            if (decision instanceof BuyDecision buy){
                // Gets the card type 
                Card.Type cardType = buy.cardType();

                // If it is framework, buy
                if (cardType == Card.Type.FRAMEWORK){
                    return buy;
                }

                // If money card
                if (cardType.category() == Card.Type.Category.MONEY){
                    // Gets the money value
                    int value = cardType.value();
                    // Tracks highest value found so far
                    if (value > bestMoneyValue) {
                        bestMoneyValue = value;
                        bestMoneyBuy = buy;
                    }
                }
            }
        }

        // If there is a best money card, buy it
        if (bestMoneyBuy != null){
            return bestMoneyBuy;
        }


        // Fallback: if no framework or money card is available, chose first legal option
        return options.get(0);
    }
}
