package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.Decision;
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
        Card deckCard = supply.take(Card.Type.BITCOIN);
        ps.addToDiscard(deckCard);
        // hand is empty, 1 card in discard

        List<PlayerState> states = new ArrayList<>();
        states.add(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        int actionsBefore = turnState.getAvailableActions(); // 1

        Card codeReview = new Card(Card.Type.CODE_REVIEW, 9999);
        handler.applyEffect(codeReview, players, turnState, states, 0);

        assertEquals(actionsBefore + 2, turnState.getAvailableActions());
        // The card from discard should have been drawn to hand
        assertEquals(1, ps.getHand().size());
    }

    // --- EVERGREEN_TEST ---

    @Test
    public void evergreenTestDrawsTwoAndGivesBugs() throws PlayerViolationException {
        // Set up 2 players. Current player has 2 cards to draw.
        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN));
        current.addToDiscard(supply.take(Card.Type.BITCOIN));

        PlayerState opponent = new PlayerState(new Random(43));

        List<PlayerState> states = new ArrayList<>();
        states.add(current);
        states.add(opponent);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        int opponentCardsBefore = opponent.getAllCards().size(); // 0
        int bugsBefore = supply.getCount(Card.Type.BUG);

        Card evergreenTest = new Card(Card.Type.EVERGREEN_TEST, 9998);
        handler.applyEffect(evergreenTest, players, turnState, states, 0);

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
            supply.take(Card.Type.BUG);
        }

        PlayerState current = new PlayerState(new Random(42));
        current.addToDiscard(supply.take(Card.Type.BITCOIN));
        current.addToDiscard(supply.take(Card.Type.BITCOIN));

        PlayerState opponent = new PlayerState(new Random(43));

        List<PlayerState> states = new ArrayList<>();
        states.add(current);
        states.add(opponent);
        List<Player> players = List.of(FIRST_OPTION_PLAYER, FIRST_OPTION_PLAYER);

        Card evergreenTest = new Card(Card.Type.EVERGREEN_TEST, 9997);
        handler.applyEffect(evergreenTest, players, turnState, states, 0);

        // Current player still drew 2
        assertEquals(2, current.getHand().size());
        // Opponent gained nothing
        assertEquals(0, opponent.getAllCards().size());
    }

    // --- REFACTOR ---

    @Test
    public void refactorTrashesAndGains() throws PlayerViolationException {
        // Give current player a BITCOIN (cost 0) in hand. Refactor lets gain up to cost+2=2.
        Card bitcoin = supply.take(Card.Type.BITCOIN);
        PlayerState ps = playerWithHand(bitcoin);

        List<PlayerState> states = new ArrayList<>();
        states.add(ps);
        List<Player> players = List.of(FIRST_OPTION_PLAYER);

        int handBefore = ps.getHand().size(); // 1

        Card refactor = new Card(Card.Type.REFACTOR, 9996);
        handler.applyEffect(refactor, players, turnState, states, 0);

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
        handler.applyEffect(refactor, players, turnState, states, 0);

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
                    supply.take(type);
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
        handler.applyEffect(refactor, players, turnState, states, 0);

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
        handler.applyEffect(bitcoin, players, turnState, states, 0);

        // No crash, no state change
        assertEquals(0, ps.getHand().size());
        assertEquals(1, turnState.getAvailableActions());
    }
}
