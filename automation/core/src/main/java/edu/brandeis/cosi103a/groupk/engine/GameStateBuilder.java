/*
 * Utility for building GameState snapshots in ATG.
 */
package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.CardStacks;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;

import java.util.Objects;

/**
 * Builds {@link GameState} snapshots from the current turn state, player state, and supply.
 * Used by {@link PhaseRunner} and {@link edu.brandeis.cosi103a.groupk.engine.effects.CardEffectHandler} when prompting players for decisions.
 */
public final class GameStateBuilder {

    /**
     * Builds an immutable {@link GameState} snapshot.
     *
     * @param player      the current player (for name)
     * @param turnState   the current turn state
     * @param playerState the current player's state (for hand)
     * @param supply      the card supply (for buyable stacks)
     * @return a GameState reflecting the current game situation
     */
    public GameState build(Player player, TurnState turnState, PlayerState playerState, Supply supply) {
        String name = player.getName();
        ImmutableList<Card> played = ImmutableList.copyOf(Objects.requireNonNull(turnState.getInPlay(), "inPlay"));
        ImmutableList<Card> unplayed = ImmutableList.copyOf(Objects.requireNonNull(playerState.getHand(), "hand"));
        Hand hand = new Hand(played, unplayed);
        CardStacks buyable = supply.buildCardStacks(turnState.getSpendableMoney());
        return new GameState(
                name, hand, turnState.getPhase(),
                turnState.getAvailableActions(),
                turnState.getSpendableMoney(),
                turnState.getAvailableBuys(),
                buyable
        );
    }
}
