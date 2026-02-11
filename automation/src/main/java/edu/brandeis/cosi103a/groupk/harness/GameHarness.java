package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
import edu.brandeis.cosi103a.groupk.player.ConsolePlayer;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;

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
        List<Player> players = new ArrayList<>();
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        System.out.println("Enter number of players: ");
        int numPlayers = scanner.nextInt();
        for (int i = 0; i < numPlayers; i++) {
            System.out.println("Player " + (i + 1) + " - Enter 1 for BigMoneyPlayer or 0 for ConsolePlayer: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            // System.out.println("Enter player name: ");
            // String name = scanner.nextLine();
            String name = "Player " + (i + 1);
            if (choice == 1) {
                players.add(new BigMoneyPlayer(name));
            } else {
                if (choice != 0) {
                    System.out.println("Invalid choice, defaulting to ConsolePlayer.");
                }
                players.add(new ConsolePlayer(name, new java.io.InputStreamReader(System.in), System.out));
            }
        }
        Engine engine = new Engine(players);
        try {
            GameResult result = engine.play();
            System.out.println("Game finished. Results: " + result.playerResults());
        } catch (Exception e) {
            System.err.println("Game error: " + e.getMessage());
        }
        scanner.close();
    }
}
