/*
 * Action card effect dispatcher for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi103a.groupk.engine.DecisionHandler;
import edu.brandeis.cosi103a.groupk.engine.GameStateBuilder;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registry that maps action card types to their {@link ActionCardEffect} implementations.
 * Dispatches effect application by looking up the card type in the registry.
 *
 * <p>To add a new action card, create an {@link ActionCardEffect} implementation
 * and register it in the constructor -- no switch statement to modify.</p>
 */
public final class CardEffectHandler {

    private final Map<Card.Type, ActionCardEffect> effects;
    private Consumer<String> eventLogger = event -> {};

    public CardEffectHandler(Supply supply, DecisionHandler decisionHandler,
                      GameStateBuilder stateBuilder) {
        this.effects = Map.of(
                Card.Type.CODE_REVIEW, new CodeReviewEffect(),
                Card.Type.EVERGREEN_TEST, new EvergreenTestEffect(supply),
                Card.Type.REFACTOR, new RefactorEffect(supply, decisionHandler, stateBuilder)
        );
    }

    /**
     * Sets the event logger for broadcasting game events to the harness.
     */
    public void setEventLogger(Consumer<String> eventLogger) {
        this.eventLogger = eventLogger;
    }

    /**
     * Applies the effect of the given action card.
     * If the card type has no registered effect, this method does nothing.
     *
     * @param card         the action card that was played
     * @param player       the current player (for decision prompts)
     * @param turnState    the mutable turn state
     * @param playerStates all player states (for cross-player effects)
     * @param currentIdx   index of the current player
     * @throws PlayerViolationException if the player makes an invalid decision during an effect
     */
    public void applyEffect(Card card, Player player, TurnState turnState,
                     List<PlayerState> playerStates, int currentIdx)
            throws PlayerViolationException {
        ActionCardEffect effect = effects.get(card.type());
        if (effect != null) {
            effect.apply(player, turnState, playerStates, currentIdx);
            eventLogger.accept(player.getName() + " resolved the effect of " + card.type().name() + ".");
        }
    }
}
