package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Jackson mix-in for concrete {@link edu.brandeis.cosi.atg.decisions.Decision} types (EndPhaseDecision,
 * BuyDecision, etc.). The Decision interface has getDescription() which Jackson serializes as
 * "description"; records only have their components for deserialization, so we ignore unknown
 * properties to avoid "Unrecognized field 'description'".
 */
@JsonIgnoreProperties(ignoreUnknown = true)
interface DecisionConcreteMixIn {
}
