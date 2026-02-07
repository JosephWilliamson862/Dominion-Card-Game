package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.io.Reader;

/**
 * Console-controlled {@link Player} for Automation: The Game.
 * <p>
 * See <b>Milestone 1 instructions.md</b> (repo root), Story 2. Deliverables: implementation of
 * Player that prompts for input on the console when necessary; unit test coverage. Usability is graded.
 */
public final class ConsolePlayer implements Player {

    private final String name;
    /** Injected for testability; used in Story 2 to prompt and read choices. */
    @SuppressWarnings("unused")
    private final Reader input;
    /** Injected for testability; used in Story 2 to prompt and read choices. */
    @SuppressWarnings("unused")
    private final Appendable output;

    /**
     * Constructor with injected I/O for testability (e.g. pass StringReader and StringBuilder in tests).
     *
     * @param name   player name
     * @param input  source of user input (e.g. System.in wrapped in InputStreamReader, or StringReader in tests)
     * @param output destination for prompts and messages (e.g. System.out, or StringBuilder in tests)
     */
    public ConsolePlayer(String name, Reader input, Appendable output) {
        this.name = Objects.requireNonNull(name);
        this.input = Objects.requireNonNull(input);
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Decision makeDecision(GameState state, ImmutableList<Decision> options) {
        if (options.isEmpty()) {
            throw new IllegalStateException("No options");
        }
        // Stub: return last option (typically EndPhase) so harness runs with skeleton players.
        // TODO Story 2: prompt user via output, read choice via input, return chosen decision.
        // Announce phase
        try {
            output.append("\n=== " + state.phase().toString() + " Phase ===\n");
            output.append("\n=== Your Hand: " + state.currentPlayerHand().getAllCards().toString() + " ===\n");
            List<Card> allCards = new ArrayList<>();
            int score = state.currentPlayerScorePile().getScore();
            output.append("=== Your Score Pile: " + score + " ===\n");
            output.append("Available options:\n");
            for (int i = 0; i < options.size(); i++) {
                output.append((i + 1) + ". " + options.get(i).toString() + "\n");
            }
            output.append("Enter the number of your choice: ");
            // Read input
            StringBuilder sb = new StringBuilder();
            int ch;
            while ((ch = input.read()) != -1) {
                if (ch == '\n' || ch == '\r') break;
                sb.append((char) ch);
            }
            int choice = -1;
            try {
                choice = Integer.parseInt(sb.toString().trim());
            } catch (NumberFormatException e) {
                throw new PlayerViolationException("Invalid input: " + sb.toString());
            }
            if (choice < 1 || choice > options.size()) {
                throw new PlayerViolationException("Choice out of range: " + choice);
            }
            return options.get(choice - 1);
        } catch (Exception e) {
            System.err.println("Error reading input: " + e.getMessage());
            return options.get(options.size() - 1); // default to last option (e.g. EndPhase) on error
        }
    }
}
