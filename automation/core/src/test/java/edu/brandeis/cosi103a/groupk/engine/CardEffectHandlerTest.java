package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.ChooseEffectDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.decisions.GainCardDecision;
import edu.brandeis.cosi.atg.engine.PlayerViolationException;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi103a.groupk.engine.effects.CardEffectHandler;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CardEffectHandler} and individual action card effects.
 */
public class CardEffectHandlerTest {

    /** A player that always picks the first option (by ==). */
    private static final Player FIRST_OPTION_PLAYER = new Player() {
        @Override
        public String getName() {
            return "FirstPicker";
        }

        @Override
        public Decision makeDecision(GameState state,
                                     ImmutableList<Decision> options,
                                     Optional<Event> reason) {
            return options.get(0);
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    };

    /** Picks {@link EndPhaseDecision} when offered (same instance as in options). */
    private static final Player END_PHASE_PLAYER = new Player() {
        @Override
        public String getName() {
            return "EndPhasePicker";
        }

        @Override
        public Decision makeDecision(GameState state,
                                     ImmutableList<Decision> options,
                                     Optional<Event> reason) {
            for (Decision d : options) {
                if (d instanceof EndPhaseDecision) {
                    return d;
                }
            }
            return options.get(0);
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    };

    /**
     * Ransomware victim: choose gain Bug, then accept the {@link GainCardDecision} for BUG.
     */
    private static final Player RANSOMWARE_GAIN_BUG_VICTIM = new Player() {
        @Override
        public String getName() {
            return "RansomwareGainBugVictim";
        }

        @Override
        public Decision makeDecision(GameState state,
                                     ImmutableList<Decision> options,
                                     Optional<Event> reason) {
            for (Decision d : options) {
                if (d instanceof ChooseEffectDecision c
                        && c.effect() == ChooseEffectDecision.Effect.RANSOMWARE_GAIN_BUG) {
                    return d;
                }
            }
            for (Decision d : options) {
                if (d instanceof GainCardDecision) {
                    return d;
                }
            }
            return options.get(0);
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    };

    private Supply supply;
    private DecisionHandler decisionHandler;
    private GameStateBuilder stateBuilder;
    private CardEffectHandler handler;
    private TurnState turnState;

    @Before
    public void setUp() {
        supply = new Supply();
        supply.init(2);
        decisionHandler = new DecisionHandler();
        stateBuilder = new GameStateBuilder();
        handler = new CardEffectHandler(supply, decisionHandler, stateBuilder);
        turnState = new TurnState();
        turnState.reset();
    }

    /**
     * Helper: create a PlayerState with the given cards in hand.
     */
    private PlayerState playerWithHand(Card... cards) {
        PlayerState ps = new PlayerState(new Random(42));
        for (Card c : cards) {
            ps.addToDiscard(c);
        }
        ps.drawCards(cards.length);
        return ps;
    }

    // --- CODE_REVIEW ---

    @Test
    public void codeReviewAddsActionsAndDrawsCard() throws PlayerViolationException {
        // Give current player 1 card in deck (via discard->reshuffle) so draw works
        PlayerState ps = new PlayerState(new Random(42));
        Card deckCard = supply.take(Card.Type.BITCOIN, null, null, "");
        ps.addToDiscard(deckCard);
        // hand is empty, 1 card in discard

        List<PlayerState> states = new ArrayList<>();
        states.add(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        int actionsBefore = turnState.getAvailableActions(); // 1

        Card codeReview = new Card(Card.Type.CODE_REVIEW, 9999);
        handler.applyEffect(codeReview, players, turnState, states, 0, supply);

        assertEquals(actionsBefore + 2, turnState.getAvailableActions());
        // The card from discard should have been drawn to hand
        assertEquals(1, ps.getHand().size());
    }

    // --- EVERGREEN_TEST ---

    @Test
    public void evergreenTestDrawsTwoAndGivesBugs() throws PlayerViolationException {
        // Set up 2 players. Current player has 2 cards to draw.
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));

        PlayerState opponent = new PlayerState(new Random(43));

        List<PlayerState> states = new ArrayList<>();
        states.add(current);
        states.add(opponent);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        int opponentCardsBefore = opponent.getAllCards().size(); // 0
        int bugsBefore = supply.getCount(Card.Type.BUG);

        Card evergreenTest = new Card(Card.Type.EVERGREEN_TEST, 9998);
        handler.applyEffect(evergreenTest, players, turnState, states, 0, supply);

        // Current player drew 2 cards
        assertEquals(2, current.getHand().size());
        // Opponent gained a Bug
        assertEquals(opponentCardsBefore + 1, opponent.getAllCards().size());
        assertEquals(bugsBefore - 1, supply.getCount(Card.Type.BUG));
    }

    @Test
    public void evergreenTestNoBugsLeftSkipsOpponents() throws PlayerViolationException {
        // Exhaust all Bug cards
        while (supply.isAvailable(Card.Type.BUG)) {
            supply.take(Card.Type.BUG, null, null, "");
        }

        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));

        PlayerState opponent = new PlayerState(new Random(43));

        List<PlayerState> states = new ArrayList<>();
        states.add(current);
        states.add(opponent);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        Card evergreenTest = new Card(Card.Type.EVERGREEN_TEST, 9997);
        handler.applyEffect(evergreenTest, players, turnState, states, 0, supply);

        // Current player still drew 2
        assertEquals(2, current.getHand().size());
        // Opponent gained nothing
        assertEquals(0, opponent.getAllCards().size());
    }

