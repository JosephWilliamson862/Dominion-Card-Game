package edu.brandeis.cosi103a.groupk.engine.events;

import edu.brandeis.cosi.atg.cards.Card;


public record PlayCardEvent(Card.Type cardType, String playerName) implements Event {
    @Override
    public String getDescription() {
        return "A card was played.";
    }

    public Card.Type getCardType() {
        return cardType;
    }

    public String getPlayerName() {
        return playerName;
    }
    
}
