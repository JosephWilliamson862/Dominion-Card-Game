/** Thread-safe registry that maps player UUIDs to their backing Player instances for routing server requests. */

package edu.brandeis.cosi103a.groupk.server;

import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;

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

    /**
     * Returns the backing player for {@code uuid}, creating a {@link BigMoneyPlayer} on first use.
     * Display name is {@code robot-} plus the first eight hexadecimal digits of the UUID (no dashes).
     */
    public Player getOrCreateRobot(UUID uuid) {
        if (uuid == null) {
            throw new IllegalArgumentException("uuid must not be null");
        }
        return byUuid.computeIfAbsent(uuid, u -> {
            String hex = u.toString().replace("-", "");
            String displayName = "robot-" + hex.substring(0, 8);
            return new BigMoneyPlayer(displayName);
        });
    }
}
