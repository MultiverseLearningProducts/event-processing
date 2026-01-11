package com.jse.eventprocessing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Test cases for EventProcessor implementation.
 */
public class EventProcessorTest {
    
    private EventProcessor processor;
    private LocalDateTime baseTime;
    
    @BeforeEach
    void setUp() {
        processor = new EventProcessor();
        baseTime = LocalDateTime.now();
    }
    
    @Test
    void testAddAndGetEvent() {
        Event event = createEvent(EventType.ORDER, EventPriority.HIGH, baseTime);
        processor.addEvent(event);
        
        assertEquals(1, processor.size());
        Event retrieved = processor.getNextEvent();
        assertEquals(event, retrieved);
        assertEquals(0, processor.size());
    }
    
    @Test
    void testPriorityOrdering() {
        Event low = createEvent(EventType.ORDER, EventPriority.LOW, baseTime);
        Event high = createEvent(EventType.PAYMENT, EventPriority.HIGH, baseTime.plusSeconds(1));
        Event medium = createEvent(EventType.SHIPMENT, EventPriority.MEDIUM, baseTime.plusSeconds(2));
        
        processor.addEvent(low);
        processor.addEvent(high);
        processor.addEvent(medium);
        
        // High priority should come first
        assertEquals(high, processor.getNextEvent());
        assertEquals(medium, processor.getNextEvent());
        assertEquals(low, processor.getNextEvent());
    }
    
    @Test
    void testTimestampOrdering() {
        Event earlier = createEvent(EventType.ORDER, EventPriority.HIGH, baseTime);
        Event later = createEvent(EventType.PAYMENT, EventPriority.HIGH, baseTime.plusSeconds(1));
        
        processor.addEvent(later);
        processor.addEvent(earlier);
        
        // Earlier event should come first (same priority)
        assertEquals(earlier, processor.getNextEvent());
        assertEquals(later, processor.getNextEvent());
    }
    