    // --- REFACTOR ---

    @Test
    public void refactorTrashesAndGains() throws PlayerViolationException {
        // Give current player a BITCOIN (cost 0) in hand. Refactor lets gain up to cost+2=2.
        Card bitcoin = supply.take(Card.Type.BITCOIN, null, null, "");
        PlayerState ps = playerWithHand(bitcoin);

        List<PlayerState> states = new ArrayList<>();
        states.add(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        int handBefore = ps.getHand().size(); // 1

        Card refactor = new Card(Card.Type.REFACTOR, 9996);
        handler.applyEffect(refactor, players, turnState, states, 0, supply);

        // Hand shrinks by 1 (trashed the Bitcoin)
        assertEquals(handBefore - 1, ps.getHand().size());
        // Discard grows by 1 (gained card)
        // getAllCards includes deck + hand + discard
        // After: hand=0, discard=1 (gained), deck=0 => total=1
        assertEquals(1, ps.getAllCards().size());
    }

    @Test
    public void refactorWithEmptyHandDoesNothing() throws PlayerViolationException {
        PlayerState ps = new PlayerState(new Random(42));
        // Empty hand

        List<PlayerState> states = new ArrayList<>();
        states.add(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        Card refactor = new Card(Card.Type.REFACTOR, 9995);
        handler.applyEffect(refactor, players, turnState, states, 0, supply);

        assertEquals(0, ps.getHand().size());
        assertEquals(0, ps.getAllCards().size());
    }

    @Test
    public void refactorWithNoGainableCardsSkipsGain() throws PlayerViolationException {
        // Exhaust all gainable cards at cost <= 2.
        // Refactor excludes BUG explicitly, so deplete every other eligible type.
        for (Card.Type type : Card.Type.values()) {
            if (type == Card.Type.BUG) {
                continue;
            }
            if (type.cost() <= 2) {
                while (supply.isAvailable(type)) {
                    supply.take(type, null, null, "");
                }
            }
        }

        // Give player a Bitcoin (cost 0) to trash. maxCost = 0 + 2 = 2.
        // All non-BUG cards at cost <= 2 are exhausted, so no gainable cards remain.
        Card bitcoin = supply.createStartingCards(Card.Type.BITCOIN, 1).get(0);
        PlayerState ps = playerWithHand(bitcoin);

        List<PlayerState> states = new ArrayList<>();
        states.add(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        Card refactor = new Card(Card.Type.REFACTOR, 9994);
        handler.applyEffect(refactor, players, turnState, states, 0, supply);

        // Hand shrinks by 1 (trashed)
        assertEquals(0, ps.getHand().size());
        // No gain, so total cards = 0
        assertEquals(0, ps.getAllCards().size());
    }

    // --- Unknown card type ---

    @Test
    public void unknownCardTypeDoesNothing() throws PlayerViolationException {
        PlayerState ps = new PlayerState(new Random(42));
        List<PlayerState> states = new ArrayList<>();
        states.add(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        // BITCOIN is a money card, not registered in the effect map
        Card bitcoin = new Card(Card.Type.BITCOIN, 9993);
        handler.applyEffect(bitcoin, players, turnState, states, 0, supply);

        // No crash, no state change
        assertEquals(0, ps.getHand().size());
        assertEquals(1, turnState.getAvailableActions());
    }

    @Test
    public void codeReviewWithEmptyDeckDrawsNothing() throws PlayerViolationException {
        PlayerState ps = new PlayerState(new Random(42));
        // No cards anywhere: empty deck + discard

        List<PlayerState> states = new ArrayList<>();
        states.add(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        int actionsBefore = turnState.getAvailableActions();

        Card codeReview = new Card(Card.Type.CODE_REVIEW, 9001);
        handler.applyEffect(codeReview, players, turnState, states, 0, supply);

        // Actions still increase
        assertEquals(actionsBefore + 2, turnState.getAvailableActions());

        // No cards drawn
        assertEquals(0, ps.getHand().size());
    }

    @Test
    public void evergreenTestOpponentWithMonitoringAvoidsBug() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));

        PlayerState opponent = new PlayerState(new Random(43));
        // Give opponent MONITORING in hand
        opponent.addToDiscard(supply.take(Card.Type.MONITORING, null, null, ""));
        opponent.drawCards(1);

        List<PlayerState> states = List.of(current, opponent);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        int bugsBefore = supply.getCount(Card.Type.BUG);

        Card evergreenTest = new Card(Card.Type.EVERGREEN_TEST, 9100);
        handler.applyEffect(evergreenTest, players, turnState, states, 0, supply);

        // Current player drew 2
        assertEquals(2, current.getHand().size());

        // Opponent did NOT get a Bug
        assertEquals(1, opponent.getHand().size()); // still only MONITORING
        assertEquals(bugsBefore, supply.getCount(Card.Type.BUG));
    }

    @Test
    public void evergreenTestMultipleOpponentsAllGetBugs() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));

