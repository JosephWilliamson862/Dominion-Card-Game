package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.ATGEngine;
import edu.brandeis.cosi103a.groupk.engine.testutils.BuyingDummyPlayer;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * TODO: Story 4 – test that harness sets up Engine and Players and reports results.
 * Use only automated/dummy players so the test is deterministic and does not block on console input.
 * No need to validate full gameplay.
 */
public class GameHarnessTest {

    @Test
    public void harnessWiringWithDummyPlayersCompletesAndReturnsResult() throws PlayerViolationException {
        List<Player> players = new ArrayList<>();
        players.add(new BuyingDummyPlayer("A"));
        players.add(new BuyingDummyPlayer("B"));
        ATGEngine engine = new ATGEngine(players);
        GameResult result = engine.play();
        assertNotNull(result);
        assertNotNull(result.playerResults());
        assertEquals(2, result.playerResults().size());
    }
}
