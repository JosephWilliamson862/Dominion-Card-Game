/*
 * REFACTOR action card effect for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine.effects;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.GainCardDecision;
import edu.brandeis.cosi.atg.decisions.TrashCardDecision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.TrashCardEvent;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.DecisionHandler;
import edu.brandeis.cosi103a.groupk.engine.GameStateBuilder;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.ArrayList;
import java.util.List;

/**
 * Effect for the REFACTOR action card: trash a card from hand,
 * then gain a card costing up to 2 more than the trashed card.
 */
final class RefactorEffect implements ActionCardEffect {

    private final Supply supply;
    private final DecisionHandler decisionHandler;
    private final GameStateBuilder stateBuilder;

    RefactorEffect(Supply supply, DecisionHandler decisionHandler, GameStateBuilder stateBuilder) {
        this.supply = supply;
        this.decisionHandler = decisionHandler;
        this.stateBuilder = stateBuilder;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      edu.brandeis.cosi.atg.event.GameObserver observer, GameState observerState)
            throws PlayerViolationException {
        Player player = players.get(currentIdx);
        ArrayList<Card> hand = playerStates.get(currentIdx).getHand();
        if (hand.isEmpty()) {
            return;
        }

        // Step 1: Player chooses a card to trash
        ImmutableList.Builder<Decision> opts = ImmutableList.builder();
        for (Card c : hand) {
            opts.add(new TrashCardDecision(c));
        }
        ImmutableList<Decision> trashOpts = opts.build();
        GameState state = stateBuilder.build(player, turnState, playerStates.get(currentIdx), supply);
        Decision decision = decisionHandler.getValidDecision(player, state, trashOpts);
        if (!(decision instanceof TrashCardDecision)) {
            throw new PlayerViolationException("Refactor requires TrashCardDecision");
        }
        TrashCardDecision trashed = (TrashCardDecision) decision;
        if (observer != null) {
            observer.notifyEvent(state, new TrashCardEvent(trashed.card().type(), player.getName()));
        }
        hand.remove(trashed.card());

        // Step 2: Player chooses a card to gain (cost <= trashed card cost + 2)
        int maxCost = trashed.card().type().cost() + 2;
        ImmutableList.Builder<Decision> gainOpts = ImmutableList.builder();
        for (Card.Type t : Card.Type.values()) {
            if (t == Card.Type.BUG) continue;
            if (supply.isAvailable(t) && t.cost() <= maxCost) {
                gainOpts.add(new GainCardDecision(t));
            }
        }
        ImmutableList<Decision> go = gainOpts.build();
        if (go.isEmpty()) return;

        GameState gainState = stateBuilder.build(player, turnState, playerStates.get(currentIdx), supply);
        Decision gainDecision = decisionHandler.getValidDecision(player, gainState, go);
        if (!(gainDecision instanceof GainCardDecision)) {
            throw new PlayerViolationException("Refactor gain requires GainCardDecision");
        }
        GainCardDecision gd = (GainCardDecision) gainDecision;
        Card gained = supply.take(gd.cardType(), observer, gainState, player.getName());
        if (gained != null) {
            EffectUtils.gainCardToDiscard(playerStates.get(currentIdx), gained);
        }
    }
}
