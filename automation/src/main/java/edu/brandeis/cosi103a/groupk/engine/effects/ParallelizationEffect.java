package edu.brandeis.cosi103a.groupk.engine.effects;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.DecisionHandler;
import edu.brandeis.cosi103a.groupk.engine.GameStateBuilder;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.ArrayList;
import java.util.List;

final class ParallelizationEffect implements ActionCardEffect {

    private final DecisionHandler decisionHandler;
    private final GameStateBuilder stateBuilder;
    private final Supply supply;
    private final CardEffectHandler.EffectResolver effectResolver;

    ParallelizationEffect(DecisionHandler decisionHandler,
                          GameStateBuilder stateBuilder,
                          Supply supply,
                          CardEffectHandler.EffectResolver effectResolver) {
        this.decisionHandler = decisionHandler;
        this.stateBuilder = stateBuilder;
        this.supply = supply;
        this.effectResolver = effectResolver;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      edu.brandeis.cosi.atg.event.GameObserver observer, GameState observerState)
            throws PlayerViolationException {
        Player player = players.get(currentIdx);
        PlayerState currentState = playerStates.get(currentIdx);
        ArrayList<Card> hand = currentState.getHand();

        ImmutableList.Builder<Decision> options = ImmutableList.builder();
        for (Card card : hand) {
            if (card.type().category() == Card.Type.Category.ACTION) {
                options.add(new PlayCardDecision(card));
            }
        }

        ImmutableList<Decision> playOptions = options.build();
        if (playOptions.isEmpty()) {
            return;
        }

        GameState state = stateBuilder.build(player, turnState, currentState, supply);
        Decision decision = decisionHandler.getValidDecision(player, state, playOptions);
        if (!(decision instanceof PlayCardDecision playCardDecision)) {
            throw new PlayerViolationException("Parallelization requires PlayCardDecision");
        }

        Card chosen = playCardDecision.card();
        hand.remove(chosen);
        turnState.getInPlay().add(chosen);

        effectResolver.apply(chosen, players, turnState, playerStates, currentIdx);
        effectResolver.apply(chosen, players, turnState, playerStates, currentIdx);
    }
}
