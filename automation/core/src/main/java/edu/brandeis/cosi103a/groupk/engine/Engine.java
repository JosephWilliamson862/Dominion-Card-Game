/*
 * ATG Engine implementation for Automation: The Game (ATG) API 1.5.x.
 * Thin orchestrator that delegates to modular components.
 */

package edu.brandeis.cosi103a.groupk.engine;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.effects.CardEffectHandler;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameStartEvent;
import edu.brandeis.cosi.atg.event.GameEndEvent;
import edu.brandeis.cosi.atg.event.EndTurnEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableList;

/**
 * Implementation of the ATG API {@link edu.brandeis.cosi.atg.engine.Engine} interface.
 * Orchestrates a full game of Automation: The Game by delegating to:
 * <ul>
 *     <li>{@link Supply} — card supply management</li>
 *     <li>{@link PlayerState} — per-player deck/hand/discard</li>
 *     <li>{@link TurnState} — mutable per-turn context</li>
 *     <li>{@link DecisionHandler} — decision solicitation and validation</li>
 *     <li>{@link PhaseRunner} — turn phase execution</li>
 *     <li>{@link edu.brandeis.cosi103a.groupk.engine.effects.CardEffectHandler} — action card effect resolution</li>
 *     <li>{@link Scorer} — scoring and result building</li>
 * </ul>
 *
 * Usage: {@code new Engine(players).play(); }
 */
public final class Engine implements edu.brandeis.cosi.atg.engine.Engine {

    /** Maximum number of full turns (one per player per iteration) before forcing game end. */
    private static final int MAX_TURNS = 1000;
    private static final String TURN_START_VP_FORMAT = "Victory Points: %d";

    private final List<Player> players;
    private final int numPlayers;
    private final Supply supply;
    private final List<PlayerState> playerStates;
    private final TurnState turnState;
    private final DecisionHandler decisionHandler;
    private final GameStateBuilder stateBuilder;
    private final CardEffectHandler cardEffectHandler;
    private final PhaseRunner phaseRunner;
    private final Scorer scorer;
    private final Random random;
    private final EventHistoryObserver eventHistoryObserver;
    private Consumer<String> eventLogger = event -> {};
    private GameObserver observer;
    private GameObserver effectiveObserver;

    /**
     * Creates an engine for a game with the given players.
     *
     * @param players list of 2 to 4 players (API requires at most 4)
     * @throws IllegalArgumentException if players is null, size &gt; 4, or size &lt; 2
     */
    public Engine(List<Player> players) {
        if (players == null) {
            throw new IllegalArgumentException("players must not be null");
        }
        if (players.size() > 4) {
            throw new IllegalArgumentException("at most 4 players allowed, got " + players.size());
        }
        if (players.size() < 2) {
            throw new IllegalArgumentException("at least 2 players required, got " + players.size());
        }
        this.players = new ArrayList<>(players);
        this.numPlayers = this.players.size();
        this.random = new Random();
        this.supply = new Supply();
        this.turnState = new TurnState();
        this.decisionHandler = new DecisionHandler();
        this.stateBuilder = new GameStateBuilder();
        this.cardEffectHandler = new CardEffectHandler(supply, decisionHandler, stateBuilder);
        this.eventHistoryObserver = new EventHistoryObserver();
        this.effectiveObserver = eventHistoryObserver;
        this.phaseRunner = new PhaseRunner(supply, decisionHandler, cardEffectHandler, stateBuilder, effectiveObserver);
        this.cardEffectHandler.setObserver(effectiveObserver);
        this.scorer = new Scorer();

        this.playerStates = new ArrayList<>(numPlayers);
        for (int i = 0; i < numPlayers; i++) {
            this.playerStates.add(new PlayerState(random));
        }
    }
    public void setEventLogger(Consumer<String> logger) {
        this.eventLogger = logger;
        this.phaseRunner.setEventLogger(logger);
        this.cardEffectHandler.setEventLogger(logger);
    }


    // Sets observer for engine and all components that need to emit events
    @Override
    public void setObserver(GameObserver observer) {
        this.observer = observer;
        if (observer == null) {
            this.effectiveObserver = eventHistoryObserver;
        } else {
            this.effectiveObserver = (state, event) -> {
                eventHistoryObserver.notifyEvent(state, event);
                observer.notifyEvent(state, event);
            };
        }
        phaseRunner.setObserver(this.effectiveObserver);
        cardEffectHandler.setObserver(this.effectiveObserver);
    }

