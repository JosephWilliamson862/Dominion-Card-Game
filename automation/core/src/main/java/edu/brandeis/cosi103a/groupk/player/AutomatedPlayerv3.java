package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Optional;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.ChooseEffectDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.DiscardCardDecision;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;

/**
 * Automated {@link Player} that adapts its buy priorities to the first two
 * opening hands it sees.
 *
 * <p>
 * Behavior summary:
 * <ul>
 * <li>If action plays are available, prefer {@code CODE_REVIEW}; otherwise play
 * the first action offered.</li>
 * <li>In buy phase, attempt to buy {@code FRAMEWORK} first, with one late-game
 * guard that may choose {@code MODULE}/{@code METHOD} instead.</li>
 * <li>If no framework-related choice is taken, buy by priority:
 * {@code ETHEREUM} (up to 2), {@code DOGECOIN} (up to 2),
 * {@code EVERGREEN_TEST} (when not far ahead of {@code CODE_REVIEW}), then
 * {@code CODE_REVIEW}.</li>
 * <li>If no preferred buy exists, end the phase when possible.</li>
 * </ul>
 */
public final class AutomatedPlayerv3 implements Player {

    private final String name;
    // how many of each this player has bought this game
    private int ethereumCount;
    private int cardDrawCount;
    private int evergreenCount;
    private int codeCount;
    private int frameworkCount;
    private int dogeCount;
    // Approximate pressure signal incremented when we play a non-CODE_REVIEW
    // action.
    private int bugsGiven;
    private GameObserver observer;
    private int hackCount;
    private boolean turnOne = true;
    private int discardedToHack = 0;

    /**
     * Creates a NewAutomatedPlayer with the given name.
     *
     * @param name the player's name
     */
    public AutomatedPlayerv3(String name) {
        this(name, null);
    }

    /**
     * Creates a NewAutomatedPlayer with the given name and observer.
     *
     * @param name     the player's name
     * @param observer the game observer
     */
    public AutomatedPlayerv3(String name, GameObserver observer) {
        this.name = name;
        this.observer = observer;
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
     * Chooses a decision from legal options using this player's fixed heuristics.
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
        if (options.get(0) instanceof PlayCardDecision) {
            return playCardChooser(options);
        } else if (options.get(0) instanceof DiscardCardDecision) {
            return discardCardChooser(options);
        } else if (options.get(0) instanceof BuyDecision) {
            return buyCardChooser(options);
        } else if (options.get(0) instanceof ChooseEffectDecision) {
            return chooseEffectChooser(options);
        } else if (options.get(0) instanceof EndPhaseDecision) {
            return options.get(0);
        }
        throw new IllegalStateException("No valid decision type"); 
    }

    private Decision discardCardChooser(ImmutableList<Decision> options) {
        Card.Type.Category[] wantToDiscard = {Card.Type.Category.VICTORY};
        Card.Type[] kindofWantToDiscard = {Card.Type.BITCOIN};
        Card.Type[] discardBackup = {Card.Type.ETHEREUM, Card.Type.EVERGREEN_TEST,  Card.Type.HACK};

        DiscardCardDecision wantChoice = null;
        DiscardCardDecision kindOfChoice = null;
        DiscardCardDecision backupChoice = null;

        for (Decision d : options) {
            if (d instanceof DiscardCardDecision discard) {
                if (Arrays.asList(wantToDiscard).contains(discard.card().type().category())) {
                    if (wantChoice == null) {
                        wantChoice = discard;
                    }
                } else if (Arrays.asList(kindofWantToDiscard).contains(discard.card().type())) {
                    if (kindOfChoice == null) {
                        kindOfChoice = discard;
                    }
                } else if (Arrays.asList(discardBackup).contains(discard.card().type())) {
                    if (backupChoice == null) {
                        backupChoice = discard;
                    }
                }
            }
        }

        if (wantChoice != null) {
            discardedToHack += 1;
            return wantChoice;
        }
        if (kindOfChoice != null) {
            return kindOfChoice;
        }
        if (backupChoice != null) {
            return backupChoice;
        }
        return options.get(options.size() - 1); // last option in case
    }

    private Decision playCardChooser(ImmutableList<Decision> options) {
        for (Decision d : options) {
            if (d instanceof PlayCardDecision action) {
                if (action.card().type() == Card.Type.CODE_REVIEW) {
                    return action;
                }
            }
        }
        for (Decision d : options) {
            if (d instanceof PlayCardDecision action) {
                if (action.card().type() == Card.Type.EVERGREEN_TEST && bugsGiven < 7) {
                    bugsGiven++;
                    return action;
                }
            }
        }
        return options.get(0); // play the first option (maybe an action, maybe a cryptocoin)
    }

    private Decision buyCardChooser(ImmutableList<Decision> options) {

        BuyDecision buyFramework = buyFramework(options);
        if (buyFramework != null) {
            frameworkCount++; // track frameworks
            return buyFramework;
        }

        if (dogeCount < 2) {
            BuyDecision dge = findAndBuyCard(options, Card.Type.DOGECOIN);
            if (dge != null) {
                dogeCount++;
                return dge;
            }
        }

        // seems like hack is bad. will test more later.
        // if (hackCount < 1) {
        //     BuyDecision hack = findAndBuyCard(options, Card.Type.HACK);
        //     if (hack != null) {
        //         hackCount++;
        //         return hack;
        //     }
        // }

        // Prioritize ETHEREUM early to increase buying power.
        if (ethereumCount < 2) {
            BuyDecision eth = findAndBuyCard(options, Card.Type.ETHEREUM);
            if (eth != null) {
                ethereumCount++;
                return eth;
            }
        }

        // Prioritize EVERGREEN if we don't have many compared to CODE_REVIEW
        if (cardDrawCount - codeCount <= 1) {
            BuyDecision evergreen = findAndBuyCard(options, Card.Type.EVERGREEN_TEST);
            if (evergreen != null && evergreenCount < 3) {
                evergreenCount++;
                cardDrawCount++;
                return evergreen;
            }
            BuyDecision ransomware = findAndBuyCard(options, Card.Type.RANSOMWARE);
            if (ransomware != null) {
                cardDrawCount++;
                return ransomware;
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
        // throw error if no buy or end phase options, since that should never happen
        throw new IllegalStateException("No buy or end phase options");
    }

    private Decision chooseEffectChooser(ImmutableList<Decision> options) {
        for (Decision d : options) {
            ChooseEffectDecision.Effect effect = ((ChooseEffectDecision) d).effect();
            if (effect == ChooseEffectDecision.Effect.RANSOMWARE_DISCARD_TWO) {
                return d;
            }
        }
        return options.get(0);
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
        return Optional.ofNullable(this.observer);
    }
}