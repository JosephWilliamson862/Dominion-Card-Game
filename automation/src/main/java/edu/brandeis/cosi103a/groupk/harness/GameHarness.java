package edu.brandeis.cosi103a.groupk.harness;
import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
import edu.brandeis.cosi103a.groupk.player.ConsolePlayer;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.PlayerResult;
import edu.brandeis.cosi103a.groupk.player.ConsolePlayer;

import java.io.InputStreamReader;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

/**
 * Console-based harness that runs a game of Automation: The Game.
 * <p>
 * See <b>Milestone 1 instructions.md</b> (repo root), Story 4. The harness must: get user input
 * from the console when needed; print game events to the console; report results to the console;
 * support all automated players, all human players, or a mix.
 */
public final class GameHarness {

    public static void main(String[] args) {
        // TODO Story 4: Instantiate Engine and Player implementations from engine and player
        // packages; get user input for configuration (e.g. number and types of players); run
        // game; print events and report results.
        List<String> configs = new ArrayList<>();
        Scanner console = new Scanner(System.in);

        //List of strings of player types
        String[] order = {"first", "second", "third", "fourth"};
        int numPlayers = manyPlayers(console);
        for(int i=0;i<numPlayers;i++){
            configs.add(getPlayer(console, order[i]));
        }

        List<Player> players = initializePlayers(configs);
        try {
            GameResult result = runGame(players);
            if(result!=null){
                displayResults(result);
            }
        }catch(IllegalArgumentException e){
            System.err.println("Game error: " + e.getMessage());
        }
        
        /*List<Player> players = new ArrayList<>();
        players.add(new BigMoneyPlayer("A"));
        players.add(new BigMoneyPlayer("B"));
        Engine engine = new Engine(players);
        try {
            GameResult result = engine.play();
            System.out.println("Game finished. Results: " + result.playerResults());
        } catch (Exception e) {
            System.err.println("Game error: " + e.getMessage());
        }*/
    }
    /**
     * This method displays the results of the game in a nice format, showing the rank, name, and score of each player. The results are sorted by score descending 
     * automatically by the Engine.
     * @param result the GameResult object containing the results of the game, including player names and scores
     */
    private static void displayResults(GameResult result){
        System.out.println("\n=== GAME OVER ===");
        // The Engine sorts results by score descending automatically
        int rank = 1;
        for (PlayerResult pr : result.playerResults()) {
            System.out.printf("%d. %s - Score: %d%n", rank++, pr.toString());
        }
    }
    /**
     * This method runs a game with the given list of players and returns the GameResult object containing the results of the game. It also catches any 
     * PlayerViolationException thrown by the Engine and prints an error message to the console,
     * @param players the players playing in the game, which should be initialized before calling this method
     * @return the GameResult object containing the results of the game, or null if a PlayerViolationException was thrown
     */
    private static GameResult runGame(List<Player> players){
        try {
            System.out.println("Starting game with players: " + players.size() + " players.");
            Engine engine = new Engine(players);
            return engine.play();
        } catch (PlayerViolationException e) {
            System.err.println("Game error: " + e.getMessage());
            return null;
        }
    }
    /**
     * This method, given a string of "human" or "robot", initializes a Player object of the appropriate type and adds it to a list of players, which is returned at 
     * the end. It also checks that the number of players is between 2 and 4 inclusive, throwing an IllegalArgumentException if not.
     * @param types the string of "human" or "robot" indicating the type of player to initialize, which should be initialized before calling this method
     * @return the list of players initialized based on the input string, which should be used to run the game
     */
    private static List<Player> initializePlayers(List<String> types){
        List<Player> players = new ArrayList<>();
        int counter = 1;
        for(String type:types){
            String name = type + " "+ counter++;
            if(type.equals("human")){
                players.add(new ConsolePlayer(name, new InputStreamReader(System.in), System.out));
            }else if(type.equals("robot")){
                players.add(new BigMoneyPlayer(name));
            }else{
                throw new IllegalArgumentException("Player type must be either \"human\" or \"robot\".");
            }
        }if(players.size()>4||players.size()<2){
            throw new IllegalArgumentException("Number of players should be no less than 2 and no more than 4.");
        }return players;
    }

    /**
     * This method asks the user how many players they'd like until the number is 2-4 inclusive, then returns it
     * @param console scanner object for i/o
     * @return number of players
     */
    private static int manyPlayers(Scanner console){
        System.out.println("How many players?");
        int numPlayers = console.nextInt();
        if(numPlayers>4 || numPlayers<2){
            System.out.println("Number of players should be no less than 2 and no more than 4.");
            manyPlayers(console);
        }return numPlayers;
    }
    
    /**
     * This method asks the user whether they'd like a certain player in the game to be a human or a robot, asking repeatedly until the user gives one or the other
     * and returning either "human" or "robot"
     */
    private static String getPlayer(Scanner console, String firstOrSecond){
        System.out.println("Would you like the "+ firstOrSecond + " player to be human(h) or robot(r)?");
        String firstPlayer = console.next();
        if(firstPlayer.equalsIgnoreCase("h")){
            return "human";
        }else if(firstPlayer.equalsIgnoreCase("r")){
            return "robot";
        }else{
            System.out.println("Please respond with either \"h\" for a human player or \"r\" for a robot.");
            getPlayer(console, firstOrSecond);
            return null;
        }
    }


}
