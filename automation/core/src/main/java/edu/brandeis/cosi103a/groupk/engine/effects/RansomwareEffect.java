package edu.brandeis.cosi103a.groupk.engine.effects;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.ChooseEffectDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.GainCardDecision;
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

final class RansomwareEffect implements ActionCardEffect {

    private final DecisionHandler decisionHandler;
    private final GameStateBuilder stateBuilder;
    private final Supply supply;

    RansomwareEffect(DecisionHandler decisionHandler, GameStateBuilder stateBuilder, Supply supply) {
        this.decisionHandler = decisionHandler;
        this.stateBuilder = stateBuilder;
        this.supply = supply;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx, GameObserver observer, GameState state)
            throws PlayerViolationException {
        playerStates.get(currentIdx).drawCards(3);

        List<Integer> targets = EffectUtils.unprotectedOpponents(
                playerStates, currentIdx, event -> {}, players, "RANSOMWARE"
        );
        for (int targetIdx : targets) {
            Player targetPlayer = players.get(targetIdx);
            PlayerState targetState = playerStates.get(targetIdx);

            ImmutableList<Decision> options = ImmutableList.of(
                    new ChooseEffectDecision(ChooseEffectDecision.Effect.RANSOMWARE_DISCARD_TWO),
                    new ChooseEffectDecision(ChooseEffectDecision.Effect.RANSOMWARE_GAIN_BUG)
            );
            Decision decision = decisionHandler.getValidDecision(targetPlayer, state, options);

            if (!(decision instanceof ChooseEffectDecision chooseEffectDecision)) {
                throw new PlayerViolationException("Ransomware requires ChooseEffectDecision");
            }

            if (chooseEffectDecision.effect() == ChooseEffectDecision.Effect.RANSOMWARE_DISCARD_TWO) {
                EffectUtils.forceDiscardCount(
                        targetPlayer, targetState, turnState, supply,
                        decisionHandler, stateBuilder, observer, state, 2
                );
            } else if (chooseEffectDecision.effect() == ChooseEffectDecision.Effect.RANSOMWARE_GAIN_BUG) {
                if (supply.isAvailable(Card.Type.BUG)) {
                    ImmutableList<Decision> gainOptions = ImmutableList.of(new GainCardDecision(Card.Type.BUG));
                    Decision gainDecision = decisionHandler.getValidDecision(targetPlayer, state, gainOptions);
                    if (!(gainDecision instanceof GainCardDecision gainCardDecision)
                            || gainCardDecision.cardType() != Card.Type.BUG) {
                        throw new PlayerViolationException("Ransomware bug gain requires GainCardDecision(BUG)");
                    }
                    Card bug = supply.take(Card.Type.BUG, observer, state, targetPlayer.getName());
                    if (bug != null) {
                        EffectUtils.gainCardToDiscard(targetState, bug);
                    }
                }
            } else {
                throw new PlayerViolationException("Unsupported Ransomware effect");
            }
        }
    }
}
