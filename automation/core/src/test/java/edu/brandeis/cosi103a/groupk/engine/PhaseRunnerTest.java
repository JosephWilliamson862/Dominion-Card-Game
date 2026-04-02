package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.effects.CardEffectHandler;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PhaseRunner}.
 */
public class PhaseRunnerTest {

    private Supply supply;
    private DecisionHandler decisionHandler;
    private GameStateBuilder stateBuilder;
    private CardEffectHandler cardEffectHandler;
    private PhaseRunner phaseRunner;
    private TurnState turnState;

    @Before
    public void setUp() {
        supply = new Supply();
        supply.init(2);
        decisionHandler = new DecisionHandler();
        stateBuilder = new GameStateBuilder();
        cardEffectHandler = new CardEffectHandler(supply, decisionHandler, stateBuilder);
        phaseRunner = new PhaseRunner(supply, decisionHandler, cardEffectHandler, stateBuilder, null);
        turnState = new TurnState();
        turnState.reset();
    }

    private PlayerState playerWithHand(Card... cards) {
        PlayerState ps = new PlayerState(new Random(42));
        for (Card c : cards) {
            ps.addToDiscard(c);
        }
        ps.drawCards(cards.length);
        return ps;
    }

    @Test
    public void runActionPhaseEndsImmediatelyOnEndPhaseDecision() throws PlayerViolationException {
        Player endPhasePlayer = new Player() {
            @Override
            public String getName() {
                return "Ender";
            }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> options,
                                         Optional<Event> reason) {
                return options.get(options.size() - 1);
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        PlayerState current = new PlayerState(new Random(42));
        List<PlayerState> states = new ArrayList<>();
        states.add(current);

        phaseRunner.runActionPhase(endPhasePlayer, turnState, List.of(endPhasePlayer), states, 0);

        assertEquals(1, turnState.getAvailableActions());
        assertTrue(turnState.getInPlay().isEmpty());
    }

    @Test
    public void runActionPhasePlaysActionCardAndMovesItToInPlay() throws PlayerViolationException {
        Card codeReview = supply.take(Card.Type.CODE_REVIEW, null, null, "");
        assertNotNull(codeReview);
        PlayerState current = playerWithHand(codeReview);
        List<PlayerState> states = new ArrayList<>();
        states.add(current);

        Player playActionThenEnd = new Player() {
            @Override
            public String getName() {
                return "ActionPlayer";
            }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> options,
                                         Optional<Event> reason) {
                for (Decision option : options) {
                    if (option instanceof PlayCardDecision) {
                        return option;
                    }
                }
                for (Decision option : options) {
                    if (option instanceof EndPhaseDecision) {
                        return option;
                    }
                }
                throw new IllegalStateException("No action or end-phase decision available.");
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        phaseRunner.runActionPhase(playActionThenEnd, turnState, List.of(playActionThenEnd), states, 0);

        assertFalse(current.getHand().contains(codeReview));
        assertTrue(turnState.getInPlay().contains(codeReview));
    }

    @Test
    public void runMoneyPhasePlaysMoneyCardAndAddsSpendableMoney() throws PlayerViolationException {
        Card bitcoin = supply.take(Card.Type.BITCOIN, null, null, "");
        assertNotNull(bitcoin);
        PlayerState current = playerWithHand(bitcoin);

        Player playMoneyThenEnd = new Player() {
            @Override
            public String getName() {
                return "MoneyPlayer";
            }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> options,
                                         Optional<Event> reason) {
                for (Decision option : options) {
                    if (option instanceof PlayCardDecision) {
                        return option;
                    }
                }
                return options.get(options.size() - 1);
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        phaseRunner.runMoneyPhase(playMoneyThenEnd, turnState, current);

        assertTrue(turnState.getInPlay().contains(bitcoin));
        assertEquals(bitcoin.type().value(), turnState.getSpendableMoney());
    }

    @Test
    public void runMoneyPhaseStillPromptsForEndPhaseAfterLastMoneyCard() throws PlayerViolationException {
        Card bitcoin = supply.take(Card.Type.BITCOIN, null, null, "");
        assertNotNull(bitcoin);
        PlayerState current = playerWithHand(bitcoin);
        final int[] decisionsMade = {0};

        Player playThenExplicitlyEnd = new Player() {
            @Override
            public String getName() {
                return "PromptCheckPlayer";
            }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> options,
                                         Optional<Event> reason) {
                decisionsMade[0]++;
                for (Decision option : options) {
                    if (option instanceof PlayCardDecision) {
                        return option;
                    }
                }
                for (Decision option : options) {
                    if (option instanceof EndPhaseDecision) {
                        return option;
                    }
                }
                throw new IllegalStateException("Expected end-phase option.");
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        phaseRunner.runMoneyPhase(playThenExplicitlyEnd, turnState, current);

        assertEquals(2, decisionsMade[0]);
        assertTrue(current.getHand().isEmpty());
        assertTrue(turnState.getInPlay().contains(bitcoin));
    }

    @Test
    public void runBuyPhaseBuysCardAndDecrementsBuys() throws PlayerViolationException {
        Player firstBuyThenEnd = new Player() {
            @Override
            public String getName() {
                return "Buyer";
            }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> options,
                                         Optional<Event> reason) {
                for (Decision option : options) {
                    if (option instanceof BuyDecision) {
                        return option;
                    }
                }
                return options.get(options.size() - 1);
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        PlayerState current = new PlayerState(new Random(42));
        turnState.setSpendableMoney(0); // Guarantees Bitcoin is affordable.
        turnState.setAvailableBuys(1);
        int cardsBefore = current.getAllCards().size();

        boolean frameworkEmpty = phaseRunner.runBuyPhase(firstBuyThenEnd, turnState, current);

        assertFalse(frameworkEmpty);
        assertEquals(0, turnState.getAvailableBuys());
        assertEquals(cardsBefore + 1, current.getAllCards().size());
    }

    @Test
    public void runBuyPhaseReturnsTrueWhenFrameworkPileEmpties() throws PlayerViolationException {
        while (supply.getCount(Card.Type.FRAMEWORK) > 1) {
            supply.take(Card.Type.FRAMEWORK, null, null, "");
        }
        assertEquals(1, supply.getCount(Card.Type.FRAMEWORK));

        Player buyFramework = new Player() {
            @Override
            public String getName() {
                return "FrameworkBuyer";
            }

            @Override
            public Decision makeDecision(GameState state,
                                         ImmutableList<Decision> options,
                                         Optional<Event> reason) {
                for (Decision option : options) {
                    if (option instanceof BuyDecision
                            && ((BuyDecision) option).cardType() == Card.Type.FRAMEWORK) {
                        return option;
                    }
                }
                throw new IllegalStateException("Expected Framework buy option.");
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };

        PlayerState current = new PlayerState(new Random(42));
        turnState.setSpendableMoney(Card.Type.FRAMEWORK.cost());
        turnState.setAvailableBuys(1);

        boolean frameworkEmpty = phaseRunner.runBuyPhase(buyFramework, turnState, current);

        assertTrue(frameworkEmpty);
        assertTrue(supply.isFrameworkPileEmpty());
    }

    @Test
    public void runCleanupDiscardsHandAndInPlayThenDrawsFive() {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.drawCards(2);

        Card inPlayOne = supply.take(Card.Type.ETHEREUM, null, null, "");
        Card inPlayTwo = supply.take(Card.Type.DOGECOIN, null, null, "");
        assertNotNull(inPlayOne);
        assertNotNull(inPlayTwo);
        turnState.getInPlay().add(inPlayOne);
        turnState.getInPlay().add(inPlayTwo);

        phaseRunner.runCleanup(turnState, current);

        assertTrue(turnState.getInPlay().isEmpty());
        assertEquals(5, current.getHand().size());
    }
}
