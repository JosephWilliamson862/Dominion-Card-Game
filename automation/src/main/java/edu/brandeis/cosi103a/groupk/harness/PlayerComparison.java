package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer.BigMoneyStrategy;
import edu.brandeis.cosi103a.groupk.player.NewAutomatedPlayer;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Compares BigMoneyPlayer against NewAutomatedPlayer by running 200 games
 * (100 with each player going first) and displaying win percentages. Will be useful in the future for
 * testing as we add more players and attempt to improve
 */
public class PlayerComparison {
    
    private static final int GAMES_PER_SCENARIO = 10000;
    private static final String BIG_MONEY_NAME = "BigMoneyPlayer";
    private static final String NEW_AUTOMATED_NAME = "NewAutomatedPlayer";
    
    public static void main(String[] args) {
        int bigMoneyWins = 0;
        int newAutomatedWins = 0;
        
        // Run 100 games with BigMoneyPlayer first
        System.out.println("Running " + GAMES_PER_SCENARIO + " games with BigMoneyPlayer going first...");
        for (int i = 0; i < GAMES_PER_SCENARIO; i++) {
            String winner = runGame(BIG_MONEY_NAME, NEW_AUTOMATED_NAME);
            if (BIG_MONEY_NAME.equals(winner)) {
                bigMoneyWins++;
            } else {
                newAutomatedWins++;
            }
        }
        
        // Run 100 games with NewAutomatedPlayer first
        System.out.println("Running " + GAMES_PER_SCENARIO + " games with NewAutomatedPlayer going first...");
        for (int i = 0; i < GAMES_PER_SCENARIO; i++) {
            String winner = runGame(NEW_AUTOMATED_NAME, BIG_MONEY_NAME);
            if (BIG_MONEY_NAME.equals(winner)) {
                bigMoneyWins++;
            } else {
                newAutomatedWins++;
            }
        }
        
        // Display results
        displayResults(bigMoneyWins, newAutomatedWins);
    }
    
    /**
     * Runs a single game with the specified player going first.
     * @param firstPlayerType the type of the first player ("BigMoneyPlayer" or "NewAutomatedPlayer")
     * @param secondPlayerType the type of the second player
     * @return the name of the winning player
     */
    private static String runGame(String firstPlayerType, String secondPlayerType) {
        List<Player> players = new ArrayList<>();
        
        if (BIG_MONEY_NAME.equals(firstPlayerType)) {
            players.add(new BigMoneyPlayer(BIG_MONEY_NAME));
            players.add(new NewAutomatedPlayer(NEW_AUTOMATED_NAME));
        } else {
            players.add(new NewAutomatedPlayer(NEW_AUTOMATED_NAME));
            players.add(new BigMoneyPlayer(BIG_MONEY_NAME));
        }
        
        try {
            Engine engine = new Engine(players);
            engine.setEventLogger(msg -> {}); // Silent logging
            GameResult result = engine.play();
            
            if (result != null && !result.playerResults().isEmpty()) {
                return result.playerResults().get(0).playerName();
            }
        } catch (Exception e) {
            System.err.println("Error during game: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Displays the comparison results.
     */
    private static void displayResults(int bigMoneyWins, int newAutomatedWins) {
        int totalGames = GAMES_PER_SCENARIO * 2;
        double bigMoneyPercentage = (bigMoneyWins * 100.0) / totalGames;
        double newAutomatedPercentage = (newAutomatedWins * 100.0) / totalGames;
        
        System.out.println("\n=== PLAYER COMPARISON RESULTS ===");
        System.out.println("Total games: " + totalGames);
        System.out.println();
        System.out.println(BIG_MONEY_NAME + " wins: " + bigMoneyWins + " (" + String.format("%.1f", bigMoneyPercentage) + "%)");
        System.out.println(NEW_AUTOMATED_NAME + " wins: " + newAutomatedWins + " (" + String.format("%.1f", newAutomatedPercentage) + "%)");
    }
}
