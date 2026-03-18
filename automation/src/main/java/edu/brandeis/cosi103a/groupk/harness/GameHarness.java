package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
import edu.brandeis.cosi103a.groupk.player.ConsolePlayer;
import edu.brandeis.cosi103a.groupk.player.NetworkPlayerClient;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.PlayerResult;
import edu.brandeis.cosi103a.groupk.player.ConsolePlayer;
import edu.brandeis.cosi103a.groupk.player.NewAutomatedPlayer;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based harness that runs a game of Automation: The Game.
 * <p>
 * See <b>Milestone 1 instructions.md</b> (repo root), Story 4. The harness must: get user input
 * from the console when needed; print game events to the console; report results to the console;
 * support all automated players, all human players, or a mix.
 */
public final class GameHarness {

    public static void main(String[] args) {
        List<String> configs = new ArrayList<>();
        Scanner console = new Scanner(System.in);

        // List of strings of player types
        String[] order = {"first", "second", "third", "fourth"};
        int numPlayers = manyPlayers(console);
        
        for(int i = 0; i < numPlayers; i++) {
            configs.add(getPlayer(console, order[i]));
        }
        
        try {
            // MOVED INSIDE TRY BLOCK: so the IllegalArgumentException is actually caught
            List<Player> players = initializePlayers(configs, console);
            
            GameResult result = runGame(players);
            if(result != null) {
                displayResults(result);
            }
        } catch(IllegalArgumentException e) {
            System.err.println("Game error: " + e.getMessage());
        }
    }

    /**
     * This method displays the results of the game in a nice format, showing the rank, name, and score of each player. 
     * The results are sorted by score descending automatically by the Engine.
     * @param result the GameResult object containing the results of the game, including player names and scores
     */
    private static void displayResults(GameResult result) {
        System.out.println("\n=== GAME OVER ===\n");
        List<PlayerResult> playerResults = result.playerResults();
        String[] order = {"1st", "2nd", "3rd", "4th"};
        
        for(int i = 0; i < playerResults.size(); i++) {
            PlayerResult playerResult = playerResults.get(i);
            System.out.println(order[i] + ": " + playerResult.playerName() + " - Score: " + playerResult.score());
        }
    }

    /**
     * This method runs a game with the given list of players and returns the GameResult object containing the results of the game. 
     * It also catches any PlayerViolationException thrown by the Engine and prints an error message to the console.
     * @param players the players playing in the game, which should be initialized before calling this method
     * @return the GameResult object containing the results of the game, or null if a PlayerViolationException was thrown
     */
    private static GameResult runGame(List<Player> players) {
        try {
            System.out.println("Starting game with " + players.size() + " players.");
            Engine engine = new Engine(players);
            
            // Hook up the console output to your custom setter
            engine.setEventLogger(System.out::println);

            return engine.play();
        } catch (PlayerViolationException e) {
            System.err.println("Game error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Initializes players from the given types ("human", "robot", or "network").
     * For "network", calls the player server to add a backing player and builds a NetworkPlayerClient.
     *
     * @param types the strings indicating the types of players to initialize
     * @param console scanner for prompting when adding network players (human vs robot backing)
     * @return the list of players to pass to the Engine
     */
    private static List<Player> initializePlayers(List<String> types, Scanner console) {
        List<Player> players = new ArrayList<>();
        int counter = 1;
        String baseUrl = PlayerServerClient.defaultBaseUrl();

        for (String type : types) {
            String name = type + " " + counter++;
            if (type.equals("human")) {
                players.add(new ConsolePlayer(name, new InputStreamReader(System.in), System.out));
            } else if (type.equals("robot")) {
                players.add(new BigMoneyPlayer(name));
            } else if(type.equals("probot")) {
                    players.add(new NewAutomatedPlayer(name));
            } else if (type.equals("network")) {
                try {
                    PlayerServerClient serverClient = new PlayerServerClient(baseUrl);
                    String backing = getNetworkBacking(console);
                    PlayerServerClient.AddPlayerResponse resp = serverClient.addPlayer(backing, name);
                    players.add(new NetworkPlayerClient(baseUrl, resp.getPlayerUuid(), resp.getName()));
                } catch (Exception e) {
                    String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                    String hint = (e.getClass().getSimpleName().equals("ConnectException"))
                            ? ". Is the player server running at " + baseUrl + "?"
                            : "";
                    throw new IllegalArgumentException("Failed to add network player: " + msg + hint, e);
                }
            } else {
                throw new IllegalArgumentException("Player type must be \"human\", \"robot\", or \"network\" or \"probot\".");
            }
        }

        if (players.size() > 4 || players.size() < 2) {
            throw new IllegalArgumentException("Number of players should be no less than 2 and no more than 4.");
        }

        return players;
    }


    /**
     * This method asks the user how many players they'd like until the number is 2-4 inclusive, then returns it
     * @param console scanner object for i/o
     * @return number of players
     */
    private static int manyPlayers(Scanner console) {
        int numPlayers = 0;
        while (true) {
            System.out.println("How many players?");
            if (console.hasNextInt()) {
                numPlayers = console.nextInt();
                if (numPlayers >= 2 && numPlayers <= 4) {
                    break; // Valid input! Exit the loop.
                } else {
                    System.out.println("Number of players should be no less than 2 and no more than 4.");
                }
            } else {
                // The user typed text instead of a number. 
                // We must clear the scanner's buffer so it doesn't loop infinitely.
                console.next(); 
                System.out.println("Please enter a valid number.");
            }
        }
        return numPlayers;  
    }
   
    /**
     * Asks whether the given seat should be human(h), robot(r), or network(n); returns "human", "robot", or "network".
     */
    private static String getPlayer(Scanner console, String firstOrSecond) {
        while (true) {
            System.out.println("Would you like the " + firstOrSecond + " player to be human(h), robot(r), probot(p), or network(n)?");
            String input = console.next();
            if (input.equalsIgnoreCase("h")) {
                return "human";
            } else if (input.equalsIgnoreCase("r")) {
                return "robot";
            } else if (input.equalsIgnoreCase("n")) {
                return "network";
            } else if (input.equalsIgnoreCase("p")) {
                return "probot";
            } else {
                System.out.println("Please respond with \"h\" for human, \"r\" for robot, or \"n\" for network.");
            }
        }
    }

    /**
     * When the user chose "network", asks whether the backing player on the server is human or robot.
     * Human: prompts at the server process console. Robot: BigMoneyPlayer, game auto-runs.
     */
    private static String getNetworkBacking(Scanner console) {
        while (true) {
            System.out.println("  Backing on server: human(h) or robot(r)?");
            String input = console.next();
            if (input.equalsIgnoreCase("h")) {
                System.out.println("  (Type decisions in the player server terminal.)");
                return "human";
            } else if (input.equalsIgnoreCase("r")) {
                return "robot";
            } else if (input.equalsIgnoreCase("p")){
                return "probot";
            } else {
                System.out.println("  Please respond with \"h\" for human or \"r\" for robot.");
            }
        }
    }
}