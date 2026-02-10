/*
 * ATG Engine implementation for Automation: The Game (ATG) API 1.5.x.
 * Implements the game loop, turn phases (ACTION, MONEY, BUY, CLEANUP, GAIN), and all card types.
 */

package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.decisions.GainCardDecision;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.decisions.TrashCardDecision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.CardStacks;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;
import edu.brandeis.cosi.atg.state.PlayerResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Implementation of the ATG API {@link edu.brandeis.cosi.atg.engine.Engine} interface.
 * Runs a full game of Automation: The Game with ACTION, MONEY, BUY, CLEANUP, and GAIN phases.
 * Usage: {@code new Engine(players).play(); }
 */
public final class Engine implements edu.brandeis.cosi.atg.engine.Engine {

    /** Maximum number of full turns (one per player per iteration) before forcing game end. */
    private static final int MAX_TURNS = 1000;

    private final List<Player> players;
    private final int numPlayers;
    /** Unique id for each card created; never reused. */
    private int nextCardId;
    /** Supply: card type -> count. */
    private final Map<Card.Type, Integer> supply;
    /** Per-player: index -> (deck draw pile, hand, discard). */
    private final List<LinkedList<Card>> decks;
    private final List<ArrayList<Card>> hands;
    private final List<ArrayList<Card>> discards;
    /** Current turn state. */
    private int currentPlayerIndex;
    private GameState.TurnPhase phase;
    private int availableActions;
    private int spendableMoney;
    private int availableBuys;
    /** Cards played this turn (moved from hand for ACTION/MONEY). */
    private final ArrayList<Card> inPlay;
    private final Random random;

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
        this.nextCardId = 0;
        this.supply = new EnumMap<>(Card.Type.class);
        this.decks = new ArrayList<>(numPlayers);
        this.hands = new ArrayList<>(numPlayers);
        this.discards = new ArrayList<>(numPlayers);
        this.inPlay = new ArrayList<>();
        this.random = new Random();
        for (int i = 0; i < numPlayers; i++) {
            this.decks.add(new LinkedList<>());
            this.hands.add(new ArrayList<>());
            this.discards.add(new ArrayList<>());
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
        initSupply();
        initPlayerDecks();
        currentPlayerIndex = 0; // starting player: index 0 per common convention
        nextCardId = 0;
        int turnCount = 0;

        // Game loop: take turns until game end (Framework pile empty) or max turns
        while (true) {
            turnCount++;
            if (turnCount > MAX_TURNS) {
                break;
            }
            // ACTION phase
            phase = GameState.TurnPhase.ACTION;
            availableActions = 1;
            spendableMoney = 0;
            availableBuys = 1;
            inPlay.clear();
            runActionPhase();
            // MONEY phase
            phase = GameState.TurnPhase.MONEY;
            runMoneyPhase();
            // BUY phase
            phase = GameState.TurnPhase.BUY;
            runBuyPhase();
            // Check game end immediately after the buy that empties Framework pile
            if (isFrameworkPileEmpty()) {
                break;
            }
            // CLEANUP: discard hand and in-play, draw up to 5
            runCleanup();
            currentPlayerIndex = (currentPlayerIndex + 1) % numPlayers;
        }

        return buildGameResult();
    }

    private void initSupply() {
        supply.clear();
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
    }

    private void initPlayerDecks() {
        for (int p = 0; p < numPlayers; p++) {
            LinkedList<Card> deck = decks.get(p);
            deck.clear();
            for (int i = 0; i < 3; i++) {
                deck.add(new Card(Card.Type.METHOD, nextCardId++));
            }
            for (int i = 0; i < 7; i++) {
                deck.add(new Card(Card.Type.BITCOIN, nextCardId++));
            }
            Collections.shuffle(deck, random);
            hands.get(p).clear();
            discards.get(p).clear();
            drawCards(p, 5);
        }
    }

    private boolean isFrameworkPileEmpty() {
        return supply.getOrDefault(Card.Type.FRAMEWORK, 0) <= 0;
    }

