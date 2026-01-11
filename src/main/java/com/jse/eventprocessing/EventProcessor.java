package com.jse.eventprocessing;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Advanced event processing system using priority queues and Java Streams.
 */
public class EventProcessor {
    private PriorityQueue<Event> eventQueue;
    
    /**
     * Initializes priority queue with custom comparator.
     * Comparator orders by:
     * 1. Priority (HIGH > MEDIUM > LOW)
     * 2. Timestamp (earlier events first)
     */
    public EventProcessor() {
        this.eventQueue = new PriorityQueue<>(
            Comparator.comparing((Event e) -> e.getPriority().getValue())
                      .reversed() // Higher priority value first
                      .thenComparing(Event::getTimestamp) // Earlier timestamp first
        );
    }
    
    /**
     * Adds an event to the priority queue.
     * 
     * @param event The event to add
     */
    public void addEvent(Event event) {
        if (event != null) {
            eventQueue.offer(event);
        }
    }
    
    /**
     * Adds multiple events to the queue.
     * 
     * @param events Collection of events to add
     */
    public void addEvents(Collection<Event> events) {
        if (events != null) {
            events.forEach(this::addEvent);
        }
    }
    
    /**
     * Gets the next event from the queue (highest priority).
     * 
     * @return The next event, or null if queue is empty
     */
    public Event getNextEvent() {
        return eventQueue.poll();
    }
    
    /**
     * Gets all events as a list (maintains priority order).
     * 
     * @return List of all events in priority order
     */
    public List<Event> getAllEvents() {
        // Create a copy of the queue and poll from it to maintain order
        PriorityQueue<Event> copy = new PriorityQueue<>(eventQueue);
        List<Event> result = new ArrayList<>();
        while (!copy.isEmpty()) {
            result.add(copy.poll());
        }
        return result;
    }
    
    /**
     * Filters events by type using Streams.
     * 
     * @param type The event type to filter by
     * @return List of events matching the type
     */
    public List<Event> filterByType(EventType type) {
        return eventQueue.stream()
                .filter(e -> e.getType() == type)
                .collect(Collectors.toList());
    }
    
    /**
     * Filters events by priority using Streams.
     * 
     * @param priority The priority level to filter by
     * @return List of events matching the priority
     */
    public List<Event> filterByPriority(EventPriority priority) {
        return eventQueue.stream()
                .filter(e -> e.getPriority() == priority)
                .collect(Collectors.toList());
    }
    
