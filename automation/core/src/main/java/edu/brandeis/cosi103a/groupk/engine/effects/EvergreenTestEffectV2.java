package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi103a.groupk.engine.DecisionHandler;
import edu.brandeis.cosi103a.groupk.engine.GameStateBuilder;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

final class EvergreenTestEffectV2 implements ActionCardEffect {

    private final Supply supply;
    private final DecisionHandler decisionHandler;
    private final GameStateBuilder stateBuilder;

    EvergreenTestEffectV2(Supply supply, DecisionHandler decisionHandler, GameStateBuilder stateBuilder) {
        this.supply = supply;
        this.decisionHandler = decisionHandler;
        this.stateBuilder = stateBuilder;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx)
            throws PlayerViolationException {
        playerStates.get(currentIdx).drawCards(2);

        List<Integer> targets = EffectUtils.unprotectedOpponents(
                playerStates, currentIdx, event -> {}, players, "EVERGREEN_TEST"
        );
        for (int targetIdx : targets) {
            if (!supply.isAvailable(Card.Type.BUG)) {
                break;
            }
            Card bug = supply.take(Card.Type.BUG);
            if (bug != null) {
                playerStates.get(targetIdx).addToDiscard(bug);
            }
        }
    }
}
