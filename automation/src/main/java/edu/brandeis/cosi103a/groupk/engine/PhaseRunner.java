/*
 * Turn phase execution for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.CardStacks;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.effects.CardEffectHandler;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.event.PlayCardEvent;
import edu.brandeis.cosi.atg.event.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Executes individual turn phases: ACTION, MONEY, BUY, and CLEANUP.
 * Each method modifies the shared {@link TurnState} and the current player's
 * {@link PlayerState} as appropriate.
 */
final class PhaseRunner {

    private final Supply supply;
    private final DecisionHandler decisionHandler;
    private final CardEffectHandler cardEffectHandler;
    private final GameStateBuilder stateBuilder;
    private Consumer<String> eventLogger = event -> {}; // Default silent logger
    private GameObserver observer;

    PhaseRunner(Supply supply, DecisionHandler decisionHandler,
                CardEffectHandler cardEffectHandler, GameStateBuilder stateBuilder, GameObserver observer) {
        this.supply = supply;
        this.decisionHandler = decisionHandler;
        this.cardEffectHandler = cardEffectHandler;
        this.stateBuilder = stateBuilder;
        setObserver(observer);
    }
    /**
     * Sets the event logger for broadcasting game events to the harness.
     */
    void setEventLogger(Consumer<String> eventLogger) {
        this.eventLogger = eventLogger;
    }

    /**
     * Sets the observer to receive game events.
     */
    void setObserver(GameObserver observer) {
        this.observer = observer;
    }

    void notifyObserver(GameState state, Event event) {
        if (observer != null) {
            observer.notifyEvent(state, event);
        }
    }
    /**
     * Runs the ACTION phase: the player may play action cards from hand
     * until they run out of actions or choose to end the phase.
     */
    void runActionPhase(Player player, TurnState turnState,
                        List<Player> players, List<PlayerState> playerStates, int currentIdx)
            throws PlayerViolationException {
        
        eventLogger.accept(player.getName() + " enters ACTION phase.");
        
        while (turnState.getAvailableActions() > 0) {
            ArrayList<Card> hand = playerStates.get(currentIdx).getHand();
            List<Card> actionCards = new ArrayList<>();
            for (Card c : hand) {
                if (c.type().category() == Card.Type.Category.ACTION) {
                    actionCards.add(c);
                }
            }
            ImmutableList.Builder<Decision> options = ImmutableList.builder();
            for (Card c : actionCards) {
                options.add(new PlayCardDecision(c));
            }
            options.add(new EndPhaseDecision(GameState.TurnPhase.ACTION));
            ImmutableList<Decision> opts = options.build();
            if (opts.isEmpty()) {
                opts = ImmutableList.of(new EndPhaseDecision(GameState.TurnPhase.ACTION));
            }
            GameState state = stateBuilder.build(player, turnState, playerStates.get(currentIdx), supply);
            Decision decision = decisionHandler.getValidDecision(player, state, opts);
            if (decision instanceof EndPhaseDecision) {
                eventLogger.accept(player.getName() + " ends ACTION phase.");
                return;
            }
            if (decision instanceof PlayCardDecision) {
                PlayCardDecision play = (PlayCardDecision) decision;
                notifyObserver(state, new PlayCardEvent(play.card(), player.getName()));
                eventLogger.accept(player.getName() + " played action card: " + play.card().type().name() + ".");
                hand.remove(play.card());
                turnState.getInPlay().add(play.card());
                turnState.decrementAvailableActions();
                cardEffectHandler.applyEffect(play.card(), players, turnState, playerStates, currentIdx, supply);
            }
        }
    }

