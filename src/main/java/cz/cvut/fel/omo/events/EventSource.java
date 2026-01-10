package cz.cvut.fel.omo.events;

import java.util.Objects;

/**
 * Identifies the origin of an {@link Event}.
 */
public record EventSource(Long sourceId, SourceKind sourceKind) {
    public EventSource {
        Objects.requireNonNull(sourceId);
        Objects.requireNonNull(sourceKind);
    }
    public static EventSource device(long id){
        return new EventSource(id, SourceKind.DEVICE);
    }
    public static EventSource person(long id){
        return new EventSource(id, SourceKind.PERSON);
    }
    public static EventSource system(long id){
        return new EventSource(id, SourceKind.SYSTEM);
    }
}
