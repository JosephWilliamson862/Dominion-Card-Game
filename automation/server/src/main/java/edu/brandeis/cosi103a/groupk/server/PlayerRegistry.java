/** Thread-safe registry that maps player UUIDs to their backing Player instances for routing server requests. */

package edu.brandeis.cosi103a.groupk.server;

import edu.brandeis.cosi.atg.player.Player;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry of backing players by player_uuid. Used by the player server to route /decide and /log-event.
 */
public final class PlayerRegistry {

    private final Map<UUID, Player> byUuid = new ConcurrentHashMap<>();

    public void register(UUID playerUuid, Player player) {
        if (playerUuid == null || player == null) {
            throw new IllegalArgumentException("playerUuid and player must not be null");
        }
        byUuid.put(playerUuid, player);
    }

    public Optional<Player> get(UUID playerUuid) {
        return Optional.ofNullable(byUuid.get(playerUuid));
    }

    public boolean has(UUID playerUuid) {
        return byUuid.containsKey(playerUuid);
    }
}
