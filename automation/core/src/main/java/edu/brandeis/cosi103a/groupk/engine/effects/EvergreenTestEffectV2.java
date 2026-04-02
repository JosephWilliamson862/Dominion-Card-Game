package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

final class EvergreenTestEffectV2 implements ActionCardEffect {

    private final Supply supply;

    EvergreenTestEffectV2(Supply supply) {
        this.supply = supply;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      GameObserver observer, GameState state)
            throws PlayerViolationException {
        playerStates.get(currentIdx).drawCards(2);

        List<Integer> targets = EffectUtils.unprotectedOpponents(
                playerStates, currentIdx, event -> {}, players, "EVERGREEN_TEST"
        );
        for (int targetIdx : targets) {
            if (!supply.isAvailable(Card.Type.BUG)) {
                break;
            }
            Card bug = supply.take(Card.Type.BUG, observer, state, players.get(targetIdx).getName());
            if (bug != null) {
                EffectUtils.gainCardToDiscard(playerStates.get(targetIdx), bug);
            }
        }
    }
}
