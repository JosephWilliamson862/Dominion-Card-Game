/**
 * Jackson mix-in for Card. A mix-in lets us attach Jackson annotations to an ATG API class we
 * can't modify. Card is a record with components (type, id) but also exposes category() as an
 * accessor; Jackson serializes it as "category", which is not a constructor parameter, causing
 * deserialization to fail without @JsonIgnoreProperties(ignoreUnknown=true).
 */

package edu.brandeis.cosi103a.groupk.player.wire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Jackson mix-in for {@link edu.brandeis.cosi.atg.cards.Card}. Card is a record (type, id) but
 * has an accessor category() that Jackson serializes. When deserializing, that "category" field
 * is not a constructor parameter, so we ignore unknown properties to avoid InvalidDefinitionException.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
interface CardMixIn {
}