    private void runActionPhase() throws PlayerViolationException {
        while (availableActions > 0) {
            ArrayList<Card> hand = hands.get(currentPlayerIndex);
            List<Card> actionCards = new ArrayList<>();
            for (Card c : hand) {
                if (c.getCategory() == Card.Type.Category.ACTION) {
                    actionCards.add(c);
                }
            }
            ImmutableList.Builder<Decision> options = ImmutableList.builder();
            for (Card c : actionCards) {
                options.add(new PlayCardDecision(c));
            }
            options.add(new EndPhaseDecision(GameState.TurnPhase.ACTION));
            ImmutableList<Decision> opts = options.build();
            if (opts.isEmpty()) {
                opts = ImmutableList.of(new EndPhaseDecision(GameState.TurnPhase.ACTION));
            }
            GameState state = buildGameState(hand, opts);
            Decision decision = getValidDecision(opts, state);
            if (decision instanceof EndPhaseDecision) {
                return;
            }
            if (decision instanceof PlayCardDecision) {
                PlayCardDecision play = (PlayCardDecision) decision;
                hand.remove(play.card());
                inPlay.add(play.card());
                availableActions--;
                applyActionCardEffect(play.card());
            }
        }
    }

    private void applyActionCardEffect(Card card) throws PlayerViolationException {
        switch (card.type()) {
            case CODE_REVIEW:
                availableActions += 2;
                drawCards(currentPlayerIndex, 1);
                break;
            case EVERGREEN_TEST:
                drawCards(currentPlayerIndex, 2);
                for (int p = 0; p < numPlayers; p++) {
                    if (p != currentPlayerIndex && supply.getOrDefault(Card.Type.BUG, 0) > 0) {
                        takeFromSupply(Card.Type.BUG, p, true);
                    }
                }
                break;
            case REFACTOR:
                runRefactorEffect();
                break;
            default:
                break;
        }
    }

    private void runRefactorEffect() throws PlayerViolationException {
        ArrayList<Card> hand = hands.get(currentPlayerIndex);
            if (hand.isEmpty()) {
                return;
            }
            ImmutableList.Builder<Decision> opts = ImmutableList.builder();
            for (Card c : hand) {
                opts.add(new TrashCardDecision(c));
            }
            ImmutableList<Decision> trashOpts = opts.build();
            GameState state = buildGameState(hand, trashOpts);
            Decision decision = getValidDecision(trashOpts, state);
            if (!(decision instanceof TrashCardDecision)) {
                throw new PlayerViolationException("Refactor requires TrashCardDecision");
            }
            TrashCardDecision trash = (TrashCardDecision) decision;
            hand.remove(trash.card());
            int maxCost = trash.card().type().cost() + 2;
            ImmutableList.Builder<Decision> gainOpts = ImmutableList.builder();
            for (Card.Type t : Card.Type.values()) {
                if (t == Card.Type.BUG) continue;
                int avail = supply.getOrDefault(t, 0);
                if (avail > 0 && t.cost() <= maxCost) {
                    gainOpts.add(new GainCardDecision(t));
                }
            }
            ImmutableList<Decision> go = gainOpts.build();
            if (go.isEmpty()) return;
            GameState gainState = buildGameState(hand, go);
            Decision gainDecision = getValidDecision(go, gainState);
            if (!(gainDecision instanceof GainCardDecision)) {
                throw new PlayerViolationException("Refactor gain requires GainCardDecision");
            }
            GainCardDecision gd = (GainCardDecision) gainDecision;
            takeFromSupply(gd.cardType(), currentPlayerIndex, false);
    }

    private void runMoneyPhase() throws PlayerViolationException {
        ArrayList<Card> hand = hands.get(currentPlayerIndex);
        while (true) {
            if (hand.isEmpty()) break;
            ImmutableList.Builder<Decision> options = ImmutableList.builder();
            for (Card c : hand) {
                if (c.type().category() == Card.Type.Category.MONEY) { // only add money cards
                    options.add(new PlayCardDecision(c));
                }
            }
            options.add(new EndPhaseDecision(GameState.TurnPhase.MONEY));
            ImmutableList<Decision> opts = options.build();
            GameState state = buildGameState(hand, opts);
            Decision decision = getValidDecision(opts, state);
            if (decision instanceof EndPhaseDecision) {
                break;
            }
            if (decision instanceof PlayCardDecision) {
                PlayCardDecision play = (PlayCardDecision) decision;
                hand.remove(play.card());
                inPlay.add(play.card());
                spendableMoney += play.card().type().value();
            }
        }
    }

