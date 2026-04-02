package edu.brandeis.cosi103a.groupk.engine.effects;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.decisions.ChooseEffectDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.DecisionHandler;
import edu.brandeis.cosi103a.groupk.engine.GameStateBuilder;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

final class UnitTestEffect implements ActionCardEffect {

    private final DecisionHandler decisionHandler;
    private final GameStateBuilder stateBuilder;
    private final Supply supply;

    UnitTestEffect(DecisionHandler decisionHandler, GameStateBuilder stateBuilder, Supply supply) {
        this.decisionHandler = decisionHandler;
        this.stateBuilder = stateBuilder;
        this.supply = supply;
    }

    @Override
    public void apply(List<Player> players, TurnState turnState,
                      List<PlayerState> playerStates, int currentIdx,
                      edu.brandeis.cosi.atg.event.GameObserver observer, GameState observerState)
            throws PlayerViolationException {
        Player player = players.get(currentIdx);
        PlayerState currentState = playerStates.get(currentIdx);

        ImmutableList<Decision> options = ImmutableList.of(
                new ChooseEffectDecision(ChooseEffectDecision.Effect.UNIT_TEST_PLUS_TWO_ACTIONS),
                new ChooseEffectDecision(ChooseEffectDecision.Effect.UNIT_TEST_PLUS_TWO_MONEY),
                new ChooseEffectDecision(ChooseEffectDecision.Effect.UNIT_TEST_PLUS_TWO_CARDS)
        );

        GameState state = stateBuilder.build(player, turnState, currentState, supply);
        Decision decision = decisionHandler.getValidDecision(player, state, options);
        if (!(decision instanceof ChooseEffectDecision chooseEffectDecision)) {
            throw new PlayerViolationException("Unit Test requires ChooseEffectDecision");
        }

        switch (chooseEffectDecision.effect()) {
            case UNIT_TEST_PLUS_TWO_ACTIONS -> turnState.addAvailableActions(2);
            case UNIT_TEST_PLUS_TWO_MONEY -> turnState.addSpendableMoney(2);
            case UNIT_TEST_PLUS_TWO_CARDS -> currentState.drawCards(2);
            default -> throw new PlayerViolationException("Unsupported Unit Test effect");
        }
    }
}
