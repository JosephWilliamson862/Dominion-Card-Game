package edu.brandeis.cosi103a.groupk.engine.testutils;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;

/**
 * Dummy player for tests: in BUY phase picks a buy when possible (first BuyDecision);
 * in other phases picks the last option (typically EndPhase/skip) so the game progresses.
 */
public final class BuyingDummyPlayer implements Player {

    private final String name;

    public BuyingDummyPlayer(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Decision makeDecision(GameState state, ImmutableList<Decision> options) {
        if (options.isEmpty()) {
            throw new IllegalStateException("No options");
        }
        if (state.phase() == GameState.TurnPhase.BUY) {
            for (Decision opt : options) {
                if (opt instanceof BuyDecision) {
                    return opt;
                }
            }
        }
        return options.get(options.size() - 1);
    }
}
