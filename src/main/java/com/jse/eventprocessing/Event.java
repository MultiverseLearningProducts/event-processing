package com.jse.eventprocessing;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Represents an event in the processing system.
 */
public class Event {
    private EventType type;
    private EventPriority priority;
    private LocalDateTime timestamp;
    private String source;
    private Map<String, Object> data;
    private String id;
    
    /**
     * Constructs a new Event.
     * 
     * @param type The event type
     * @param priority The event priority
     * @param source The source of the event
     * @param data Additional event data
     */
    public Event(EventType type, EventPriority priority, String source, Map<String, Object> data) {
        this.type = type;
        this.priority = priority;
        this.source = source;
        this.data = data != null ? new HashMap<>(data) : new HashMap<>();
        this.timestamp = LocalDateTime.now();
        this.id = UUID.randomUUID().toString();
    }
    
    public EventType getType() {
        return type;
    }
    
    public EventPriority getPriority() {
        return priority;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getSource() {
        return source;
    }
    
    public Map<String, Object> getData() {
        // Return a copy for immutability
        return new HashMap<>(data);
    }
    
    public String getId() {
        return id;
    }
    
    /**
     * Gets a specific data field value.
     * 
     * @param key The data field key
     * @return The value, or null if not present
     */
    public Object getDataField(String key) {
        return data.get(key);
    }
    
    /**
     * Gets amount from data if present (for payment/order events).
     * 
     * @return The amount as Double, or null if not present
     */
    public Double getAmount() {
        Object amountObj = data.get("amount");
        if (amountObj == null) {
            return null;
        }
        if (amountObj instanceof Double) {
            return (Double) amountObj;
        }
        if (amountObj instanceof Number) {
            return ((Number) amountObj).doubleValue();
        }
        return null;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Event event = (Event) obj;
        return id != null ? id.equals(event.id) : event.id == null;
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
    
    @Override
    public String toString() {
        return String.format("Event{id='%s', type=%s, priority=%s, timestamp=%s, source='%s'}", 
                id, type, priority, timestamp, source);
    }
}
