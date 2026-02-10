package edu.brandeis.cosi103a.groupk.harness;
import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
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

        initializePlayers(configs);

        List<Player> players = new ArrayList<>();
        players.add(new BigMoneyPlayer("A"));
        players.add(new BigMoneyPlayer("B"));
        Engine engine = new Engine(players);
        try {
            GameResult result = engine.play();
            System.out.println("Game finished. Results: " + result.playerResults());
        } catch (Exception e) {
            System.err.println("Game error: " + e.getMessage());
        }
    }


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
