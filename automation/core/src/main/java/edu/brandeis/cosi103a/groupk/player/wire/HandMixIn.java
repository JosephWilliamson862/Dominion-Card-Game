/**
 * Jackson mix-in for Hand. A mix-in lets us attach Jackson annotations to an ATG API class we
 * can't modify. Hand is a record with components (playedCards, unplayedCards) but also exposes
 * getAllCards() as an accessor; Jackson serializes it as "allCards", which is not a constructor
 * parameter, causing deserialization to fail without @JsonIgnoreProperties(ignoreUnknown=true).
 */

package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Jackson mix-in for {@link edu.brandeis.cosi.atg.state.Hand}. Hand is a record (playedCards,
 * unplayedCards) but has getAllCards() which Jackson may serialize as "allCards". Deserialization
 * only has the two components, so we ignore unknown properties.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
interface HandMixIn {
}
