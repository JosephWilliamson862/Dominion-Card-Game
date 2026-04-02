/*
 * Per-player deck, hand, and discard pile management for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine;

import edu.brandeis.cosi.atg.cards.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * Encapsulates one player's deck (draw pile), hand, and discard pile.
 * Handles drawing cards (with reshuffle), discarding, and removing cards from hand.
 */
public final class PlayerState {

    private final LinkedList<Card> deck;
    private final ArrayList<Card> hand;
    private final ArrayList<Card> discard;
    private final Random random;

    PlayerState(Random random) {
        this.deck = new LinkedList<>();
        this.hand = new ArrayList<>();
        this.discard = new ArrayList<>();
        this.random = random;
    }

    /**
     * Initializes this player's starting deck with the given cards,
     * shuffles it, clears hand and discard, then draws an opening hand.
     *
     * @param startingCards the cards to place in the deck before shuffling
     * @param handSize      number of cards to draw for the opening hand
     */
    void initDeck(List<Card> startingCards, int handSize) {
        deck.clear();
        deck.addAll(startingCards);
        Collections.shuffle(deck, random);
        hand.clear();
        discard.clear();
        drawCards(handSize);
    }

    /**
     * Draws up to {@code count} cards from the deck into the hand.
     * If the deck runs out, the discard pile is reshuffled into the deck.
     *
     * @param count number of cards to draw
     */
    public void drawCards(int count) {
        for (int i = 0; i < count; i++) {
            if (deck.isEmpty()) {
                if (discard.isEmpty()) break;
                deck.addAll(discard);
                discard.clear();
                Collections.shuffle(deck, random);
            }
            if (!deck.isEmpty()) {
                hand.add(deck.poll());
            }
        }
    }

    /**
     * Removes a specific card from the hand.
     *
     * @param card the card to remove
     */
    void removeFromHand(Card card) {
        hand.remove(card);
    }

    /**
     * Adds a card directly to the discard pile (e.g. gained or bought cards).
     *
     * @param card the card to add
     */
    public void addToDiscard(Card card) {
        discard.add(card);
    }

    /**
     * Discards all cards from the hand and the given in-play cards,
     * then draws a new hand of {@code drawCount} cards.
     * Used during the CLEANUP phase.
     *
     * @param inPlayCards cards currently in play to discard
     * @param drawCount  number of cards to draw for the new hand
     */
    void cleanup(List<Card> inPlayCards, int drawCount) {
        discard.addAll(hand);
        discard.addAll(inPlayCards);
        hand.clear();
        drawCards(drawCount);
    }

    /**
     * Returns the mutable hand list. Callers may read from it to build options.
     */
    public ArrayList<Card> getHand() {
        return hand;
    }

    /**
     * Returns all cards this player owns (deck + hand + discard).
     */
    List<Card> getAllCards() {
        List<Card> all = new ArrayList<>();
        all.addAll(deck);
        all.addAll(hand);
        all.addAll(discard);
        return all;
    }
}
