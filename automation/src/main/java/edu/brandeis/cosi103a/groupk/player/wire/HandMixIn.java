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
