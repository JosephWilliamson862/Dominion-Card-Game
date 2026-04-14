/*
 * Card supply management for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableMap;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.event.*;
import edu.brandeis.cosi.atg.state.*;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the shared card supply: initialization, availability checks,
 * taking cards, and building {@link CardStacks} snapshots.
 *
 * <p>All card creation (including starting player cards) goes through this class
 * so that {@code nextCardId} is never split across modules.</p>
 */
public final class Supply {

    /** Supply: card type -> remaining count. */
    private final Map<Card.Type, Integer> supply;
    /** Unique id for each card created; never reused. */
    private int nextCardId;

    Supply() {
        this.supply = new EnumMap<>(Card.Type.class);
        this.nextCardId = 0;
    }

    /**
     * Initializes (or re-initializes) the supply for a game.
     *
     * @param numPlayers number of players (affects Bug card count)
     */
    void init(int numPlayers) {
        supply.clear();
        nextCardId = 0;
        supply.put(Card.Type.BITCOIN, 60);
        supply.put(Card.Type.ETHEREUM, 40);
        supply.put(Card.Type.DOGECOIN, 30);
        supply.put(Card.Type.METHOD, 14);
        supply.put(Card.Type.MODULE, 8);
        supply.put(Card.Type.FRAMEWORK, 8);
        supply.put(Card.Type.BUG, 10 * numPlayers);
        supply.put(Card.Type.REFACTOR, 10);
        supply.put(Card.Type.CODE_REVIEW, 10);
        supply.put(Card.Type.EVERGREEN_TEST, 10);
        supply.put(Card.Type.BACKLOG, 10);
        supply.put(Card.Type.DAILY_SCRUM, 10);
        supply.put(Card.Type.IPO, 10);
        supply.put(Card.Type.HACK, 10);
        supply.put(Card.Type.MONITORING, 10);
        supply.put(Card.Type.TECH_DEBT, 10);
        supply.put(Card.Type.PARALLELIZATION, 10);
        supply.put(Card.Type.SPRINT_PLANNING, 10);
        supply.put(Card.Type.MERGE_CONFLICT, 10);
        supply.put(Card.Type.RANSOMWARE, 10);
        supply.put(Card.Type.DEPLOYMENT_PIPELINE, 10);
        supply.put(Card.Type.UNIT_TEST, 10);
    }

    /**
     * Creates starting cards for a player's initial deck.
     * Does <b>not</b> decrement the supply counts (starting cards are separate from the supply).
     *
     * @param type  the card type to create
     * @param count number of cards to create
     * @return list of newly minted cards
     */
    List<Card> createStartingCards(Card.Type type, int count) {
        List<Card> cards = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            cards.add(new Card(type, nextCardId++));
        }
        return cards;
    }

    /**
     * Takes one card of the given type from the supply.
     * Decrements the supply count and returns a new {@link Card}.
     *
     * @param type the card type to take
     * @return the newly created card, or {@code null} if the supply is empty for that type
     */
    public Card take(Card.Type type, GameObserver observer, GameState state, String PlayerName) {
        int count = supply.getOrDefault(type, 0);
        if (count <= 0) return null;
        if (observer != null) {
            observer.notifyEvent(state, new GainCardEvent(type, PlayerName));
        }
        supply.put(type, count - 1);
        return new Card(type, nextCardId++);
    }

    /**
     * Returns whether at least one card of the given type is available.
     */
    public boolean isAvailable(Card.Type type) {
        return supply.getOrDefault(type, 0) > 0;
    }

    /**
     * Returns the number of cards available for the given type.
     */
    int getCount(Card.Type type) {
        return supply.getOrDefault(type, 0);
    }

    /**
     * Returns {@code true} if the Framework pile is empty (game-end condition).
     */
    boolean isFrameworkPileEmpty() {
        return supply.getOrDefault(Card.Type.FRAMEWORK, 0) <= 0;
    }

    public int getEmptyPileCount() {
        int emptyPiles = 0;
        for (Card.Type cardType : Card.Type.values()) {
            if (supply.containsKey(cardType) && supply.getOrDefault(cardType, 0) == 0) {
                emptyPiles++;
            }
        }
        return emptyPiles;
    }

    /**
     * Builds a {@link CardStacks} snapshot of cards the player can afford.
     *
     * @param maxCost maximum cost a card type can have to be included
     * @return an immutable CardStacks containing available types at or below maxCost
     */
    CardStacks buildCardStacks(int maxCost) {
        Map<Card.Type, Integer> counts = new HashMap<>();
        for (Card.Type t : Card.Type.values()) {
            int avail = supply.getOrDefault(t, 0);
            if (avail > 0 && t.cost() <= maxCost) {
                counts.put(t, avail);
            }
        }
        return new CardStacks(ImmutableMap.copyOf(counts));
    }

    /**
     * Builds a {@link CardStacks} snapshot of the full current supply.
     * Used for building supply state in GameStartEvent and GameEndEvent.
     */
    public CardStacks buildAllCardStacks() {
        Map<Card.Type, Integer> counts = new EnumMap<>(Card.Type.class);
        for (Card.Type t : Card.Type.values()) {
            if (supply.containsKey(t)) {
                counts.put(t, supply.getOrDefault(t, 0));
            }
        }
        return new CardStacks(ImmutableMap.copyOf(counts));
    }
}
