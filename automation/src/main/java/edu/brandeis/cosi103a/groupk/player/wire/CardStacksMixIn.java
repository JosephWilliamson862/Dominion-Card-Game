package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Jackson mix-in for {@link edu.brandeis.cosi.atg.state.CardStacks}. CardStacks is a record
 * (cardCounts) but has getCardTypes() which Jackson may serialize as "cardTypes". Deserialization
 * only has the component, so we ignore unknown properties.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
interface CardStacksMixIn {
}
