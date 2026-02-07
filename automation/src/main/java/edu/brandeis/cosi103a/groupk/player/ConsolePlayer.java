package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;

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
                output.append("Invalid input. Defaulting to last option.\n");
                return options.get(options.size() - 1);
            }
            if (choice < 1 || choice > options.size()) {
                output.append("Choice out of range. Defaulting to last option.\n");
                return options.get(options.size() - 1);
            }
            return options.get(choice - 1);
        } catch (Exception e) {
            try {
                output.append("Error reading input. Defaulting to last option.\n");
            } catch (Exception ignored) {}
            return options.get(options.size() - 1);
        }
    }
}
