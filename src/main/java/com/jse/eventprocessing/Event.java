package com.jse.eventprocessing;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Represents an event in the processing system.
 * 
 * TODO: Complete the Event class implementation
 */
public class Event {
    private EventType type;
    private EventPriority priority;
    private LocalDateTime timestamp;
    private String source;
    private Map<String, Object> data;
    private String id;
    
    /**
     * TODO: Implement constructor
     */
    public Event(EventType type, EventPriority priority, String source, Map<String, Object> data) {
        // TODO: Initialize all fields
        // Set timestamp to current time
        // Generate unique ID (can use UUID or simple counter)
    }
    
    // TODO: Implement getter methods
    
    public EventType getType() {
        // TODO: Return type
        return null;
    }
    
    public EventPriority getPriority() {
        // TODO: Return priority
        return null;
    }
    
    public LocalDateTime getTimestamp() {
        // TODO: Return timestamp
        return null;
    }
    
    public String getSource() {
        // TODO: Return source
        return null;
    }
    
    public Map<String, Object> getData() {
        // TODO: Return data (consider returning a copy for immutability)
        return null;
    }
    
    public String getId() {
        // TODO: Return id
        return null;
    }
    
    /**
     * Gets a specific data field value.
     */
    public Object getDataField(String key) {
        // TODO: Return value from data map
        return null;
    }
    
    /**
     * Gets amount from data if present (for payment/order events).
     */
    public Double getAmount() {
        // TODO: Extract amount from data map, return null if not present
        return null;
    }
    
    // TODO: Implement equals, hashCode, and toString methods
    
    @Override
    public boolean equals(Object obj) {
        // TODO: Implement equals based on id
        return false;
    }
    
    @Override
    public int hashCode() {
        // TODO: Implement hashCode based on id
        return 0;
    }
    
    @Override
    public String toString() {
        // TODO: Implement toString with key information
        return "";
    }
}