    public GameObserver getObserver() {
        return this.observer;
    }

    /**
     * Returns the observer that stores all emitted events for later inspection.
     */
    public EventHistoryObserver getEventHistoryObserver() {
        return this.eventHistoryObserver;
    }

    /**
     * Returns a snapshot of all observed events in emission order.
     */
    public List<EventHistoryObserver.ObservedEvent> getObservedEvents() {
        return Collections.unmodifiableList(eventHistoryObserver.getEvents());
    }

    public void notifyObserver(GameState state, Event event) {
        if (effectiveObserver != null) {
            effectiveObserver.notifyEvent(state, event);
        }
    }

    
    /**
     * Runs one full game and returns the results.
     *
     * @return game result with player results sorted by score descending
     * @throws PlayerViolationException if a player returns an invalid decision or throws from makeDecision
     */
    @Override
    public GameResult play() throws PlayerViolationException {
        supply.init(numPlayers);
        initPlayerDecks();
        turnState.setCurrentPlayerIndex(0);
        int turnCount = 0;

        // Game loop: take turns until game end (Framework pile empty) or max turns
        while (true) {
            turnCount++;
            if (turnCount > MAX_TURNS) {
                break;
            }

            int currentIdx = turnState.getCurrentPlayerIndex();
            Player currentPlayer = players.get(currentIdx);
            PlayerState currentPlayerState = playerStates.get(currentIdx);
            int currentVp = VictoryPointCalculator.computeOwnedCardVp(currentPlayerState.getAllCards());
            eventLogger.accept("\n--- " + currentPlayer.getName() + "'s Turn ---");
            eventLogger.accept(String.format(TURN_START_VP_FORMAT, currentVp));

            if (turnCount == 1) {
                turnState.reset();
                ImmutableList<String> playerNames = players.stream().map(Player::getName).collect(ImmutableList.toImmutableList());
                GameStartEvent startEvent = new GameStartEvent(playerNames, supply.buildAllCardStacks());
                notifyObserver(stateBuilder.build(players.get(0), turnState, playerStates.get(0), supply), startEvent);
            }

            // ACTION phase
            turnState.reset();
            phaseRunner.runActionPhase(currentPlayer, turnState, players, playerStates, currentIdx);

            // MONEY phase
            turnState.setPhase(GameState.TurnPhase.MONEY);
            phaseRunner.runMoneyPhase(currentPlayer, turnState, currentPlayerState);

            // BUY phase
            turnState.setPhase(GameState.TurnPhase.BUY);
            boolean gameOver = phaseRunner.runBuyPhase(currentPlayer, turnState, currentPlayerState);
            if (gameOver) {
                break;
            }

            // Check game end after buy phase
            if (supply.isFrameworkPileEmpty()) {
                break;
            }

            // CLEANUP: discard hand and in-play, draw up to 5
            phaseRunner.runCleanup(turnState, currentPlayerState);
            turnState.advancePlayer(numPlayers);
            EndTurnEvent turnEndEvent = new EndTurnEvent();
            GameState endTurnState = stateBuilder.build(players.get(0), turnState, playerStates.get(0), supply);
            notifyObserver(endTurnState, turnEndEvent);
        }
        GameResult result = scorer.buildGameResult(players, playerStates);
        GameEndEvent endEvent = new GameEndEvent(supply.buildAllCardStacks(), result);
        notifyObserver(stateBuilder.build(players.get(0), turnState, playerStates.get(0), supply), endEvent);
        return result;
    }

    /**
     * Initializes each player's starting deck using the supply to mint cards.
     */
    private void initPlayerDecks() {
        for (int p = 0; p < numPlayers; p++) {
            List<Card> startingCards = new ArrayList<>();
            startingCards.addAll(supply.createStartingCards(Card.Type.METHOD, 3));
            startingCards.addAll(supply.createStartingCards(Card.Type.BITCOIN, 7));
            playerStates.get(p).initDeck(startingCards, 5);
        }
    }
}
