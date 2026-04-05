package edu.brandeis.cosi103a.groupk.engine.effects;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.DiscardCardDecision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.DecisionHandler;
import edu.brandeis.cosi103a.groupk.engine.GameStateBuilder;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;
import edu.brandeis.cosi.atg.event.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class EffectUtils {

    private EffectUtils() {
    }

    static GameState buildStateForPlayer(Player player,
                                         TurnState turnState,
                                         PlayerState playerState,
                                         Supply supply,
                                         GameStateBuilder stateBuilder) {
        return stateBuilder.build(player, turnState, playerState, supply);
    }

    static boolean hasMonitoring(PlayerState playerState) {
        for (Card card : playerState.getHand()) {
            if (card.type() == Card.Type.MONITORING) {
                return true;
            }
        }
        return false;
    }

    static void notifyObserver(GameState state, Event event, GameObserver observer) {
        if (observer != null) {
            observer.notifyEvent(state, event);
        }
    }

    static int runOptionalDiscardLoop(Player player,
                                      PlayerState playerState,
                                      TurnState turnState,
                                      Supply supply,
                                      DecisionHandler decisionHandler,
                                      GameStateBuilder stateBuilder,
                                      GameObserver observer,
                                      GameState state) throws PlayerViolationException {
        int discarded = 0;
        while (!playerState.getHand().isEmpty()) {
            ImmutableList.Builder<Decision> options = ImmutableList.builder();
            for (Card card : playerState.getHand()) {
                options.add(new DiscardCardDecision(card));
            }
            options.add(new EndPhaseDecision(turnState.getPhase()));

            Decision decision = decisionHandler.getValidDecision(
                    player,
                    buildStateForPlayer(player, turnState, playerState, supply, stateBuilder),
                    options.build()
            );

            if (decision instanceof EndPhaseDecision) {
                break;
            }
            if (!(decision instanceof DiscardCardDecision discardCardDecision)) {
                throw new PlayerViolationException("Expected DiscardCardDecision or EndPhaseDecision");
            }
            Card discardedCard = discardCardDecision.card();
            playerState.getHand().remove(discardedCard);
            playerState.addToDiscard(discardedCard);
            if (observer != null) {
                observer.notifyEvent(state, new DiscardCardEvent(discardedCard.type(), player.getName()));
            }
            discarded++;
        }
        return discarded;
    }

    static void forceDiscardCount(Player player,
                                  PlayerState playerState,
                                  TurnState turnState,
                                  Supply supply,
                                  DecisionHandler decisionHandler,
                                  GameStateBuilder stateBuilder,
                                  GameObserver observer,
                                  GameState state,
                                  int count) throws PlayerViolationException {
        for (int i = 0; i < count && !playerState.getHand().isEmpty(); i++) {
            ImmutableList.Builder<Decision> options = ImmutableList.builder();
            for (Card card : playerState.getHand()) {
                options.add(new DiscardCardDecision(card));
            }
            Decision decision = decisionHandler.getValidDecision(
                    player,
                    buildStateForPlayer(player, turnState, playerState, supply, stateBuilder),
                    options.build()
            );

            if (!(decision instanceof DiscardCardDecision discardCardDecision)) {
                throw new PlayerViolationException("Expected DiscardCardDecision");
            }
            Card discardedCard = discardCardDecision.card();
            playerState.getHand().remove(discardedCard);
            playerState.addToDiscard(discardedCard);
            if (observer != null) {
                observer.notifyEvent(state, new DiscardCardEvent(discardedCard.type(), player.getName()));
            }
        }
    }

    static void discardDownTo(Player player,
                              PlayerState playerState,
                              TurnState turnState,
                              Supply supply,
                              DecisionHandler decisionHandler,
                              GameStateBuilder stateBuilder,
                              GameObserver observer,
                              GameState state,
                              int targetHandSize) throws PlayerViolationException {
        while (playerState.getHand().size() > targetHandSize) {
            forceDiscardCount(player, playerState, turnState, supply,
                    decisionHandler, stateBuilder, observer, state, 1);
        }
    }

    static List<Integer> unprotectedOpponents(List<PlayerState> playerStates,
                                              int currentIdx,
                                              Consumer<String> eventLogger,
                                              List<Player> players,
                                              String attackName) {
        List<Integer> targets = new ArrayList<>();
        for (int i = 0; i < playerStates.size(); i++) {
            if (i == currentIdx) {
                continue;
            }
            if (hasMonitoring(playerStates.get(i))) {
                eventLogger.accept(players.get(i).getName()
                        + " revealed MONITORING and avoided " + attackName + ".");
            } else {
                targets.add(i);
            }
        }
        return targets;
    }

    /**
     * Adds a card to a player's discard pile and notifies the observer.
     * Used when a player gains a card through card effects.
     */
    static void gainCardToDiscard(PlayerState playerState, Card card) {
        playerState.addToDiscard(card);
    }
}