    private void runBuyPhase() throws PlayerViolationException {
        while (availableBuys > 0) {
            CardStacks buyable = buildBuyableCardStacks();
            ImmutableList.Builder<Decision> options = ImmutableList.builder();
            for (Card.Type t : buyable.getCardTypes()) {
                if (buyable.getNumAvailable(t) > 0 && t.cost() <= spendableMoney) {
                    options.add(new BuyDecision(t));
                }
            }
            options.add(new EndPhaseDecision(GameState.TurnPhase.BUY));
            ImmutableList<Decision> opts = options.build();
            ArrayList<Card> hand = hands.get(currentPlayerIndex);
            GameState state = buildGameState(hand, opts);
            Decision decision = getValidDecision(opts, state);
            if (decision instanceof EndPhaseDecision) {
                break;
            }
            if (decision instanceof BuyDecision) {
                BuyDecision buy = (BuyDecision) decision;
                Card.Type t = buy.cardType();
                if (supply.getOrDefault(t, 0) <= 0 || t.cost() > spendableMoney) {
                    throw new PlayerViolationException("Invalid buy");
                }
                takeFromSupply(t, currentPlayerIndex, false);
                spendableMoney -= t.cost();
                availableBuys--;
                if (isFrameworkPileEmpty()) {
                    return;
                }
            }
        }
    }

    private void runCleanup() {
        int p = currentPlayerIndex;
        ArrayList<Card> hand = hands.get(p);
        ArrayList<Card> discard = discards.get(p);
        discard.addAll(hand);
        discard.addAll(inPlay);
        hand.clear();
        inPlay.clear();
        drawCards(p, 5);
    }

    private void drawCards(int playerIndex, int count) {
        LinkedList<Card> deck = decks.get(playerIndex);
        ArrayList<Card> hand = hands.get(playerIndex);
        ArrayList<Card> discard = discards.get(playerIndex);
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

    /** Add one card of type to player's discard (or draw from supply into discard). */
    private void takeFromSupply(Card.Type type, int playerIndex, boolean forOtherPlayer) {
        int count = supply.getOrDefault(type, 0);
        if (count <= 0) return;
        supply.put(type, count - 1);
        Card card = new Card(type, nextCardId++);
        discards.get(playerIndex).add(card);
    }

    private GameState buildGameState(ArrayList<Card> currentHand, ImmutableList<Decision> options) {
        String name = players.get(currentPlayerIndex).getName();
        ImmutableList<Card> played = ImmutableList.copyOf(inPlay);
        ImmutableList<Card> unplayed = ImmutableList.copyOf(currentHand);
        Hand hand = new Hand(played, unplayed);
        CardStacks buyable = buildBuyableCardStacks();
        return new GameState(name, hand, phase, availableActions, spendableMoney, availableBuys, buyable);
    }

    private CardStacks buildBuyableCardStacks() {
        Map<Card.Type, Integer> counts = new HashMap<>();
        for (Card.Type t : Card.Type.values()) {
            int avail = supply.getOrDefault(t, 0);
            if (avail > 0 && t.cost() <= spendableMoney) {
                counts.put(t, avail);
            }
        }
        return new CardStacks(ImmutableMap.copyOf(counts));
    }

    private Decision getValidDecision(ImmutableList<Decision> options, GameState state) throws PlayerViolationException {
        Decision decision;
        try {
            decision = players.get(currentPlayerIndex).makeDecision(state, options);
        } catch (Exception e) {
            throw new PlayerViolationException("Player threw from makeDecision: forfeits game.", e);
        }
        if (decision == null) {
            throw new PlayerViolationException("Player returned null: forfeits game.");
        }
        for (Decision opt : options) {
            if (opt == decision) {
                return decision;
            }
        }
        throw new PlayerViolationException("Chosen decision not in options list");
    }

    private GameResult buildGameResult() {
        List<PlayerResult> results = new ArrayList<>();
        for (int p = 0; p < numPlayers; p++) {
            List<Card> allCards = getAllCards(p);
            int score = getScore(p);
            results.add(new PlayerResult(
                players.get(p).getName(),
                score,
                ImmutableList.copyOf(allCards)
            ));
        }
        results.sort((a, b) -> Integer.compare(b.score(), a.score()));
        return new GameResult(ImmutableList.copyOf(results));
    }

    private int getScore(int playerIndex) {
        List<Card> allCards = getAllCards(playerIndex);
        int score = 0;
        for (Card c : allCards) {
            if (c.type().category() == Card.Type.Category.VICTORY) { // making sure to only count victory cards
                score += c.type().value();
            }
        }
        return score;
    }

    private List<Card> getAllCards(int playerIndex) {
        List<Card> allCards = new ArrayList<>();
        allCards.addAll(decks.get(playerIndex));
        allCards.addAll(hands.get(playerIndex));
        allCards.addAll(discards.get(playerIndex));
        return allCards;
    }


}