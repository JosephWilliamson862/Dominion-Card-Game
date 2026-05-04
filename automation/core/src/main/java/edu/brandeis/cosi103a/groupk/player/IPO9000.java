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
 * Automated {@link Player} that adapts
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
public final class IPO9000 implements Player {

    private final String name;
    private int frameworkCount;
    private GameObserver observer;
    private int testCount;
    private int ipoCount;
    private boolean ipoExists = false;
    private boolean inFallbackMode = false;
    private Player fallback;


    /**
     * Creates a NewAutomatedPlayer with the given name.
     *
     * @param name the player's name
     */
    public IPO9000(String name) {
        this(name, null);
    }

    /**
     * Creates a NewAutomatedPlayer with the given name and observer.
     *
     * @param name     the player's name
     * @param observer the game observer
     */
    public IPO9000(String name, GameObserver observer) {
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

        // If we've already switched to fallback mode, delegate all future decisions.
        if (inFallbackMode) {
            return fallback.makeDecision(state, options, reason);
        }

        if (!ipoExists) {
                // Detect condition: we see a DAILY_SCRUM play option or EVERGREEN_TEST buy option
                // while IPO buy is not present -> switch to fallback (AutomatedPlayerv3) and delegate.
                boolean seesDailyScrum = false;
                boolean seesEvergreen = false;
                boolean seesIpo = false;
            for (Decision d : options) {
                if (d instanceof BuyDecision buy) {
                    if (buy.cardType() == Card.Type.EVERGREEN_TEST) {
                        seesEvergreen = true;
                    } else if (buy.cardType() == Card.Type.DAILY_SCRUM) {
                        seesDailyScrum = true;
                    } else if (buy.cardType() == Card.Type.IPO) {
                        seesIpo = true;
                        ipoExists = true; // if we see IPO as a buy option even once, we know it exists and won't switch to fallback
                    }
                }
            }
            if ((seesDailyScrum || seesEvergreen) && !seesIpo) {
            inFallbackMode = true;
            fallback = new AutomatedPlayerv3(name + "-fallback", observer);
            return fallback.makeDecision(state, options, reason);
            }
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
        Card.Type.Category[] wantToDiscard = { Card.Type.Category.VICTORY };
        Card.Type[] kindofWantToDiscard = { Card.Type.BITCOIN };
        Card.Type[] discardBackup = { Card.Type.ETHEREUM, Card.Type.EVERGREEN_TEST};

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
        // First priority: IPO
        for (Decision d : options) {
            if (d instanceof PlayCardDecision action) {
                if (action.card().type() == Card.Type.IPO) {
                    return action;
                }
            }
        }
        // Second priority: CODE_REVIEW
        for (Decision d : options) {
            if (d instanceof PlayCardDecision action) {
                if (action.card().type() == Card.Type.CODE_REVIEW) {
                    return action;
                }
            }
        }
        return options.get(0); // play the first option (maybe whatever action is left, maybe a cryptocoin)
    }

    private Decision buyCardChooser(ImmutableList<Decision> options) {

        BuyDecision buyFramework = buyFramework(options);
        if (buyFramework != null) {
            frameworkCount++; // track frameworks
            return buyFramework;
        }

        // buy DODGECOIN after many turns
        BuyDecision doge = findAndBuyCard(options, Card.Type.DOGECOIN);
        if (doge != null && ipoCount > 5) {
            return doge;
        }

        // buy a single test if available, since it can be very good and we only want one
        if (testCount < 1) {
            BuyDecision test = findAndBuyCard(options, Card.Type.EVERGREEN_TEST);
            if (test != null) {
                testCount++;
                return test;
            }
        }

        // always buy ipo
        BuyDecision ipo = findAndBuyCard(options, Card.Type.IPO);
        if (ipo != null) {
            ipoCount++;
            return ipo;
        }
        
        // buy eth if we cant do anything else
        BuyDecision eth = findAndBuyCard(options, Card.Type.ETHEREUM);
        if (eth != null) {
            return eth;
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

        if (frameworkLeft == 1 && frameworkCount < 4) {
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