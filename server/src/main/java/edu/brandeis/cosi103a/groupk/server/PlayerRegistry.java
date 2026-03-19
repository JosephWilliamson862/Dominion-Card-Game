/** Thread-safe registry that maps player UUIDs to their backing Player instances for routing server requests. */

package edu.brandeis.cosi103a.groupk.server;

import edu.brandeis.cosi.atg.player.Player;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry of backing players by player_uuid. Used by the player server to route /decide and /log-event.
 */
public final class PlayerRegistry {

    private final Map<String, Player> byUuid = new ConcurrentHashMap<>();

    public void register(String playerUuid, Player player) {
        if (playerUuid == null || player == null) {
            throw new IllegalArgumentException("playerUuid and player must not be null");
        }
        byUuid.put(playerUuid, player);
    }

    public Optional<Player> get(String playerUuid) {
        return Optional.ofNullable(byUuid.get(playerUuid));
    }

    public boolean has(String playerUuid) {
        return byUuid.containsKey(playerUuid);
    }
}
