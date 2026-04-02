package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

final class DeploymentPipelineEffect implements ActionCardEffect {

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      GameObserver observer, GameState state) {
        turnState.addAvailableBuys(1);
        turnState.addSpendableMoney(1);
        turnState.addCardCostReduction(1);
    }
}
