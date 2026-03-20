/**
 * Jackson mix-in for the abstract Decision interface. A mix-in lets us attach Jackson annotations
 * to an ATG API class we don't own (can't modify), by declaring those annotations on this separate
 * interface and registering it via ObjectMapper.addMixIn. Here it adds @JsonTypeInfo/@JsonSubTypes
 * so Jackson knows which concrete Decision subclass to instantiate when deserializing the "decision"
 * field in a DecisionResponse.
 */

package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.ChooseEffectDecision;
import edu.brandeis.cosi.atg.decisions.DiscardCardDecision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.decisions.GainCardDecision;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;
import edu.brandeis.cosi.atg.decisions.TrashCardDecision;

/**
 * Jackson mix-in so the abstract {@link edu.brandeis.cosi.atg.decisions.Decision} interface
 * can be deserialized into the correct concrete type. Applied via ObjectMapper.addMixIn.
 * Includes decision types used by atg-api 2.x.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@type", visible = false)
@JsonSubTypes({
    @JsonSubTypes.Type(value = BuyDecision.class, name = "BuyDecision"),
     @JsonSubTypes.Type(value = ChooseEffectDecision.class, name = "ChooseEffectDecision"),
     @JsonSubTypes.Type(value = DiscardCardDecision.class, name = "DiscardCardDecision"),
    @JsonSubTypes.Type(value = EndPhaseDecision.class, name = "EndPhaseDecision"),
    @JsonSubTypes.Type(value = GainCardDecision.class, name = "GainCardDecision"),
    @JsonSubTypes.Type(value = PlayCardDecision.class, name = "PlayCardDecision"),
    @JsonSubTypes.Type(value = TrashCardDecision.class, name = "TrashCardDecision"),
})
interface DecisionMixIn {
}
