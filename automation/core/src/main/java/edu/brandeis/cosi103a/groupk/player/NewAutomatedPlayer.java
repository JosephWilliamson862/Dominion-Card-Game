/** Automated player with an enhanced strategy beyond basic Big Money: plays action cards and makes smarter buy decisions. */

package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Optional;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;

/**
 * Automated {@link Player} that follows the "Big Money" strategy for
 * Automation: The Game.
 *
 * <p>
 * Supported strategies:
 * <ul>
 * <li><b>BASIC</b>: Always buy a FRAMEWORK if possible; otherwise buy the
 * highest-value money card.</li>
 * <li><b>EXPECTED_VALUE</b>: Delay buying FRAMEWORKs until the deck has
 * sufficient money-buying power.</li>
 * <li><b>EXPECTED_VALUE_AND_NO_LOSE_END</b>: In addition to EXPECTED_VALUE,
 * avoid buying the final FRAMEWORK if it would end the game while losing.</li>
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
    private int dogeCount;
    private int bugsGiven;

    /**
     * Creates a NewAutomatedPlayer with the given name and strategy.
     *
     * @param name     the player's name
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
     * @param state   the current game state
     * @param options the list of legal decisions
     * @return the chosen decision
     * @throws IllegalStateException if no options are provided
     */
    @Override
    public Decision makeDecision(GameState state,
            ImmutableList<Decision> options,
            Optional<Event> reason) {

        if (options.isEmpty()) {
            throw new IllegalStateException("No options");
        }

        return decision(options);
    }

    public Decision makeDecision(GameState state,
                                 ImmutableList<Decision> options) {
        return makeDecision(state, options, Optional.empty());
    }

    /**
     * Implements Advanced Strategy 2 (Avoid ending the game if losing).
     *
     * <p>
     * If purchasing the last FRAMEWORK could end the game, prefer MODULE or
     * METHOD cards instead, falling back to EXPECTED_VALUE logic otherwise.
     */
    private Decision decision(ImmutableList<Decision> options) {
        if (options.stream().anyMatch(d -> d instanceof PlayCardDecision)) {
            PlayCardDecision firstAction = null;

            for (Decision d : options) {
                if (d instanceof PlayCardDecision action) {
                    if (action.card().type() == Card.Type.CODE_REVIEW) {
                        return action;
                    }
                    if (firstAction == null) {
                        firstAction = action;
                        bugsGiven++; // this means we played an evergreen test
                    }
                }
            }

            return firstAction;
        }

        // if we pass that we're in the buy phase

        BuyDecision buyFramework = buyFramework(options);
        if (buyFramework != null) {
            frameworkCount++; // track frameworks
            return buyFramework;
        }

        // Prioritize ETH early to increase buying power
        if (ethereumCount < 2) {
            BuyDecision eth = findAndBuyCard(options, Card.Type.ETHEREUM);
            if (eth != null) {
                ethereumCount++;
                return eth;
            }
        }

        if (dogeCount < 2) {
            BuyDecision dge = findAndBuyCard(options, Card.Type.DOGECOIN);
            if (dge != null) {
                dogeCount++;
                return dge;
            }
        }

        // Prioritize EVERGREEN if we don't have many compared to CODE_REVIEW
        if (evergreenCount - codeCount <= 1) {
            BuyDecision evergreen = findAndBuyCard(options, Card.Type.EVERGREEN_TEST);
            if (evergreen != null) {
                evergreenCount++;
                return evergreen;
            }
        }

        // Buy CODE_REVIEW if available
        BuyDecision code = findAndBuyCard(options, Card.Type.CODE_REVIEW);
        if (code != null) {
            codeCount++;
            return code;
        }
        for (Decision d : options) {
            if (d instanceof EndPhaseDecision end) {
                return end; // dont want to buy anything bad
            }
        }
        System.out.println("what??");
        return options.get(options.size() - 1); // last option in case
    }

    private BuyDecision buyFramework(ImmutableList<Decision> options) {
        long frameworkLeft = countCardType(options, Card.Type.FRAMEWORK);

        if (frameworkLeft == 1 && frameworkCount < 4 && bugsGiven > 7) {
            return findAndBuyCard(options, Card.Type.MODULE, Card.Type.METHOD);
        } else {
            // buy frameworks if not "losing"
            return findAndBuyCard(options, Card.Type.FRAMEWORK);
        }
    }

    /**
     * Find a BuyDecision for any of the given card types.
     */
    private BuyDecision findAndBuyCard(ImmutableList<Decision> options, Card.Type... types) {
        return (BuyDecision) options.stream()
                .filter(d -> d instanceof BuyDecision buy && Arrays.asList(types).contains(buy.cardType()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Count how many of a given card type are available in the options.
     */
    private long countCardType(ImmutableList<Decision> options, Card.Type type) {
        return options.stream()
                .filter(d -> d instanceof BuyDecision)
                .map(d -> ((BuyDecision) d).cardType())
                .filter(t -> t == type)
                .count();
    }

    @Override
    public Optional<GameObserver> getObserver() {
        return Optional.empty();
    }
}