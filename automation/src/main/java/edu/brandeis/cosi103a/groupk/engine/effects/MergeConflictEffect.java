package edu.brandeis.cosi103a.groupk.engine.effects;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.TrashCardDecision;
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

final class MergeConflictEffect implements ActionCardEffect {

    private final DecisionHandler decisionHandler;
    private final GameStateBuilder stateBuilder;
    private final Supply supply;

    MergeConflictEffect(DecisionHandler decisionHandler, GameStateBuilder stateBuilder, Supply supply) {
        this.decisionHandler = decisionHandler;
        this.stateBuilder = stateBuilder;
        this.supply = supply;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      edu.brandeis.cosi.atg.event.GameObserver observer, GameState observerState)
            throws PlayerViolationException {
        Player player = players.get(currentIdx);
        PlayerState currentState = playerStates.get(currentIdx);
        ArrayList<Card> hand = currentState.getHand();
        if (hand.isEmpty()) {
            return;
        }

        ImmutableList.Builder<Decision> options = ImmutableList.builder();
        for (Card card : hand) {
            options.add(new TrashCardDecision(card));
        }

        GameState state = stateBuilder.build(player, turnState, currentState, supply);
        Decision decision = decisionHandler.getValidDecision(player, state, options.build());
        if (!(decision instanceof TrashCardDecision trashCardDecision)) {
            throw new PlayerViolationException("Merge Conflict requires TrashCardDecision");
        }
        Card trashed = trashCardDecision.card();
        hand.remove(trashed);
        if (observer != null) {
            observer.notifyEvent(state, new TrashCardEvent(trashed.type(), player.getName()));
        }
        currentState.drawCards(trashed.type().cost());
    }
}
