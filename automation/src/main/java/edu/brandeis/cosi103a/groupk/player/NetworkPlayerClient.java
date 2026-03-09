package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.player.wire.DecisionRequest;
import edu.brandeis.cosi103a.groupk.player.wire.DecisionResponse;

import java.util.Objects;

/**
 * {@link Player} implementation that delegates decisions to a remote player server via HTTP.
 * Implements the current ATG Player API (makeDecision(state, options)); getObserver() will be
 * added when upgrading to atg-api 2.x.
 */
public final class NetworkPlayerClient implements Player {

    private final String displayName;
    private final PlayerServerConnection connection;

    public NetworkPlayerClient(String baseUrl, String playerUuid, String displayName) {
        this.connection = new HttpPlayerServerConnection(
                Objects.requireNonNull(baseUrl, "baseUrl"),
                Objects.requireNonNull(playerUuid, "playerUuid"));
        this.displayName = Objects.requireNonNull(displayName, "displayName");
    }

    NetworkPlayerClient(PlayerServerConnection connection, String displayName) {
        this.connection = Objects.requireNonNull(connection, "connection");
        this.displayName = Objects.requireNonNull(displayName, "displayName");
    }

    @Override
    public String getName() {
        return displayName;
    }

    @Override
    public Decision makeDecision(GameState state, ImmutableList<Decision> options) {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(options, "options");
        if (options.isEmpty()) {
            throw new IllegalStateException("No options");
        }
        DecisionRequest request = new DecisionRequest(
                state,
                options,
                null,  // reason: optional; set when atg-api 2.x
                connection.getPlayerUuid());
        DecisionResponse response;
        try {
            response = connection.postDecide(request);
        } catch (HttpPlayerServerConnection.PlayerServerException e) {
            throw new RuntimeException("Player server error: " + e.getMessage(), e);
        }
        if (response == null || response.getDecision() == null) {
            throw new RuntimeException("Player server returned no decision");
        }
        // Engine requires reference equality: return the same object from options, not the deserialized one.
        Decision chosen = response.getDecision();
        for (Decision opt : options) {
            if (opt.equals(chosen)) {
                return opt;
            }
        }
        throw new RuntimeException("Player server returned a decision not in the options list");
    }
}
