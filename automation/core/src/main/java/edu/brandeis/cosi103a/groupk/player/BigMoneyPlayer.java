/** Automated player that follows the Big Money strategy: buy the most expensive treasure and victory cards each turn. */

package edu.brandeis.cosi103a.groupk.player;

import java.util.Random;
import java.util.Optional;

import com.google.common.collect.ImmutableList;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.event.*;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;

/**
 * Automated {@link Player} that follows variations of the "Big Money" strategy.
 *
 * <p>
 * Strategies:
 * <ul>
 * <li><b>BASIC</b>: Always buy a FRAMEWORK if possible; otherwise buy the highest-value money card.</li>
 * <li><b>EXPECTED_VALUE</b>: Approximation of expected value. Delays buying FRAMEWORKs early in favor of money cards.</li>
 * <li><b>EXPECTED_VALUE_AND_NO_LOSE_END</b>: Adds logic to avoid buying the final FRAMEWORK if likely losing.</li>
 * </ul>
 *
 * <p>
 * NOTE: Expected value is approximated using a heuristic (early-game money accumulation),
 * since full deck state is not available.
 */
public final class BigMoneyPlayer implements Player {

    public enum BigMoneyStrategy {
        BASIC,
        EXPECTED_VALUE,
        EXPECTED_VALUE_AND_NO_LOSE_END
    }

    private final String name;
    private final BigMoneyStrategy strategy;
    private GameObserver observer;

    // Tracks how many frameworks this player has bought
    private int frameworkCount = 0;

    // Tracks early-game money purchases (used for EV heuristic)
    private int earlyGameMoneyBuys = 0;

    /**
     * Creates a BigMoneyPlayer using BASIC strategy.
     */
    public BigMoneyPlayer(String name) {
        this(name, BigMoneyStrategy.BASIC);
        
    }
    /**
     * Creates a BigMoneyPlayer with an observer and using BASIC strategy.
     */
    public BigMoneyPlayer(String name, GameObserver observer) {
        this(name, BigMoneyStrategy.BASIC);
        this.observer = observer;
    }

    /**
     * Creates a BigMoneyPlayer with a specific strategy.
     */
    public BigMoneyPlayer(String name, BigMoneyStrategy strategy) {
        this.name = name;
        this.strategy = strategy;
    }

    /**
     * Creates a BigMoneyPlayer with an observer and a specific strategy.
     */
    public BigMoneyPlayer(String name, BigMoneyStrategy strategy, GameObserver observer) {
        this.name = name;
        this.strategy = strategy;
        this.observer = observer;
    }

    /**
     * Creates a BigMoneyPlayer with a randomly selected strategy.
     */
    public static BigMoneyPlayer randomStrategy(String name) {
        BigMoneyStrategy[] values = BigMoneyStrategy.values();
        BigMoneyStrategy chosen = values[new Random().nextInt(values.length)];
        return new BigMoneyPlayer(name, chosen);
    }
    /**
     * Creates a BigMoneyPlayer with a randomly selected strategy and an observer.
     */
    public static BigMoneyPlayer randomStrategy(String name, GameObserver observer) {
        BigMoneyStrategy[] values = BigMoneyStrategy.values();
        BigMoneyStrategy chosen = values[new Random().nextInt(values.length)];
        return new BigMoneyPlayer(name, chosen, observer);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Decision makeDecision(GameState state,
            ImmutableList<Decision> options,
            Optional<Event> reason) {
        if (options.isEmpty()) {
            throw new IllegalStateException("No options");
        }

        return switch (strategy) {
            case BASIC -> basicDecision(options);
            case EXPECTED_VALUE -> expectedValueDecision(options);
            case EXPECTED_VALUE_AND_NO_LOSE_END -> expectedValueNoLoseDecision(options);
        };
    }

    public Decision makeDecision(GameState state,
                                 ImmutableList<Decision> options) {
        return makeDecision(state, options, Optional.empty());
    }

    @Override
    public Optional<GameObserver> getObserver() {
        return Optional.ofNullable(this.observer);
    }

    /**
     * BASIC strategy: always buy framework if available, else best money.
     */
    private Decision basicDecision(ImmutableList<Decision> options) {
        BuyDecision frameworkBuy = null;
        BuyDecision bestMoneyBuy = null;
        int bestMoneyValue = -1;

        for (Decision decision : options) {
            if (decision instanceof BuyDecision buy) {
                Card.Type type = buy.cardType();

                if (type == Card.Type.FRAMEWORK) {
                    frameworkBuy = buy;
                }

                if (type.category() == Card.Type.Category.MONEY) {
                    int value = type.value();
                    if (value > bestMoneyValue) {
                        bestMoneyValue = value;
                        bestMoneyBuy = buy;
                    }
                }
            }
        }

        if (frameworkBuy != null) {
            frameworkCount++;
            return frameworkBuy;
        }

        if (bestMoneyBuy != null) {
            return bestMoneyBuy;
        }

        return options.get(0);
    }

    /**
     * EXPECTED VALUE strategy (heuristic).
     *
     * Delays buying frameworks early while strong money cards are available.
     */
    private Decision expectedValueDecision(ImmutableList<Decision> options) {
        BuyDecision frameworkBuy = null;
        BuyDecision bestMoneyBuy = null;
        int bestMoneyValue = -1;

        for (Decision decision : options) {
            if (decision instanceof BuyDecision buy) {
                Card.Type type = buy.cardType();

                if (type == Card.Type.FRAMEWORK) {
                    frameworkBuy = buy;
                }

                if (type.category() == Card.Type.Category.MONEY) {
                    int value = type.value();
                    if (value > bestMoneyValue) {
                        bestMoneyValue = value;
                        bestMoneyBuy = buy;
                    }
                }
            }
        }

        boolean hasHighValueMoney =
                bestMoneyBuy != null &&
                (bestMoneyBuy.cardType() == Card.Type.BITCOIN ||
                 bestMoneyBuy.cardType() == Card.Type.ETHEREUM);

        // 🚀 Early-game: prioritize money (fixes your bug)
        if (frameworkBuy != null && earlyGameMoneyBuys < 7 && hasHighValueMoney) {
            if (bestMoneyBuy != null) {
                earlyGameMoneyBuys++;
                return bestMoneyBuy;
            }
        }

        // ✅ Transition to frameworks
        if (frameworkBuy != null) {
            frameworkCount++;
            return frameworkBuy;
        }

        if (bestMoneyBuy != null) {
            return bestMoneyBuy;
        }

        return options.get(0);
    }

    /**
     * EXPECTED VALUE + NO LOSE END strategy.
     *
     * Avoids buying a framework in situations where it may end the game
     * and the player is likely losing (approximated).
     */
    private Decision expectedValueNoLoseDecision(ImmutableList<Decision> options) {

        BuyDecision frameworkBuy = null;
        BuyDecision moduleOrMethod = null;

        for (Decision decision : options) {
            if (decision instanceof BuyDecision buy) {
                Card.Type type = buy.cardType();

                if (type == Card.Type.FRAMEWORK) {
                    frameworkBuy = buy;
                }

                if (type == Card.Type.MODULE || type == Card.Type.METHOD) {
                    moduleOrMethod = buy;
                }
            }
        }

        // ⚠️ Approximation: avoid framework if we have very few (likely losing)
        if (frameworkBuy != null && frameworkCount < 3 && moduleOrMethod != null) {
            return moduleOrMethod;
        }

        // Otherwise use expected value logic
        return expectedValueDecision(options);
    }
}