        PlayerState opp1 = new PlayerState(new Random(43));
        PlayerState opp2 = new PlayerState(new Random(44));

        List<PlayerState> states = List.of(current, opp1, opp2);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        int bugsBefore = supply.getCount(Card.Type.BUG);

        Card evergreenTest = new Card(Card.Type.EVERGREEN_TEST, 9101);
        handler.applyEffect(evergreenTest, players, turnState, states, 0, supply);

        // Current player drew 2
        assertEquals(2, current.getHand().size());

        // Both opponents got a Bug
        assertEquals(1, opp1.getAllCards().size());
        assertEquals(1, opp2.getAllCards().size());

        // Supply decreased by 2
        assertEquals(bugsBefore - 2, supply.getCount(Card.Type.BUG));
    }

    @Test
    public void evergreenTestSupplyEmptyWithProtectedOpponents() throws PlayerViolationException {
        // Exhaust all Bugs
        while (supply.isAvailable(Card.Type.BUG)) supply.take(Card.Type.BUG, null, null, "");
    
        // Current player setup: add 2 cards to discard so they can draw
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
    
        // Protected opponent setup: has Monitoring in hand
        PlayerState protectedOpp = new PlayerState(new Random(43));
        protectedOpp.addToDiscard(supply.take(Card.Type.MONITORING, null, null, ""));
        protectedOpp.drawCards(1);
    
        List<PlayerState> states = List.of(current, protectedOpp);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);
    
        // Apply Evergreen Test effect
        Card evergreenTest = new Card(Card.Type.EVERGREEN_TEST, 9102);
        handler.applyEffect(evergreenTest, players, turnState, states, 0, supply);
    
        // Current player should have drawn 2 cards
        assertEquals(2, current.getHand().size());
    
        // Protected opponent hand should be unchanged (still only Monitoring)
        assertEquals(1, protectedOpp.getHand().size());
    }

    @Test
    public void hackEffectOpponentWithMonitoringAvoidsDiscard() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        List<PlayerState> states = new ArrayList<>();
        states.add(current);

        PlayerState protectedOpp = new PlayerState(new Random(43));
        protectedOpp.addToDiscard(supply.take(Card.Type.MONITORING, null, null, ""));
        protectedOpp.drawCards(1);

        states.add(protectedOpp);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        Card hack = new Card(Card.Type.HACK, 9200);
        handler.applyEffect(hack, players, turnState, states, 0, supply);

        // Current player gains 2 money
        assertEquals(2, turnState.getSpendableMoney());

        // Protected opponent's hand unchanged
        assertEquals(1, protectedOpp.getHand().size());
    }
    @Test
    public void hackEffectMultipleUnprotectedOpponentsDiscard() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        PlayerState opp1 = new PlayerState(new Random(43));
        PlayerState opp2 = new PlayerState(new Random(44));
    
        // Add cards to opponents' discard piles
        for (int i = 0; i < 4; i++) {
            opp1.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
            opp2.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        }
    
        // Draw the cards so they are in hand
        opp1.drawCards(4);
        opp2.drawCards(4);
    
        List<PlayerState> states = List.of(current, opp1, opp2);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);
    
        Card hack = new Card(Card.Type.HACK, 9201);
        handler.applyEffect(hack, players, turnState, states, 0, supply);
    
        // Both opponents discard down to 3 cards in hand
        assertEquals(3, opp1.getHand().size());
        assertEquals(3, opp2.getHand().size());
    }

    @Test
    public void hackEffectOpponentWithThreeCardsDoesNotDiscard() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        PlayerState opp = new PlayerState(new Random(43));
        opp.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        opp.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        opp.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        opp.drawCards(3);

        List<PlayerState> states = List.of(current, opp);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        Card hack = new Card(Card.Type.HACK, 9202);
        handler.applyEffect(hack, players, turnState, states, 0, supply);

        // Hand stays at 3
        assertEquals(3, opp.getHand().size());
    }
    @Test
    public void refactorEffectNoCardsInHandDoesNothing() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        Card refactor = new Card(Card.Type.REFACTOR, 9300);
        handler.applyEffect(refactor, players, turnState, states, 0, supply);

        // Hand still empty
        assertEquals(0, current.getHand().size());
        assertEquals(0, current.getAllCards().size());
    }
    
    @Test
    public void refactorEffectNoAvailableGainCards() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        // Empty all supply cards > 0 cost
        for (Card.Type t : Card.Type.values()) {
            while (supply.isAvailable(t)) supply.take(t, null, null, "");
        }

        Card refactor = new Card(Card.Type.REFACTOR, 9301);
        handler.applyEffect(refactor, players, turnState, states, 0, supply);

        // Card was trashed
        assertEquals(0, current.getHand().size());
        // Nothing gained
        assertEquals(1, current.getAllCards().size()); // only the trashed card is gone
    }

    @Test
    public void ransomwareEffectOpponentWithMonitoringAvoids() throws PlayerViolationException {
        // Current player needs 3 cards to draw
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
    
        // Draw them so they are in deck/hand ready for drawing effect
        current.drawCards(0); // no need to draw yet; effect draws from discard/deck automatically
    
        // Protected opponent with MONITORING
        PlayerState protectedOpp = new PlayerState(new Random(43));
        protectedOpp.addToDiscard(supply.take(Card.Type.MONITORING, null, null, ""));
        protectedOpp.drawCards(1);
    
        List<PlayerState> states = List.of(current, protectedOpp);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);
    
        Card ransomware = new Card(Card.Type.RANSOMWARE, 9400);
        handler.applyEffect(ransomware, players, turnState, states, 0, supply);
    
        // Current player drew 3 cards
        assertEquals(3, current.getHand().size());
    
        // Protected opponent hand unchanged
        assertEquals(1, protectedOpp.getHand().size());
    }

    @Test
    public void unitTestEffectAddsTwoActions() throws PlayerViolationException {    
        PlayerState current = new PlayerState(new Random(42));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        Card unitTest = new Card(Card.Type.UNIT_TEST, 9500);
        handler.applyEffect(unitTest, players, turnState, states, 0, supply);

        // FIRST_OPTION_PLAYER always chooses the first option: +2 actions
        assertEquals(3, turnState.getAvailableActions()); // starts at 1
    }
    @Test
    public void unitTestEffectAddsTwoMoney() throws PlayerViolationException {
        // Force the decision handler to choose the "add money" effect by using a custom player
        Player moneyPlayer = new Player() {
            @Override
            public String getName() { return "MoneyPicker"; }

            @Override
            public Decision makeDecision(GameState state, ImmutableList<Decision> options, Optional<Event> reason) {
                // options[1] corresponds to +2 money
                return options.get(1);
            }

            @Override
            public Optional<GameObserver> getObserver() { return Optional.empty(); }
        };

        PlayerState current = new PlayerState(new Random(42));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(moneyPlayer);

        Card unitTest = new Card(Card.Type.UNIT_TEST, 9501);
        handler.applyEffect(unitTest, players, turnState, states, 0, supply);

        assertEquals(2, turnState.getSpendableMoney());
    }

    @Test
    public void unitTestEffectDrawsTwoCards() throws PlayerViolationException {
        // Force the decision handler to choose the "draw cards" effect by using a custom player
        Player drawPlayer = new Player() {
            @Override
            public String getName() { return "DrawPicker"; }

            @Override
            public Decision makeDecision(GameState state, ImmutableList<Decision> options, Optional<Event> reason) {
                // options[2] corresponds to +2 cards
                return options.get(2);
            }

            @Override
            public Optional<GameObserver> getObserver() { return Optional.empty(); }
        };

        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));

        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(drawPlayer);

        Card unitTest = new Card(Card.Type.UNIT_TEST, 9502);
        handler.applyEffect(unitTest, players, turnState, states, 0, supply);

        // Hand increases by 2 cards
        assertEquals(2, current.getHand().size());
    }

    @Test
    public void parallelizationEffectPlaysActionTwice() throws PlayerViolationException {   
        // Give the player a CODE_REVIEW in hand
        Card codeReview = supply.take(Card.Type.CODE_REVIEW, null, null, "");
        PlayerState current = playerWithHand(codeReview);

        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        Card parallel = new Card(Card.Type.PARALLELIZATION, 9600);
        handler.applyEffect(parallel, players, turnState, states, 0, supply);

        // The CODE_REVIEW effect is applied twice: +2 actions each => +4 total actions
        assertEquals(5, turnState.getAvailableActions()); // starts at 1, +4
    }

    // --- EVERGREEN TEST: mixed protection with 1 Bug left ---
    @Test
    public void evergreenTestMixedProtectionOneBugLeft() throws PlayerViolationException {
        // Exhaust all Bugs except 1
        while (supply.getCount(Card.Type.BUG) > 1) supply.take(Card.Type.BUG, null, null, "");

        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));

        PlayerState opp1 = new PlayerState(new Random(43)); // protected
        opp1.addToDiscard(supply.take(Card.Type.MONITORING, null, null, ""));
        opp1.drawCards(1);

        PlayerState opp2 = new PlayerState(new Random(44)); // unprotected

        List<PlayerState> states = List.of(current, opp1, opp2);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        Card evergreen = new Card(Card.Type.EVERGREEN_TEST, 9700);
        handler.applyEffect(evergreen, players, turnState, states, 0, supply);

        // Current player drew 2
        assertEquals(2, current.getHand().size());

        // Protected opponent did NOT get Bug
        assertEquals(1, opp1.getHand().size());
        // Unprotected opponent got the only Bug
        assertEquals(1, opp2.getAllCards().size());

        // Supply is empty now
        assertEquals(0, supply.getCount(Card.Type.BUG));
    }

    @Test
    public void refactorGainCardAtMaxCost() throws PlayerViolationException {
        // Set up player with a card to trash (BITCOIN, cost 0)
        PlayerState ps = new PlayerState(new Random(42));
        Card trashCard = supply.take(Card.Type.BITCOIN, null, null, "");
        ps.addToDiscard(trashCard);
        ps.drawCards(1); // hand now has 1 card
    
        // Find a card type costing exactly 2 in the supply
        final Card.Type gainType = 
            java.util.Arrays.stream(Card.Type.values())
                .filter(t -> t.cost() == 2 && supply.isAvailable(t))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No card with cost 2 available in supply"));
    
        // Prepare game state
        List<PlayerState> states = List.of(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);
    
        Card refactor = new Card(Card.Type.REFACTOR, 9701);
        handler.applyEffect(refactor, players, turnState, states, 0, supply);
    
        // Hand should shrink by 1 (trashed)
        assertEquals(0, ps.getHand().size());
    
        // Gained card should be in all cards (check type only)
        boolean gainedCardFound = ps.getAllCards().stream()
                .anyMatch(c -> c.type() == gainType);
    
        assertTrue("Gained card of correct type not found in player's cards", gainedCardFound);
    }

    // --- HACK: multiple opponents with mixed hand sizes ---
    @Test
    public void hackEffectMixedHandSizes() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        PlayerState opp1 = new PlayerState(new Random(43));
        PlayerState opp2 = new PlayerState(new Random(44));
        PlayerState opp3 = new PlayerState(new Random(45));

        // Add cards to opponent hands
        for (int i = 0; i < 4; i++) opp1.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        opp1.drawCards(4);

        for (int i = 0; i < 2; i++) opp2.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        opp2.drawCards(2);

        for (int i = 0; i < 3; i++) opp3.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        opp3.drawCards(3);

        List<PlayerState> states = List.of(current, opp1, opp2, opp3);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        Card hack = new Card(Card.Type.HACK, 9702);
        handler.applyEffect(hack, players, turnState, states, 0, supply);

        // Opp1: 4 -> discard down to 3
        assertEquals(3, opp1.getHand().size());
        // Opp2: 2 -> stays at 2
        assertEquals(2, opp2.getHand().size());
        // Opp3: 3 -> stays at 3
        assertEquals(3, opp3.getHand().size());
    }   

    @Test
    public void parallelizationMultiEffectDoublesEffects() throws PlayerViolationException {   
        // Use CODE_REVIEW: +2 actions, +1 draw
        Card codeReview = supply.take(Card.Type.CODE_REVIEW, null, null, "");
    
        // Player has CODE_REVIEW in hand, plus 2 BITCOINs in discard to draw
        PlayerState current = playerWithHand(codeReview);
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
    
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);
    
        Card parallel = new Card(Card.Type.PARALLELIZATION, 9704);
        handler.applyEffect(parallel, players, turnState, states, 0, supply);
    
        // CODE_REVIEW effect applied twice: +2 actions each => +4 total
        assertEquals(5, turnState.getAvailableActions()); // starts at 1
    
        // Draw effect applied twice: should have drawn 2 cards from discard
        assertEquals(2, current.getHand().size());
    }

    // --- IPO ---

    @Test
    public void ipoEffectDrawsTwoAddsActionAndMoney() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.IPO, 9800), players, turnState, states, 0, supply);

        assertEquals(2, current.getHand().size());
        assertEquals(2, turnState.getAvailableActions());
        assertEquals(2, turnState.getSpendableMoney());
    }

    // --- MONITORING ---

    @Test
    public void monitoringEffectDrawsTwoCards() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.MONITORING, 9801), players, turnState, states, 0, supply);

        assertEquals(2, current.getHand().size());
    }

    // --- SPRINT_PLANNING ---

    @Test
    public void sprintPlanningEffectDrawsOneAddsActionAndBuy() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.SPRINT_PLANNING, 9802), players, turnState, states, 0, supply);

        assertEquals(1, current.getHand().size());
        assertEquals(2, turnState.getAvailableActions());
        assertEquals(2, turnState.getAvailableBuys());
    }

    // --- DEPLOYMENT_PIPELINE ---

    @Test
    public void deploymentPipelineEffectAddsBuyMoneyAndCostReduction() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.DEPLOYMENT_PIPELINE, 9803), players, turnState, states, 0, supply);

        assertEquals(2, turnState.getAvailableBuys());
        assertEquals(1, turnState.getSpendableMoney());
        assertEquals(1, turnState.getCardCostReduction());
    }

    // --- DAILY_SCRUM ---

    @Test
    public void dailyScrumEffectDrawsFourBuysOneAndOpponentsDrawOne() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        for (int i = 0; i < 4; i++) {
            current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        }
        PlayerState opp = new PlayerState(new Random(43));
        opp.addToDiscard(supply.take(Card.Type.ETHEREUM, null, null, ""));
        List<PlayerState> states = List.of(current, opp);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.DAILY_SCRUM, 9804), players, turnState, states, 0, supply);

        assertEquals(4, current.getHand().size());
        assertEquals(2, turnState.getAvailableBuys());
        assertEquals(1, opp.getHand().size());
    }

    // --- BACKLOG ---

    @Test
    public void backlogEffectAddsOneActionWithEmptyHand() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.BACKLOG, 9810), players, turnState, states, 0, supply);

        assertEquals(2, turnState.getAvailableActions());
        assertEquals(0, current.getHand().size());
    }

    @Test
    public void backlogEffectSkipsDiscardWhenEndPhaseChosen() throws PlayerViolationException {
        PlayerState current = playerWithHand(supply.take(Card.Type.BITCOIN, null, null, ""));
        int handBefore = current.getHand().size();
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(END_PHASE_PLAYER);

        handler.applyEffect(new Card(Card.Type.BACKLOG, 9811), players, turnState, states, 0, supply);

        assertEquals(2, turnState.getAvailableActions());
        assertEquals(handBefore, current.getHand().size());
    }

    @Test
    public void backlogEffectDiscardsAllThenRedrawsSameCount() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.drawCards(2);
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.BACKLOG, 9812), players, turnState, states, 0, supply);

        assertEquals(2, turnState.getAvailableActions());
        assertEquals(2, current.getHand().size());
    }

    // --- TECH_DEBT ---

    @Test
    public void techDebtEffectWithNoEmptyPilesDrawsAddsActionAndMoney() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.TECH_DEBT, 9820), players, turnState, states, 0, supply);

        assertEquals(1, current.getHand().size());
        assertEquals(2, turnState.getAvailableActions());
        assertEquals(1, turnState.getSpendableMoney());
    }

    @Test
    public void techDebtEffectForcesDiscardWhenPileEmpty() throws PlayerViolationException {
        while (supply.isAvailable(Card.Type.REFACTOR)) {
            supply.take(Card.Type.REFACTOR, null, null, "");
        }
        PlayerState current = new PlayerState(new Random(42));
        for (int i = 0; i < 3; i++) {
            current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        }
        current.drawCards(2);
        // One card remains in deck so TECH_DEBT's draw 1 succeeds before forced discard
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.TECH_DEBT, 9821), players, turnState, states, 0, supply);

        assertEquals(2, current.getHand().size());
        assertEquals(2, turnState.getAvailableActions());
        assertEquals(1, turnState.getSpendableMoney());
    }

    // --- MERGE_CONFLICT ---

    @Test
    public void mergeConflictEffectDoesNothingWithEmptyHand() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.MERGE_CONFLICT, 9830), players, turnState, states, 0, supply);

        assertEquals(0, current.getHand().size());
    }

    @Test
    public void mergeConflictEffectTrashesCostZeroAndDrawsNone() throws PlayerViolationException {
        Card bitcoin = supply.take(Card.Type.BITCOIN, null, null, "");
        PlayerState current = playerWithHand(bitcoin);
        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.MERGE_CONFLICT, 9831), players, turnState, states, 0, supply);

        assertEquals(0, current.getHand().size());
        assertEquals(0, current.getAllCards().size());
    }

    @Test
    public void mergeConflictEffectTrashesCostTwoAndDrawsTwo() throws PlayerViolationException {
        final Card.Type cost2 = java.util.Arrays.stream(Card.Type.values())
                .filter(t -> t.cost() == 2 && supply.isAvailable(t))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No cost-2 card in supply"));
        Card toTrash = supply.take(cost2, null, null, "");
        PlayerState current = playerWithHand(toTrash);
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));

        List<PlayerState> states = List.of(current);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.MERGE_CONFLICT, 9832), players, turnState, states, 0, supply);

        assertEquals(2, current.getHand().size());
        assertTrue(current.getHand().stream().allMatch(c -> c.type() == Card.Type.BITCOIN));
    }

    // --- RANSOMWARE (unprotected opponent) ---

    @Test
    public void ransomwareEffectUnprotectedOpponentDiscardsTwo() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        for (int i = 0; i < 3; i++) {
            current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        }
        current.drawCards(3);
        PlayerState opp = new PlayerState(new Random(43));
        for (int i = 0; i < 4; i++) {
            opp.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        }
        opp.drawCards(4);
        List<PlayerState> states = List.of(current, opp);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        handler.applyEffect(new Card(Card.Type.RANSOMWARE, 9840), players, turnState, states, 0, supply);

        assertEquals(3, current.getHand().size());
        assertEquals(2, opp.getHand().size());
    }

    @Test
    public void ransomwareEffectUnprotectedOpponentGainsBug() throws PlayerViolationException {
        PlayerState current = new PlayerState(new Random(42));
        for (int i = 0; i < 3; i++) {
            current.addToDiscard(supply.take(Card.Type.BITCOIN, null, null, ""));
        }
        current.drawCards(3);
        PlayerState opp = new PlayerState(new Random(43));
        int bugsBefore = supply.getCount(Card.Type.BUG);
        List<PlayerState> states = List.of(current, opp);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, RANSOMWARE_GAIN_BUG_VICTIM);

        handler.applyEffect(new Card(Card.Type.RANSOMWARE, 9841), players, turnState, states, 0, supply);

        assertEquals(3, current.getHand().size());
        assertTrue(opp.getAllCards().stream().anyMatch(c -> c.type() == Card.Type.BUG));
        assertEquals(bugsBefore - 1, supply.getCount(Card.Type.BUG));
    }
}
