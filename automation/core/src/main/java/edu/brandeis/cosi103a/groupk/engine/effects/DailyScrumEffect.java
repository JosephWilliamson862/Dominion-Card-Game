/*
 * DAILY_SCRUM action card effect for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

/**
 * Effect for the DAILY_SCRUM action card: +4 Cards, +1 Buy;
 * each other player draws 1 card.
 */
final class DailyScrumEffect implements ActionCardEffect {

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      GameObserver observer, GameState state) {
        PlayerState current = playerStates.get(currentIdx);
        current.drawCards(4);
        turnState.addAvailableBuys(1);

        for (int p = 0; p < playerStates.size(); p++) {
            if (p != currentIdx) {
                playerStates.get(p).drawCards(1);
            }
        }
    }
}
