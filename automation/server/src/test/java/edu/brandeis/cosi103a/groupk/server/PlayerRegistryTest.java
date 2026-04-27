package edu.brandeis.cosi103a.groupk.server;

import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi103a.groupk.player.IPO9000;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

class PlayerRegistryTest {

    @Test
    void getOrCreateRobot_sameUuid_returnsSameInstance() {
        PlayerRegistry registry = new PlayerRegistry();
        UUID uuid = UUID.fromString("550e8400-e29b-41d4-a716-4466554400aa");
        Player first = registry.getOrCreateRobot(uuid);
        Player second = registry.getOrCreateRobot(uuid);
        assertSame(first, second);
        assertInstanceOf(IPO9000.class, first);
    }
}
