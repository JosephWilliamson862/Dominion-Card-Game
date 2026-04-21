package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi103a.groupk.player.*;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Compares BigMoneyPlayer against NewAutomatedPlayer by running 200 games
 * (100 with each player going first) and displaying win percentages. Will be useful in the future for
 * testing as we add more players and attempt to improve
 */
public class PlayerComparison {
    
    private static final int GAMES_PER_SCENARIO = 5000;
    private static final String BIG_MONEY_NAME = "BigMoneyPlayer";
    private static final String AUTOMATED_NAME = "AutomatedPlayer";
    private static final String AUTOMATED_V2_NAME = "AutomatedPlayerv2";
    private static final String AUTOMATED_V3_NAME = "AutomatedPlayerv3";
    private static final String IPO_SPAM_NAME = "IPOspam";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int firstChoice = promptPlayerChoice(scanner, "Select first player (1/2/3/4/5): ");
        int secondChoice = promptPlayerChoice(scanner, "Select second player (1/2/3/4/5): ");

        String firstPlayerType = playerTypeFromChoice(firstChoice);
        String secondPlayerType = playerTypeFromChoice(secondChoice);

        int firstPlayerWins = 0;
        int secondPlayerWins = 0;

        System.out.println("Running " + GAMES_PER_SCENARIO + " games with " + firstPlayerType + " going first...");
        for (int i = 0; i < GAMES_PER_SCENARIO; i++) {
            String winner = runGame(firstPlayerType, secondPlayerType);
            if (firstPlayerType.equals(winner)) {
                firstPlayerWins++;
            } else {
                secondPlayerWins++;
            }
        }
        
        System.out.println("Running " + GAMES_PER_SCENARIO + " games with " + secondPlayerType + " going first...");
        for (int i = 0; i < GAMES_PER_SCENARIO; i++) {
            String winner = runGame(secondPlayerType, firstPlayerType);
            if (firstPlayerType.equals(winner)) {
                firstPlayerWins++;
            } else {
                secondPlayerWins++;
            }
        }
        
        displayResults(firstPlayerType, firstPlayerWins, secondPlayerType, secondPlayerWins);
    }

    private static int promptPlayerChoice(Scanner scanner, String prompt) {
        while (true) {
            System.out.println("Choose player type: 1 = BigMoney, 2 = Automated, 3 = Automated v2, 4 = Automated v3, 5 = IPOspam");
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if ("1".equals(input) || "2".equals(input) || "3".equals(input) || "4".equals(input) || "5".equals(input)) {
                return Integer.parseInt(input);
            }
            System.out.println("Invalid choice. Please enter 1, 2, 3, 4, or 5.");
        }
    }

    private static String playerTypeFromChoice(int choice) {
        return switch (choice) {
            case 1 -> BIG_MONEY_NAME;
            case 2 -> AUTOMATED_NAME;
            case 3 -> AUTOMATED_V2_NAME;
            case 4 -> AUTOMATED_V3_NAME;
            case 5 -> IPO_SPAM_NAME;
            default -> throw new IllegalArgumentException("Unsupported choice: " + choice);
        };
    }
    
    /**
     * Runs a single game with the specified player going first.
     * @param firstPlayerType the type of the first player
     * @param secondPlayerType the type of the second player
     * @return the name of the winning player
     */
    private static String runGame(String firstPlayerType, String secondPlayerType) {
        List<Player> players = new ArrayList<>();

        players.add(createPlayer(firstPlayerType));
        players.add(createPlayer(secondPlayerType));
        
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

    private static Player createPlayer(String playerType) {
        if (BIG_MONEY_NAME.equals(playerType)) {
            return new BigMoneyPlayer(BIG_MONEY_NAME);
        }
        if (AUTOMATED_NAME.equals(playerType)) {
            return new AutomatedPlayer(AUTOMATED_NAME);
        }
        if (AUTOMATED_V2_NAME.equals(playerType)) {
            return new AutomatedPlayerv2(AUTOMATED_V2_NAME);
        }
        if (AUTOMATED_V3_NAME.equals(playerType)) {
            return new AutomatedPlayerv3(AUTOMATED_V3_NAME);
        }
        if (IPO_SPAM_NAME.equals(playerType)) {
            return new IPOspam(IPO_SPAM_NAME);
        }
        throw new IllegalArgumentException("Unknown player type: " + playerType);
    }
    
    /**
     * Displays the comparison results.
     */
    private static void displayResults(String firstPlayerType, int firstPlayerWins,
                                       String secondPlayerType, int secondPlayerWins) {
        int totalGames = GAMES_PER_SCENARIO * 2;
        double firstPlayerPercentage = (firstPlayerWins * 100.0) / totalGames;
        double secondPlayerPercentage = (secondPlayerWins * 100.0) / totalGames;
        
        System.out.println("\n=== PLAYER COMPARISON RESULTS ===");
        System.out.println("Total games: " + totalGames);
        System.out.println();
        System.out.println(firstPlayerType + " wins: " + firstPlayerWins + " (" + String.format("%.1f", firstPlayerPercentage) + "%)");
        System.out.println(secondPlayerType + " wins: " + secondPlayerWins + " (" + String.format("%.1f", secondPlayerPercentage) + "%)");
    }
}
