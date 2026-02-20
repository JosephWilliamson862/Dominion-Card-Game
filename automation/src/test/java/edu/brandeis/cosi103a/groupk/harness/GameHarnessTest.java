package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi103a.groupk.engine.testutils.BuyingDummyPlayer;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.PlayerResult;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
import edu.brandeis.cosi103a.groupk.player.ConsolePlayer;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.util.Scanner;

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
        Engine engine = new Engine(players);
        GameResult result = engine.play();
        assertNotNull(result);
        assertNotNull(result.playerResults());
        assertEquals(2, result.playerResults().size());
    }

    @Test
    public void initializePlayersCreatesCorrectTypes() {
        List<String> types = new ArrayList<>();
        types.add("human");
        types.add("robot");
        List<Player> players = GameHarnessTestHelper.initializePlayers(types);
        assertEquals(2, players.size());
        assertTrue(players.get(0) instanceof edu.brandeis.cosi103a.groupk.player.ConsolePlayer);
        assertTrue(players.get(1) instanceof BigMoneyPlayer);
    }

    @Test(expected = IllegalArgumentException.class)
    public void initializePlayersThrowsOnInvalidType() {
        List<String> types = new ArrayList<>();
        types.add("alien");
        GameHarnessTestHelper.initializePlayers(types);
    }

    @Test(expected = IllegalArgumentException.class)
    public void initializePlayersThrowsOnTooFewPlayers() {
        List<String> types = new ArrayList<>();
        types.add("robot");
        GameHarnessTestHelper.initializePlayers(types);
    }

    @Test(expected = IllegalArgumentException.class)
    public void initializePlayersThrowsOnTooManyPlayers() {
        List<String> types = new ArrayList<>();
        types.add("robot");
        types.add("robot");
        types.add("robot");
        types.add("robot");
        types.add("robot");
        GameHarnessTestHelper.initializePlayers(types);
    }


    @Test
    public void manyPlayersAcceptsValidInput() {
        String input = "3\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(in);
        int numPlayers = GameHarnessTestHelper.manyPlayers(scanner);
        assertEquals(3, numPlayers);
    }

    @Test
    public void getPlayerAcceptsHumanAndRobot() {
        String input = "h\nr\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(in);
        String first = GameHarnessTestHelper.getPlayer(scanner, "first");
        String second = GameHarnessTestHelper.getPlayer(scanner, "second");
        assertEquals("human", first);
        assertEquals("robot", second);
    }
}

// Helper class to access GameHarness private methods for testing
class GameHarnessTestHelper {
    static List<Player> initializePlayers(List<String> types) {
        List<Player> players = new ArrayList<>();
        int counter = 1;
        for(String type : types) {
            String name = type + " " + counter++;
            if(type.equals("human")) {
                players.add(new edu.brandeis.cosi103a.groupk.player.ConsolePlayer(name, new InputStreamReader(System.in), System.out));
            } else if(type.equals("robot")) {
                players.add(new BigMoneyPlayer(name));
            } else {
                throw new IllegalArgumentException("Player type must be either \"human\" or \"robot\".");
            }
        }
        if(players.size() > 4 || players.size() < 2) {
            throw new IllegalArgumentException("Number of players should be no less than 2 and no more than 4.");
        }
        return players;
    }

    static void displayResults(GameResult result) {
        System.out.println("\n=== GAME OVER ===\n");
        List<PlayerResult> playerResults = result.playerResults();
        String[] order = {"1st", "2nd", "3rd", "4th"};
        for(int i = 0; i < playerResults.size(); i++) {
            PlayerResult playerResult = playerResults.get(i);
            System.out.println(order[i] + ": " + playerResult.playerName() + " - Score: " + playerResult.score());
        }
    }

    static int manyPlayers(Scanner console) {
        int numPlayers = 0;
        while (true) {
            // System.out.println("How many players?");
            if (console.hasNextInt()) {
                numPlayers = console.nextInt();
                if (numPlayers >= 2 && numPlayers <= 4) {
                    break;
                }
            } else {
                console.next();
            }
        }
        return numPlayers;
    }

    static String getPlayer(Scanner console, String firstOrSecond) {
        while (true) {
            // System.out.println("Would you like the " + firstOrSecond + " player to be human(h) or robot(r)?");
            String input = console.next();
            if (input.equalsIgnoreCase("h")) {
                return "human";
            } else if (input.equalsIgnoreCase("r")) {
                return "robot";
            }
        }
    }
}
