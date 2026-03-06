package edu.brandeis.cosi103a.groupk.player;

import java.util.Random;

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
public final class BigMoneyPlayer implements Player {

    /**
     * Enumeration of supported Big Money strategies.
     */
    public enum BigMoneyStrategy {
        BASIC,
        EXPECTED_VALUE,
        EXPECTED_VALUE_AND_NO_LOSE_END
    }

    private final String name;
    private final BigMoneyStrategy strategy;
    private int frameworkCount; // Track FRAMEWORKs to avoid losing 
    private int frameworkCountdown; // Track how many money cards we've bought to delay frames in expected value strategy

    /**
     * Creates a BigMoneyPlayer with the given name using the BASIC strategy.
     *
     * @param name the player's name
     */
    public BigMoneyPlayer(String name) {
        this(name, BigMoneyStrategy.BASIC);
    }

    /**
     * Creates a BigMoneyPlayer with the given name and strategy.
     *
     * @param name     the player's name
     * @param strategy the strategy this player will use
     */
    public BigMoneyPlayer(String name, BigMoneyStrategy strategy) {
        this.name = name;
        this.strategy = strategy;
    }

    /**
     * Creates a BigMoneyPlayer with a randomly chosen strategy.
     *
     * @param name the player's name
     * @return a BigMoneyPlayer with a randomly selected strategy
     */
    public static BigMoneyPlayer randomStrategy(String name) {
        BigMoneyStrategy[] values = BigMoneyStrategy.values();
        BigMoneyStrategy chosen = values[new Random().nextInt(values.length)];
        return new BigMoneyPlayer(name, chosen);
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
            ImmutableList<Decision> options) {

        if (options.isEmpty()) {
            throw new IllegalStateException("No options");
        }

        return switch (strategy) {
            case BASIC ->
                basicDecision(options);
            case EXPECTED_VALUE ->
                expectedValueDecision(options);
            case EXPECTED_VALUE_AND_NO_LOSE_END ->
                expectedValueNoLoseDecision(options);
        };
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
                    frameworkCount++;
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
            frameworkCountdown++;
            System.out.println("framework countdown: " + frameworkCountdown);
            return bestMoneyBuy;
        }

        return options.get(0);
    }

    /**
     * Implements Advanced Strategy 1 (Expected Value heuristic).
     *
     * <p>
     * Frameworks are delayed until high-value money cards are available,
     * prioritizing deck purchasing power early in the game.
     */
    private Decision expectedValueDecision(ImmutableList<Decision> options) {
        boolean hasHighValueMoney = options.stream()
                .filter(d -> d instanceof BuyDecision)
                .map(d -> ((BuyDecision) d).cardType())
                .anyMatch(t -> t == Card.Type.BITCOIN || t == Card.Type.ETHEREUM);

        if (!hasHighValueMoney || frameworkCountdown > 8) { // lets buy 8 peices of money before any frames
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

    /**
     * Implements Advanced Strategy 2 (Avoid ending the game if losing).
     *
     * <p>
     * If purchasing the last FRAMEWORK could end the game, prefer MODULE or
     * METHOD cards instead, falling back to EXPECTED_VALUE logic otherwise.
     */
    private Decision expectedValueNoLoseDecision(
            ImmutableList<Decision> options) {

        long frameworksLeft = options.stream()
                .filter(d -> d instanceof BuyDecision)
                .map(d -> ((BuyDecision) d).cardType())
                .filter(t -> t == Card.Type.FRAMEWORK)
                .count();

        if (frameworksLeft == 1 && frameworkCount < 4) { // small framework count indicates we are likely losing
            for (Decision decision : options) {
                if (decision instanceof BuyDecision buy) {
                    Card.Type type = buy.cardType();
                    if (type == Card.Type.MODULE
                            || type == Card.Type.METHOD) {
                        return buy;
                    }
                }
            }
        }
        return expectedValueDecision(options);
    }
}
