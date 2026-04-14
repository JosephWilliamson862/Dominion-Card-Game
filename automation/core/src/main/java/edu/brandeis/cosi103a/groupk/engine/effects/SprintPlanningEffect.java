package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

final class SprintPlanningEffect implements ActionCardEffect {

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      GameObserver observer, GameState state) {
        playerStates.get(currentIdx).drawCards(1);
        turnState.addAvailableActions(1);
        turnState.addAvailableBuys(1);
    }
}
