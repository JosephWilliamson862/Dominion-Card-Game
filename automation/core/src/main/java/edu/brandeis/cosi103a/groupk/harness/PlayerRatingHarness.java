package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.Engine;
import edu.brandeis.cosi103a.groupk.player.*;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.PlayerResult;

import java.util.*;
import java.util.function.Supplier;

/**
 * FINAL Player Rating Harness (COMBINED VERSION)
 *
 * Features:
 * - Round-robin matchups (2–4 players)
 * - Fair exposure (all combinations tested)
 * - First-player fairness (especially for 2-player games)
 * - Supports all bots
 * - Tracks win%, rank, score, rating
 */
public class PlayerRatingHarness {

    private static final int NUM_GAMES_PER_MATCHUP = 1000;
    private static final Random RANDOM = new Random();

    /**
     * Full player pool (ALL bots supported)
     */
    private static final Map<Integer, Supplier<Player>> PLAYER_POOL = Map.of(
            1, () -> new BigMoneyPlayer("BigMoney-BASIC", BigMoneyPlayer.BigMoneyStrategy.BASIC),
            2, () -> new BigMoneyPlayer("BigMoney-EV", BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE),
            3, () -> new BigMoneyPlayer("BigMoney-NO_LOSE",
                    BigMoneyPlayer.BigMoneyStrategy.EXPECTED_VALUE_AND_NO_LOSE_END),
            4, () -> new IPOspam("IPOspam"),
            5, () -> new IPO9000("IPO9000"),
            6, () -> new AutomatedPlayer("AutomatedPlayer"),
            7, () -> new AutomatedPlayerv3("AutomatedPlayerv3")
    );

    private static final Map<String, PlayerStats> stats = new HashMap<>();

    public static void main(String[] args) {

        List<Integer> selectedPlayers = promptUserSelection();

        System.out.println("\nRunning ROUND-ROBIN simulation...\n");

        List<List<Integer>> matchups = generateMatchups(selectedPlayers);

        for (List<Integer> matchup : matchups) {

            // 🔥 Special handling for 2-player fairness
            if (matchup.size() == 2) {
                runTwoPlayerMatchup(matchup);
            } else {
                runMultiPlayerMatchup(matchup);
            }
        }

        printResults();
    }

    /**
     * Runs 2-player matchups with FIRST-PLAYER BALANCING
     */
    private static void runTwoPlayerMatchup(List<Integer> matchup) {

        int a = matchup.get(0);
        int b = matchup.get(1);

        for (int i = 0; i < NUM_GAMES_PER_MATCHUP; i++) {

            // A goes first
            runGame(List.of(a, b));

            // B goes first
            runGame(List.of(b, a));
        }
    }

    /**
     * Runs 3–4 player matchups (randomized order is sufficient)
     */
    private static void runMultiPlayerMatchup(List<Integer> matchup) {

        for (int i = 0; i < NUM_GAMES_PER_MATCHUP; i++) {
            runGame(matchup);
        }
    }

    /**
     * Runs a single game from player IDs
     */
    private static void runGame(List<Integer> ids) {

        List<Player> players = new ArrayList<>();

        for (int id : ids) {
            players.add(PLAYER_POOL.get(id).get());
        }

        Collections.shuffle(players, RANDOM);

        try {
            Engine engine = new Engine(players);
            engine.setEventLogger(msg -> {});
            GameResult result = engine.play();

            if (result != null) {
                record(result);
            }

        } catch (Exception e) {
            System.err.println("Game error: " + e.getMessage());
        }
    }

    /**
     * Generate all 2–4 player combinations
     */
    private static List<List<Integer>> generateMatchups(List<Integer> players) {

        List<List<Integer>> matchups = new ArrayList<>();
        int n = players.size();

        // 2-player
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                matchups.add(List.of(players.get(i), players.get(j)));

        // 3-player
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                for (int k = j + 1; k < n; k++)
                    matchups.add(List.of(players.get(i), players.get(j), players.get(k)));

        // 4-player
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                for (int k = j + 1; k < n; k++)
                    for (int l = k + 1; l < n; l++)
                        matchups.add(List.of(players.get(i), players.get(j), players.get(k), players.get(l)));

        return matchups;
    }

    /**
     * User selection
     */
    private static List<Integer> promptUserSelection() {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Select players to include:");

        for (Map.Entry<Integer, Supplier<Player>> entry : PLAYER_POOL.entrySet()) {
            System.out.println(entry.getKey() + ": " +
                    entry.getValue().get().getName());
        }

        System.out.println("Enter numbers separated by space:");

        String[] input = scanner.nextLine().trim().split("\\s+");

        Set<Integer> selected = new LinkedHashSet<>();

        for (String s : input) {
            try {
                int val = Integer.parseInt(s);
                if (PLAYER_POOL.containsKey(val)) {
                    selected.add(val);
                }
            } catch (NumberFormatException ignored) {}
        }

        if (selected.size() < 2) {
            throw new IllegalArgumentException("Must select at least 2 players.");
        }

        return new ArrayList<>(selected);
    }

    /**
     * Record stats
     */
    private static void record(GameResult result) {

        List<PlayerResult> results = result.playerResults();

        for (int i = 0; i < results.size(); i++) {

            PlayerResult pr = results.get(i);
            String name = pr.playerName();

            stats.putIfAbsent(name, new PlayerStats());
            PlayerStats s = stats.get(name);

            s.games++;
            s.totalRank += (i + 1);
            s.totalScore += pr.score();

            if (i == 0) {
                s.wins++;
            }
        }
    }

    /**
     * Print results
     */
    private static void printResults() {

        System.out.println("\n=== PLAYER RATINGS ===\n");

        System.out.printf("%-20s %-10s %-10s %-10s %-10s\n",
                "Player", "Win%", "AvgRank", "AvgScore", "Rating");

        System.out.println("----------------------------------------------------------------");

        for (Map.Entry<String, PlayerStats> entry : stats.entrySet()) {

            String name = entry.getKey();
            PlayerStats s = entry.getValue();

            double winRate = 100.0 * s.wins / s.games;
            double avgRank = (double) s.totalRank / s.games;
            double avgScore = (double) s.totalScore / s.games;

            double rating = (4 - avgRank) + (avgScore / 25.0);

            System.out.printf("%-20s %-10.2f %-10.2f %-10.2f %-10.2f\n",
                    name, winRate, avgRank, avgScore, rating);
        }
    }

    private static class PlayerStats {
        int games = 0;
        int wins = 0;
        int totalRank = 0;
        int totalScore = 0;
    }
}