    @Test
    void testFilterByType() {
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, baseTime));
        processor.addEvent(createEvent(EventType.PAYMENT, EventPriority.MEDIUM, baseTime));
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.LOW, baseTime));
        
        List<Event> orders = processor.filterByType(EventType.ORDER);
        assertEquals(2, orders.size());
        assertTrue(orders.stream().allMatch(e -> e.getType() == EventType.ORDER));
    }
    
    @Test
    void testFilterByPriority() {
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, baseTime));
        processor.addEvent(createEvent(EventType.PAYMENT, EventPriority.MEDIUM, baseTime));
        processor.addEvent(createEvent(EventType.SHIPMENT, EventPriority.HIGH, baseTime));
        
        List<Event> highPriority = processor.filterByPriority(EventPriority.HIGH);
        assertEquals(2, highPriority.size());
        assertTrue(highPriority.stream().allMatch(e -> e.getPriority() == EventPriority.HIGH));
    }
    
    @Test
    void testFilterByTimeRange() {
        LocalDateTime start = baseTime;
        LocalDateTime middle = baseTime.plusMinutes(5);
        LocalDateTime end = baseTime.plusMinutes(10);
        
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, start));
        processor.addEvent(createEvent(EventType.PAYMENT, EventPriority.MEDIUM, middle));
        processor.addEvent(createEvent(EventType.SHIPMENT, EventPriority.LOW, end.plusMinutes(1)));
        
        List<Event> inRange = processor.filterByTimeRange(start, end);
        assertEquals(2, inRange.size());
    }
    
    @Test
    void testGroupByType() {
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, baseTime));
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.MEDIUM, baseTime));
        processor.addEvent(createEvent(EventType.PAYMENT, EventPriority.HIGH, baseTime));
        
        Map<EventType, List<Event>> grouped = processor.groupByType();
        assertEquals(2, grouped.size());
        assertEquals(2, grouped.get(EventType.ORDER).size());
        assertEquals(1, grouped.get(EventType.PAYMENT).size());
    }
    
    @Test
    void testCountByType() {
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, baseTime));
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.MEDIUM, baseTime));
        processor.addEvent(createEvent(EventType.PAYMENT, EventPriority.HIGH, baseTime));
        
        Map<EventType, Long> counts = processor.countByType();
        assertEquals(2L, counts.get(EventType.ORDER));
        assertEquals(1L, counts.get(EventType.PAYMENT));
    }
    
    @Test
    void testPartitionByHighPriority() {
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, baseTime));
        processor.addEvent(createEvent(EventType.PAYMENT, EventPriority.MEDIUM, baseTime));
        processor.addEvent(createEvent(EventType.SHIPMENT, EventPriority.LOW, baseTime));
        
        Map<Boolean, List<Event>> partitioned = processor.partitionByHighPriority();
        assertEquals(1, partitioned.get(true).size());
        assertEquals(2, partitioned.get(false).size());
    }
    
    @Test
    void testExtractAmounts() {
        Map<String, Object> data1 = new HashMap<>();
        data1.put("amount", 100.0);
        Event event1 = new Event(EventType.PAYMENT, EventPriority.HIGH, "source1", data1);
        
        Map<String, Object> data2 = new HashMap<>();
        data2.put("amount", 200.0);
        Event event2 = new Event(EventType.ORDER, EventPriority.MEDIUM, "source2", data2);
        
        processor.addEvent(event1);
        processor.addEvent(event2);
        
        List<Double> amounts = processor.extractAmounts();
        assertEquals(2, amounts.size());
        assertTrue(amounts.contains(100.0));
        assertTrue(amounts.contains(200.0));
    }
    
    @Test
    void testCalculateTotalAmount() {
        Map<String, Object> data1 = new HashMap<>();
        data1.put("amount", 100.0);
        Event event1 = new Event(EventType.PAYMENT, EventPriority.HIGH, "source1", data1);
        
        Map<String, Object> data2 = new HashMap<>();
        data2.put("amount", 200.0);
        Event event2 = new Event(EventType.ORDER, EventPriority.MEDIUM, "source2", data2);
        
        processor.addEvent(event1);
        processor.addEvent(event2);
        
        assertEquals(300.0, processor.calculateTotalAmount(), 0.01);
    }
    
    @Test
    void testGetTopEvents() {
        for (int i = 0; i < 10; i++) {
            processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, baseTime.plusSeconds(i)));
        }
        
        List<Event> top5 = processor.getTopEvents(5);
        assertEquals(5, top5.size());
        assertEquals(10, processor.size()); // Original queue should be unchanged
    }
    
    @Test
    void testProcessInBatches() {
        for (int i = 0; i < 7; i++) {
            processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, baseTime.plusSeconds(i)));
        }
        
        List<List<Event>> batches = processor.processInBatches(3);
        assertEquals(3, batches.size());
        assertEquals(3, batches.get(0).size());
        assertEquals(3, batches.get(1).size());
        assertEquals(1, batches.get(2).size());
    }
    
    @Test
    void testGetStatistics() {
        Map<String, Object> data = new HashMap<>();
        data.put("amount", 100.0);
        processor.addEvent(new Event(EventType.ORDER, EventPriority.HIGH, "source1", data));
        processor.addEvent(createEvent(EventType.PAYMENT, EventPriority.MEDIUM, baseTime));
        
        Map<String, Object> stats = processor.getStatistics();
        assertNotNull(stats);
        assertEquals(2L, stats.get("totalCount"));
    }
    
    @Test
    void testClear() {
        processor.addEvent(createEvent(EventType.ORDER, EventPriority.HIGH, baseTime));
        processor.clear();
        
        assertTrue(processor.isEmpty());
        assertEquals(0, processor.size());
    }
    
    // Helper method to create events
    private Event createEvent(EventType type, EventPriority priority, LocalDateTime timestamp) {
        Map<String, Object> data = new HashMap<>();
        Event event = new Event(type, priority, "test-source", data);
        // Note: You may need to adjust this based on your Event constructor
        return event;
    }
}

