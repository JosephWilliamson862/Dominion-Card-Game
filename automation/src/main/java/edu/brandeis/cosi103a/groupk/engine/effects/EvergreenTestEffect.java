/*
 * EVERGREEN_TEST action card effect for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

/**
 * Effect for the EVERGREEN_TEST action card: +2 Cards; each other player gains a Bug.
 */
final class EvergreenTestEffect implements ActionCardEffect {

    private final Supply supply;

    EvergreenTestEffect(Supply supply) {
        this.supply = supply;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      GameObserver observer, GameState state) {
        playerStates.get(currentIdx).drawCards(2);
        for (int p = 0; p < playerStates.size(); p++) {
            if (p != currentIdx && supply.isAvailable(Card.Type.BUG)) {
                Card bug = supply.take(Card.Type.BUG);
                if (bug != null) {
                    playerStates.get(p).addToDiscard(bug);
                }
            }
        }
    }
}