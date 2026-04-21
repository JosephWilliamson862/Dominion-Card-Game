package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
import edu.brandeis.cosi103a.groupk.player.ConsolePlayer;
import edu.brandeis.cosi103a.groupk.player.NetworkPlayerClient;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.PlayerResult;
import edu.brandeis.cosi103a.groupk.player.AutomatedPlayer;
import edu.brandeis.cosi103a.groupk.player.AutomatedPlayerv2;
import edu.brandeis.cosi103a.groupk.player.AutomatedPlayerv3;
import edu.brandeis.cosi103a.groupk.player.IPOspam;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * Console-based harness that runs a game of Automation: The Game.
 * <p>
 * See <b>Milestone 1 instructions.md</b> (repo root), Story 4. The harness must: get user input
 * from the console when needed; print game events to the console; report results to the console;
 * support all automated players, all human players, or a mix.
 */
public final class GameHarness {

    private static final String DEFAULT_PLAYER_SERVER_BASE_URL = "http://localhost:8080";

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
            List<Player> players = initializePlayers(configs);
            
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
    * Initializes players from the given types ("human", "robot", "probot", "probot2",
    * "probot3", "ipo", or "network").
     * For "network", assigns a client-generated UUID and builds a {@link NetworkPlayerClient}; the player server
     * creates the backing {@link BigMoneyPlayer} on the first {@code /decide} or {@code /log-event} for that UUID.
     *
     * @param types the strings indicating the types of players to initialize
     * @return the list of players to pass to the Engine
     */
    private static List<Player> initializePlayers(List<String> types) {
        List<Player> players = new ArrayList<>();
        int counter = 1;
        String baseUrl = DEFAULT_PLAYER_SERVER_BASE_URL;

        for (String type : types) {
            String name = type + " " + counter++;
            if (type.equals("human")) {
                players.add(new ConsolePlayer(name, new InputStreamReader(System.in), System.out));
            } else if (type.equals("robot")) {
                players.add(new BigMoneyPlayer(name));
            } else if(type.equals("probot")) {
                players.add(new AutomatedPlayer(name));
            } else if (type.equals("probot2")) {
                players.add(new AutomatedPlayerv2(name));
            } else if (type.equals("probot3")) {
                players.add(new AutomatedPlayerv3(name));
            } else if (type.equals("ipo")) {
                players.add(new IPOspam(name));
            } else if (type.equals("network")) {
                UUID playerUuid = UUID.randomUUID();
                players.add(new NetworkPlayerClient(baseUrl, playerUuid.toString(), name));
            } else {
                throw new IllegalArgumentException("Player type must be \"human\", \"robot\", \"probot\", \"probot2\", \"probot3\", \"ipo\", or \"network\".");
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
     * Asks which player type to use for the given seat.
     */
    private static String getPlayer(Scanner console, String firstOrSecond) {
        while (true) {
            System.out.println("Would you like the " + firstOrSecond + " player to be human(h), robot(r), probot(p), probot2(2), probot3(3), ipo(i), or network(n)?");
            String input = console.next();
            if (input.equalsIgnoreCase("h")) {
                return "human";
            } else if (input.equalsIgnoreCase("r")) {
                return "robot";
            } else if (input.equalsIgnoreCase("n")) {
                return "network";
            } else if (input.equalsIgnoreCase("p")) {
                return "probot";
            } else if (input.equals("2")) {
                return "probot2";
            } else if (input.equals("3")) {
                return "probot3";
            } else if (input.equalsIgnoreCase("i")) {
                return "ipo";
            } else {
                System.out.println("Please respond with h, r, p, 2, 3, i, or n.");
            }
        }
    }
}