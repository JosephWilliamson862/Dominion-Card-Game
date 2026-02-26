/*
 * Strategy interface for action card effects in ATG.
 */
package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;

/**
 * Strategy interface for action card effects.
 * Each action card type has its own implementation that encapsulates
 * the card's behavior when played.
 */
interface ActionCardEffect {

    /**
     * Applies this action card's effect.
     *
     * @param player       the current player (for decision prompts)
     * @param turnState    the mutable turn state
     * @param playerStates all player states (for cross-player effects)
     * @param currentIdx   index of the current player
     * @throws PlayerViolationException if the player makes an invalid decision during an effect
     */
    void apply(Player player, TurnState turnState,
               List<PlayerState> playerStates, int currentIdx)
            throws PlayerViolationException;
}