    /**
     * Filters events by time range using Streams.
     * 
     * @param start Start time (inclusive)
     * @param end End time (inclusive)
     * @return List of events within the time range
     */
    public List<Event> filterByTimeRange(LocalDateTime start, LocalDateTime end) {
        return eventQueue.stream()
                .filter(e -> {
                    LocalDateTime ts = e.getTimestamp();
                    return (ts.isEqual(start) || ts.isAfter(start)) &&
                           (ts.isEqual(end) || ts.isBefore(end));
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Filters events using multiple criteria.
     * 
     * @param type Event type (null to ignore)
     * @param priority Event priority (null to ignore)
     * @param startTime Start time (null to ignore)
     * @param endTime End time (null to ignore)
     * @return List of events matching all criteria
     */
    public List<Event> filterEvents(EventType type, EventPriority priority, 
                                   LocalDateTime startTime, LocalDateTime endTime) {
        Stream<Event> stream = eventQueue.stream();
        
        if (type != null) {
            stream = stream.filter(e -> e.getType() == type);
        }
        if (priority != null) {
            stream = stream.filter(e -> e.getPriority() == priority);
        }
        if (startTime != null) {
            stream = stream.filter(e -> e.getTimestamp().isEqual(startTime) || 
                                       e.getTimestamp().isAfter(startTime));
        }
        if (endTime != null) {
            stream = stream.filter(e -> e.getTimestamp().isEqual(endTime) || 
                                       e.getTimestamp().isBefore(endTime));
        }
        
        return stream.collect(Collectors.toList());
    }
    
    /**
     * Transforms events to extract amounts (for payment/order events).
     * 
     * @return List of amounts extracted from events
     */
    public List<Double> extractAmounts() {
        return eventQueue.stream()
                .map(Event::getAmount)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
    /**
     * Groups events by type using Stream collectors.
     * 
     * @return Map of event type to list of events
     */
    public Map<EventType, List<Event>> groupByType() {
        return eventQueue.stream()
                .collect(Collectors.groupingBy(Event::getType));
    }
    
    /**
     * Groups events by priority using Stream collectors.
     * 
     * @return Map of priority to list of events
     */
    public Map<EventPriority, List<Event>> groupByPriority() {
        return eventQueue.stream()
                .collect(Collectors.groupingBy(Event::getPriority));
    }
    
    /**
     * Counts events by type.
     * 
     * @return Map of event type to count
     */
    public Map<EventType, Long> countByType() {
        return eventQueue.stream()
                .collect(Collectors.groupingBy(Event::getType, Collectors.counting()));
    }
    
    /**
     * Partitions events into high priority and others.
     * 
     * @return Map with true key for high priority events, false for others
     */
    public Map<Boolean, List<Event>> partitionByHighPriority() {
        return eventQueue.stream()
                .collect(Collectors.partitioningBy(e -> e.getPriority() == EventPriority.HIGH));
    }
    
    /**
     * Calculates total amount from all events that have amounts.
     * 
     * @return Total amount, or 0.0 if no amounts found
     */
    public double calculateTotalAmount() {
        return eventQueue.stream()
                .map(Event::getAmount)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();
    }
    
    /**
     * Calculates average amount from events that have amounts.
     * 
     * @return Average amount, or 0.0 if no amounts found
     */
    public double calculateAverageAmount() {
        OptionalDouble average = eventQueue.stream()
                .map(Event::getAmount)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average();
        return average.isPresent() ? average.getAsDouble() : 0.0;
    }
    
    /**
     * Gets top N events by priority.
     * 
     * @param n Number of events to return
     * @return List of top N events
     */
    public List<Event> getTopEvents(int n) {
        return eventQueue.stream()
                .limit(n)
                .collect(Collectors.toList());
    }
    
    /**
     * Processes events in batches using Streams.
     * 
     * @param batchSize Size of each batch
     * @return List of batches (each batch is a list of events)
     */
    public List<List<Event>> processInBatches(int batchSize) {
        List<Event> allEvents = getAllEvents();
        List<List<Event>> batches = new ArrayList<>();
        
        for (int i = 0; i < allEvents.size(); i += batchSize) {
            int end = Math.min(i + batchSize, allEvents.size());
            batches.add(new ArrayList<>(allEvents.subList(i, end)));
        }
        
        return batches;
    }
    
    /**
     * Gets event statistics summary.
     * 
     * @return Map containing various statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total event count
        stats.put("totalCount", eventQueue.size());
        
        // Count by type
        stats.put("countByType", countByType());
        
        // Count by priority
        Map<EventPriority, Long> priorityCounts = eventQueue.stream()
                .collect(Collectors.groupingBy(Event::getPriority, Collectors.counting()));
        stats.put("countByPriority", priorityCounts);
        
        // Total amount
        stats.put("totalAmount", calculateTotalAmount());
        
        // Average amount
        stats.put("averageAmount", calculateAverageAmount());
        
        // Earliest and latest timestamps
        Optional<LocalDateTime> earliest = eventQueue.stream()
                .map(Event::getTimestamp)
                .min(LocalDateTime::compareTo);
        Optional<LocalDateTime> latest = eventQueue.stream()
                .map(Event::getTimestamp)
                .max(LocalDateTime::compareTo);
        
        stats.put("earliestTimestamp", earliest.orElse(null));
        stats.put("latestTimestamp", latest.orElse(null));
        
        return stats;
    }
    
    /**
     * Clears all events from the queue.
     */
    public void clear() {
        eventQueue.clear();
    }
    
    /**
     * Gets the current size of the queue.
     * 
     * @return Number of events in queue
     */
    public int size() {
        return eventQueue.size();
    }
    
    /**
     * Checks if the queue is empty.
     * 
     * @return true if queue is empty
     */
    public boolean isEmpty() {
        return eventQueue.isEmpty();
    }
}
