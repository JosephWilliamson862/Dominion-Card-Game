/*
 * Decision solicitation and validation for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;

import java.util.Optional;

/**
 * Wraps the interaction with a {@link Player}: calls
 * {@link Player#makeDecision(GameState, ImmutableList)}, catches exceptions,
 * and validates the returned decision.
 *
 * <p><b>Contract:</b> The returned decision must be the <em>exact same object</em>
 * ({@code ==}, not {@code .equals()}) from the provided options list.
 * This is intentional per the ATG API specification.</p>
 */
public final class DecisionHandler {

    /**
     * Presents the given options to the player and returns the player's chosen decision.
     *
     * @param player  the player to ask
     * @param state   the current game state snapshot
     * @param options the legal decision options
     * @return the validated decision (guaranteed to be one of the options, by reference)
     * @throws PlayerViolationException if the player throws, returns null, or returns
     *                                  a decision not in the options list
     */
    public Decision getValidDecision(Player player, GameState state, ImmutableList<Decision> options)
            throws PlayerViolationException {
        Decision decision;
        try {
            decision = player.makeDecision(state, options, Optional.empty());
        } catch (Exception e) {
            throw new PlayerViolationException("Player threw from makeDecision: forfeits game.", e);
        }
        if (decision == null) {
            throw new PlayerViolationException("Player returned null: forfeits game.");
        }
        // IMPORTANT: Reference equality (==) is intentional per the ATG API contract.
        // The player must return the exact same object instance from the options list.
        for (Decision opt : options) {
            if (opt == decision) {
                return decision;
            }
        }
        throw new PlayerViolationException("Chosen decision not in options list");
    }
}
