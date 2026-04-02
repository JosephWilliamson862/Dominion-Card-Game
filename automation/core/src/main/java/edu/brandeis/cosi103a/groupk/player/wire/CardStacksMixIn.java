/**
 * Jackson mix-in for CardStacks. A mix-in lets us attach Jackson annotations to an ATG API class
 * we can't modify. CardStacks is a record with component (cardCounts) but also exposes getCardTypes()
 * as an accessor; Jackson serializes it as "cardTypes", which is not a constructor parameter,
 * causing deserialization to fail without @JsonIgnoreProperties(ignoreUnknown=true).
 */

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
