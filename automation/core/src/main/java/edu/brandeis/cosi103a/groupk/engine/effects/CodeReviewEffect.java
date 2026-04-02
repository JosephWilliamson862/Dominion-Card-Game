/*
 * CODE_REVIEW action card effect for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

/**
 * Effect for the CODE_REVIEW action card: +2 Actions, +1 Card.
 */
final class CodeReviewEffect implements ActionCardEffect {

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      GameObserver observer, GameState state) {
        turnState.addAvailableActions(2);
        playerStates.get(currentIdx).drawCards(1);
    }
}
