/*
 * Action card effect dispatcher for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine.effects;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.DecisionHandler;
import edu.brandeis.cosi103a.groupk.engine.GameStateBuilder;
import edu.brandeis.cosi103a.groupk.engine.PlayerState;
import edu.brandeis.cosi103a.groupk.engine.Supply;
import edu.brandeis.cosi103a.groupk.engine.TurnState;

import java.util.List;
import java.util.HashMap;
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
    private final GameStateBuilder stateBuilder;
    private Consumer<String> eventLogger = event -> {};
    private GameObserver observer;

    public CardEffectHandler(Supply supply, DecisionHandler decisionHandler,
                      GameStateBuilder stateBuilder) {
        this.stateBuilder = stateBuilder;
        Map<Card.Type, ActionCardEffect> registry = new HashMap<>();
        EffectResolver resolver = (card, players, turnState, playerStates, currentIdx) -> {
            ActionCardEffect effect = registry.get(card.type());
            if (effect != null) {
            GameState state = stateBuilder.build(players.get(currentIdx), turnState, playerStates.get(currentIdx), supply);
            effect.apply(players, turnState, playerStates, currentIdx, observer, state);
            }
        };

        registry.put(Card.Type.BACKLOG, new BacklogEffect(decisionHandler, stateBuilder, supply));
        registry.put(Card.Type.DAILY_SCRUM, new DailyScrumEffect());
        registry.put(Card.Type.IPO, new IpoEffect());
        registry.put(Card.Type.HACK, new HackEffect(decisionHandler, stateBuilder, supply));
        registry.put(Card.Type.MONITORING, new MonitoringEffect());
        registry.put(Card.Type.TECH_DEBT, new TechDebtEffect(decisionHandler, stateBuilder, supply));
        registry.put(Card.Type.REFACTOR, new RefactorEffect(supply, decisionHandler, stateBuilder));
        registry.put(Card.Type.PARALLELIZATION,
            new ParallelizationEffect(decisionHandler, stateBuilder, supply, resolver));
        registry.put(Card.Type.CODE_REVIEW, new CodeReviewEffect());
        registry.put(Card.Type.EVERGREEN_TEST,
            new EvergreenTestEffectV2(supply));
        registry.put(Card.Type.SPRINT_PLANNING, new SprintPlanningEffect());
        registry.put(Card.Type.MERGE_CONFLICT,
            new MergeConflictEffect(decisionHandler, stateBuilder, supply));
        registry.put(Card.Type.RANSOMWARE,
            new RansomwareEffect(decisionHandler, stateBuilder, supply));
        registry.put(Card.Type.DEPLOYMENT_PIPELINE, new DeploymentPipelineEffect());
        registry.put(Card.Type.UNIT_TEST, new UnitTestEffect(decisionHandler, stateBuilder, supply));

        this.effects = Map.copyOf(registry);
    }

    /**
     * Sets the event logger for broadcasting game events to the harness.
     */
    public void setEventLogger(Consumer<String> eventLogger) {
        this.eventLogger = eventLogger;
    }

    /**
     * Sets the observer to receive game events.
     */
    public void setObserver(GameObserver observer) {
        this.observer = observer;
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
     * @param supply       the game supply
     * @throws PlayerViolationException if the player makes an invalid decision during an effect
     */
    public void applyEffect(Card card, List<Player> players, TurnState turnState,
                     List<PlayerState> playerStates, int currentIdx, Supply supply)
            throws PlayerViolationException {
        ActionCardEffect effect = effects.get(card.type());
        if (effect != null) {
            GameState state = stateBuilder.build(players.get(currentIdx), turnState, playerStates.get(currentIdx), supply);
            effect.apply(players, turnState, playerStates, currentIdx, observer, state);
            eventLogger.accept(players.get(currentIdx).getName()
                    + " resolved the effect of " + card.type().name() + ".");
        }
    }

    @FunctionalInterface
    interface EffectResolver {
        void apply(Card card, List<Player> players, TurnState turnState,
                   List<PlayerState> playerStates, int currentIdx)
                throws PlayerViolationException;
    }
}
