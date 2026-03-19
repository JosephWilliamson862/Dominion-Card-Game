/** Shared Jackson ObjectMapper factory for the player RPC wire format; registers all mix-ins and the Guava module in one place. */

package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.guava.GuavaModule;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.ChooseEffectDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.DiscardCardDecision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.decisions.GainCardDecision;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.decisions.TrashCardDecision;
import edu.brandeis.cosi.atg.state.CardStacks;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;

/**
 * Shared Jackson configuration for player RPC wire format (DecisionRequest, DecisionResponse,
 * LogEventRequest). Registers Guava module, Decision polymorphic handling, and ignore-unknown
 * mix-ins for ATG types that have derived/accessor-only fields (Card, Hand, GameState, CardStacks)
 * and for concrete Decision types (so "description" from getDescription() is ignored on deserialize).
 */
public final class WireJson {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new GuavaModule())
            .addMixIn(Decision.class, DecisionMixIn.class)
            .addMixIn(EndPhaseDecision.class, DecisionConcreteMixIn.class)
            .addMixIn(BuyDecision.class, DecisionConcreteMixIn.class)
            .addMixIn(ChooseEffectDecision.class, DecisionConcreteMixIn.class)
            .addMixIn(DiscardCardDecision.class, DecisionConcreteMixIn.class)
            .addMixIn(GainCardDecision.class, DecisionConcreteMixIn.class)
            .addMixIn(PlayCardDecision.class, DecisionConcreteMixIn.class)
            .addMixIn(TrashCardDecision.class, DecisionConcreteMixIn.class)
            .addMixIn(Card.class, CardMixIn.class)
            .addMixIn(Hand.class, HandMixIn.class)
            .addMixIn(GameState.class, GameStateMixIn.class)
            .addMixIn(CardStacks.class, CardStacksMixIn.class);

    /** Returns a shared ObjectMapper configured for wire types (Guava + ATG types). */
    public static ObjectMapper objectMapper() {
        return OBJECT_MAPPER;
    }

    private WireJson() {}
}
