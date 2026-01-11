package com.jse.eventprocessing;

/**
 * Enum representing event priority levels.
 * Higher priority values indicate more urgent events.
 */
public enum EventPriority {
    LOW(1),
    MEDIUM(2),
    HIGH(3);
    
    private final int value;
    
    EventPriority(int value) {
        this.value = value;
    }
    
    public int getValue() {
        return value;
    }
}

