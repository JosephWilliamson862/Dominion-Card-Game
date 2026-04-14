/** Player implementation that delegates decision-making to a remote player server via HTTP (POST /decide, POST /log-event). */

package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;

import java.util.Objects;
import java.util.Optional;

/**
 * {@link Player} implementation that delegates decisions to a remote player server via HTTP.
 */
public final class NetworkPlayerClient implements Player {

    private final String displayName;
    private final PlayerServerConnection connection;
    private final GameObserver remoteObserver;

    public NetworkPlayerClient(String baseUrl, String playerUuid, String displayName) {
        this.connection = new HttpPlayerServerConnection(
                Objects.requireNonNull(baseUrl, "baseUrl"),
                Objects.requireNonNull(playerUuid, "playerUuid"));
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.remoteObserver = newRemoteObserver();
    }

    /**
     * Constructor with observer if needed
     */
    public NetworkPlayerClient(String baseUrl, String playerUuid, String displayName, GameObserver observer) {
        this.connection = new HttpPlayerServerConnection(
                Objects.requireNonNull(baseUrl, "baseUrl"),
                Objects.requireNonNull(playerUuid, "playerUuid"));
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.remoteObserver = Objects.requireNonNull(observer, "observer");
    }

    NetworkPlayerClient(PlayerServerConnection connection, String displayName) {
        this.connection = Objects.requireNonNull(connection, "connection");
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.remoteObserver = newRemoteObserver();
    }

    private GameObserver newRemoteObserver() {
        return new GameObserver() {
            @Override
            public void notifyEvent(GameState state, Event event) {
                Objects.requireNonNull(state, "state");
                Objects.requireNonNull(event, "event");
                LogEventRequest request = new LogEventRequest(
                        state, event, connection.getPlayerUuid());
                try {
                    connection.postLogEvent(request);
                } catch (HttpPlayerServerConnection.PlayerServerException e) {
                    throw new RuntimeException("Player server error: " + e.getMessage(), e);
                }
            }
        };
    }

    /**
     * Constructor with observer if needed
     */

    NetworkPlayerClient(PlayerServerConnection connection, String displayName, GameObserver observer) {
        this.connection = Objects.requireNonNull(connection, "connection");
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.remoteObserver = Objects.requireNonNull(observer, "observer");
    }

    @Override
    public String getName() {
        return displayName;
    }

    @Override
    public Decision makeDecision(GameState state,
                                 ImmutableList<Decision> options,
                                 Optional<Event> reason) {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(options, "options");
        if (options.isEmpty()) {
            throw new IllegalStateException("No options");
        }
        DecisionRequest request = new DecisionRequest(
                state,
                options,
            reason.orElse(null),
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
        // Match by description because ATG API Decision types don't override equals() — two distinct
        // objects with identical content will not be reference-equal or .equals()-equal.
        Decision chosen = response.getDecision();
        String chosenDesc = chosen.getDescription();
        for (Decision opt : options) {
            if (opt.getDescription().equals(chosenDesc)) {
                return opt;
            }
        }
        throw new RuntimeException("Player server returned a decision not in the options list: " + chosenDesc);
    }

    public Decision makeDecision(GameState state, ImmutableList<Decision> options) {
        return makeDecision(state, options, Optional.empty());
    }

    @Override
    public Optional<GameObserver> getObserver() {
        return Optional.of(remoteObserver);
    }
}
