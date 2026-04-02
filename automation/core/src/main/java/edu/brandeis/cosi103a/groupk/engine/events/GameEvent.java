package edu.brandeis.cosi103a.groupk.engine.events;

public record GameEvent(String description) implements Event {

    @Override
    public String getDescription() {
        return description;
    }
    
}