    /**
     * Runs the MONEY phase: the player may play money cards from hand
     * until they choose to end the phase.
     */
    void runMoneyPhase(Player player, TurnState turnState, PlayerState currentPlayerState)
            throws PlayerViolationException {
        eventLogger.accept(player.getName() + " enters MONEY phase.");
        ArrayList<Card> hand = currentPlayerState.getHand();
        while (true) {
            ImmutableList.Builder<Decision> options = ImmutableList.builder();
            for (Card c : hand) {
                if (c.type().category() == Card.Type.Category.MONEY) {
                    options.add(new PlayCardDecision(c));
                }
            }
            options.add(new EndPhaseDecision(GameState.TurnPhase.MONEY));
            ImmutableList<Decision> opts = options.build();
            GameState state = stateBuilder.build(player, turnState, currentPlayerState, supply);
            Decision decision = decisionHandler.getValidDecision(player, state, opts);
            if (decision instanceof EndPhaseDecision) {
                eventLogger.accept(player.getName() + " ends MONEY phase with $" + turnState.getSpendableMoney() + " to spend.");
                break;
            }
            if (decision instanceof PlayCardDecision) {
                PlayCardDecision play = (PlayCardDecision) decision;
                eventLogger.accept(player.getName() + " played money card: " + play.card().type().name() + " worth $" + play.card().type().value() + ".");
                hand.remove(play.card());
                turnState.getInPlay().add(play.card());
                turnState.addSpendableMoney(play.card().type().value());
            }
        }
    }

    /**
     * Runs the BUY phase: the player may buy cards from the supply
     * until they run out of buys or choose to end the phase.
     *
     * @return {@code true} if the Framework pile is empty (game should end), {@code false} otherwise
     */
    boolean runBuyPhase(Player player, TurnState turnState, PlayerState currentPlayerState)
            throws PlayerViolationException {
        eventLogger.accept(player.getName() + " enters BUY phase.");
        while (turnState.getAvailableBuys() > 0) {
            CardStacks buyable = supply.buildCardStacks(
                    turnState.getSpendableMoney() + turnState.getCardCostReduction());
            ImmutableList.Builder<Decision> options = ImmutableList.builder();
            for (Card.Type t : buyable.getCardTypes()) {
                int effectiveCost = Math.max(0, t.cost() - turnState.getCardCostReduction());
                if (buyable.getNumAvailable(t) > 0 && effectiveCost <= turnState.getSpendableMoney()) {
                    options.add(new BuyDecision(t));
                }
            }
            options.add(new EndPhaseDecision(GameState.TurnPhase.BUY));
            ImmutableList<Decision> opts = options.build();
            GameState state = stateBuilder.build(player, turnState, currentPlayerState, supply);
            Decision decision = decisionHandler.getValidDecision(player, state, opts);
            if (decision instanceof EndPhaseDecision) {
                eventLogger.accept(player.getName() + " ends BUY phase with $" + turnState.getSpendableMoney() + " unspent.");
                break;
            }
            if (decision instanceof BuyDecision) {
                BuyDecision buy = (BuyDecision) decision;
                Card.Type t = buy.cardType();
                int effectiveCost = Math.max(0, t.cost() - turnState.getCardCostReduction());
                if (!supply.isAvailable(t) || effectiveCost > turnState.getSpendableMoney()) {
                    throw new PlayerViolationException("Invalid buy");
                }
                Card bought = supply.take(t, observer, state, player.getName());
                if (bought != null) {
                    eventLogger.accept(player.getName() + " bought card: " + t.name()
                            + " for $" + effectiveCost + ".");
                    currentPlayerState.addToDiscard(bought);
                }
                turnState.subtractSpendableMoney(effectiveCost);
                turnState.decrementAvailableBuys();
                if (supply.isFrameworkPileEmpty()) {
                    eventLogger.accept("Framework pile is empty! Game will end after this turn.");
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Runs the CLEANUP phase: discards the player's hand and in-play cards,
     * then draws a new hand of 5 cards.
     */
    void runCleanup(TurnState turnState, PlayerState currentPlayerState) {
        currentPlayerState.cleanup(turnState.getInPlay(), 5);
        turnState.getInPlay().clear();
    }
}
