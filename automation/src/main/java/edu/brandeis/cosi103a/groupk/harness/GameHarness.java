package edu.brandeis.cosi103a.groupk.harness;

import edu.brandeis.cosi103a.groupk.engine.ATGEngine;
import edu.brandeis.cosi103a.groupk.player.BigMoneyPlayer;
import edu.brandeis.cosi.atg.engine.Engine;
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
        // TODO Story 4: Instantiate ATGEngine and Player implementations from engine and player
        // packages; get user input for configuration (e.g. number and types of players); run
        // game; print events and report results.
        List<Player> players = new ArrayList<>();
        players.add(new BigMoneyPlayer("A"));
        players.add(new BigMoneyPlayer("B"));
        Engine engine = new ATGEngine(players);
        try {
            GameResult result = engine.play();
            System.out.println("Game finished. Results: " + result.playerResults());
        } catch (Exception e) {
            System.err.println("Game error: " + e.getMessage());
        }
    }
}
