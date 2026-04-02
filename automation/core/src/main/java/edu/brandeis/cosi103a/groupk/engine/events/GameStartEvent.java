package edu.brandeis.cosi103a.groupk.engine.events;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.state.CardStacks;

public record GameStartEvent(ImmutableList<String> playerNames, CardStacks initialSupply) implements Event {
    public GameStartEvent {
        if (playerNames == null) {
            throw new IllegalArgumentException("playerNames cannot be null");
        }
        if (initialSupply == null) {
            throw new IllegalArgumentException("initialSupply cannot be null");
        }
    }

    @Override
    public String getDescription() {
        return "Game started with players: " + String.join(", ", playerNames);
    }

    public ImmutableList<String> getPlayerNames() {
        return playerNames;
    }

    public CardStacks getInitialSupply() {
        return initialSupply;
    }
}
