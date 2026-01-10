package cz.cvut.fel.omo.events;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Represents a single system event (e.g., sensor reading, device error).
 * Immutable and identified by a unique ID and timestamp.
 */
public class Event {
    private static final AtomicLong ID_SEQ = new AtomicLong(1);
    private final Long id;
    private final EventType eventType;
    private final EventSource source;
    private final Priority priority;
    private final Instant createdAt;

    public Event(Long id, EventType eventType, EventSource source, Priority priority, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.eventType = Objects.requireNonNull(eventType, "eventType");
        this.source = Objects.requireNonNull(source, "source");
        this.priority = Objects.requireNonNull(priority, "priority");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public Event(Long id, EventType eventType, EventSource source, Priority priority) {
        this(id, eventType, source, priority, Instant.now());
    }

    /**
     * Factory method to create a new event with an auto-generated ID.
     */
    public static Event create(EventType eventType, EventSource source, Priority priority) {
        return new Event(ID_SEQ.getAndIncrement(), eventType, source, priority, Instant.now());
    }

    public Long getId() {
        return id;
    }

    public EventType getEventType() {
        return eventType;
    }

    public EventSource getSource() {
        return source;
    }

    public Long getSourceId() {
        return source.sourceId();
    }

    public SourceKind getSourceKind() {
        return source.sourceKind();
    }

    public Priority getPriority() {
        return priority;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", eventType=" + eventType +
                ", source=" + source +
                ", priority=" + priority +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Event event)) return false;
        return id.equals(event.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
