package edu.brandeis.cosi103a.groupk.engine.events;

import edu.brandeis.cosi.atg.cards.Card;


public record DiscardCardEvent(Card.Type cardType, String playerName) implements Event{
    public DiscardCardEvent {
        if (cardType == null) {
            throw new IllegalArgumentException("cardType cannot be null");
        }
        if (playerName == null) {
            throw new IllegalArgumentException("playerName cannot be null");
        }
    }

    @Override
    public String getDescription() {
        return playerName + " discarded a " + cardType + " card";
    }

    public Card.Type getCardType() {
        return cardType;
    }

    public String getPlayerName() {
        return playerName;
    }
}
