package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.DecisionHandler;
import edu.brandeis.cosi103a.groupk.engine.GameStateBuilder;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

final class BacklogEffect implements ActionCardEffect {

    private final DecisionHandler decisionHandler;
    private final GameStateBuilder stateBuilder;
    private final Supply supply;

    BacklogEffect(DecisionHandler decisionHandler, GameStateBuilder stateBuilder, Supply supply) {
        this.decisionHandler = decisionHandler;
        this.stateBuilder = stateBuilder;
        this.supply = supply;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      GameObserver observer, GameState state)
            throws PlayerViolationException {
        Player player = players.get(currentIdx);
        PlayerState currentState = playerStates.get(currentIdx);

        turnState.addAvailableActions(1);
        int discarded = EffectUtils.runOptionalDiscardLoop(
                player, currentState, turnState, supply, decisionHandler, stateBuilder, observer, state
        );
        currentState.drawCards(discarded);
    }
}
