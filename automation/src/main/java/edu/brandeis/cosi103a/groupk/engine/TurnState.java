/*
 * Mutable per-turn context for a single player's turn in ATG.
 */
package edu.brandeis.cosi103a.groupk.engine;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.state.GameState;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds all mutable state that changes during a single turn:
 * phase, available actions, spendable money, available buys,
 * cards in play, and the current player index.
 *
 * <p>Passed to {@link PhaseRunner} and {@link edu.brandeis.cosi103a.groupk.engine.effects.CardEffectHandler} so they
 * can read and write turn-level state without accessing Engine internals.</p>
 */
public final class TurnState {

    private GameState.TurnPhase phase;
    private int availableActions;
    private int spendableMoney;
    private int availableBuys;
    private int cardCostReduction;
    private final ArrayList<Card> inPlay;
    private int currentPlayerIndex;

    TurnState() {
        this.inPlay = new ArrayList<>();
        this.currentPlayerIndex = 0;
    }

    /**
     * Resets turn state for the beginning of a new turn.
     * Sets phase to ACTION, 1 action, 0 money, 1 buy, and clears in-play cards.
     */
    void reset() {
        this.phase = GameState.TurnPhase.ACTION;
        this.availableActions = 1;
        this.spendableMoney = 0;
        this.availableBuys = 1;
        this.cardCostReduction = 0;
        this.inPlay.clear();
    }

    // --- Getters ---

    public GameState.TurnPhase getPhase() {
        return phase;
    }

    int getAvailableActions() {
        return availableActions;
    }

    int getSpendableMoney() {
        return spendableMoney;
    }

    int getAvailableBuys() {
        return availableBuys;
    }

    int getCardCostReduction() {
        return cardCostReduction;
    }

    /**
     * Returns the mutable list of cards played this turn.
     * Callers may add to or read from this list directly.
     */
    public ArrayList<Card> getInPlay() {
        return inPlay;
    }

    int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    // --- Setters ---

    void setPhase(GameState.TurnPhase phase) {
        this.phase = phase;
    }

    void setAvailableActions(int availableActions) {
        this.availableActions = availableActions;
    }

    public void addAvailableActions(int delta) {
        this.availableActions += delta;
    }

    void decrementAvailableActions() {
        this.availableActions--;
    }

    void setSpendableMoney(int spendableMoney) {
        this.spendableMoney = spendableMoney;
    }

    public void addSpendableMoney(int delta) {
        this.spendableMoney += delta;
    }

    void subtractSpendableMoney(int delta) {
        this.spendableMoney -= delta;
    }

    void setAvailableBuys(int availableBuys) {
        this.availableBuys = availableBuys;
    }

    public void addAvailableBuys(int delta) {
        this.availableBuys += delta;
    }

    void decrementAvailableBuys() {
        this.availableBuys--;
    }

    public void addCardCostReduction(int delta) {
        this.cardCostReduction += delta;
    }

    void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    /**
     * Advances to the next player in round-robin order.
     *
     * @param numPlayers total number of players
     */
    void advancePlayer(int numPlayers) {
        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % numPlayers;
    }
}
