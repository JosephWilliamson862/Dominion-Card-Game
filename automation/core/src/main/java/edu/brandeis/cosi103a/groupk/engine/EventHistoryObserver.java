package edu.brandeis.cosi103a.groupk.engine;

import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.state.GameState;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Observer that records all notified game events for later inspection.
 */
public final class EventHistoryObserver implements GameObserver {

    /**
     * Captured state/event pair with arrival order.
     */
    public record ObservedEvent(GameState state, Event event, long sequence) {
    }

    private final List<ObservedEvent> events = new ArrayList<>();
    private long nextSequence = 0;

    @Override
    public synchronized void notifyEvent(GameState state, Event event) {
        events.add(new ObservedEvent(
                Objects.requireNonNull(state, "state"),
                Objects.requireNonNull(event, "event"),
                nextSequence++));
    }

    /**
     * Returns an immutable snapshot of all observed events in order.
     */
    public synchronized List<ObservedEvent> getEvents() {
        return List.copyOf(events);
    }

    /**
     * Clears captured history.
     */
    public synchronized void clear() {
        events.clear();
        nextSequence = 0;
    }
}
