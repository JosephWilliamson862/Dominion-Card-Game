package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;

/**
 * Automated {@link Player} that follows the "Big Money" strategy for Automation: The Game.
 * <p>
 * See <b>Milestone 1 instructions.md</b> (repo root), Story 3. Basic strategy: always buy a
 * Framework card if possible; otherwise buy the highest-valued money card that can be afforded.
 * Advanced strategies (expected value, avoid ending game when losing) are optional.
 */
public final class BigMoneyPlayer implements Player {

    private final String name;

    public BigMoneyPlayer(String name) {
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
        // Stub: return last option so harness runs with skeleton players.
        // TODO Story 3: implement basic strategy (Framework if possible, else highest-value money).
        return options.get(options.size() - 1);
    }
}
