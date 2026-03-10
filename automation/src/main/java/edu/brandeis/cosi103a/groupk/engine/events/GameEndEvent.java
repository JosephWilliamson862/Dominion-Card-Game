package edu.brandeis.cosi103a.groupk.engine.events;

import edu.brandeis.cosi.atg.state.CardStacks;
import edu.brandeis.cosi.atg.state.GameResult;

public record GameEndEvent(CardStacks finalSupply, GameResult result) implements Event {
    @Override
    public String getDescription() {
        return "The game has ended.";
    }

    public CardStacks getFinalSupply() {
        return finalSupply;
    }

    public GameResult getResult() {
        return result;
    }
}
