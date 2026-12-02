package com.scu.park;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole collection of attractions in the park.
 * <p>
 * A {@link HashMap} maps each attraction ID directly to its attraction,
 * giving single-step lookup by identifier. A {@link HashSet} collects all
 * visitors admitted across the day so the same person attending multiple
 * attractions is counted only once (relies on Visitor.equals/hashCode by ID).
 */
public class Park {

    /** Attractions keyed by their unique ID for fast lookup. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** All distinct visitors admitted across the whole day. */
    private final Set<Visitor> allVisitors = new HashSet<>();

    /**
     * Register an attraction with the park.
     *
     * @param attraction the attraction to add
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[Park] Cannot register a null attraction.");
            return;
        }
        attractions.put(attraction.getAttractionId(), attraction);
        System.out.println("[Park] Registered " + attraction.getType() + " '"
                + attraction.getName() + "' [" + attraction.getAttractionId() + "].");
    }

    /**
     * Look up an attraction directly by its identifier.
     *
     * @param attractionId the ID to search for
     * @return the matching attraction, or null if none matches
     */
    public Attraction findById(String attractionId) {
        Attraction found = attractions.get(attractionId);
        if (found == null) {
            System.out.println("[Park] No attraction found with ID '" + attractionId + "'.");
        } else {
            System.out.println("[Park] Looked up ID '" + attractionId + "' -> " + found);
        }
        return found;
    }

    /**
     * Report how many "seats" each attraction has served. A repeat visit to
     * the same attraction counts again here (history size, not distinct people).
     */
    public void reportSeatCounts() {
        System.out.println("[Park] Seat count per attraction:");
        if (attractions.isEmpty()) {
            System.out.println("  (no attractions registered)");
            return;
        }
        for (Attraction a : attractions.values()) {
            System.out.println("  - " + a.getName() + " [" + a.getAttractionId()
                    + "]: " + a.historyCount() + " seat(s) served, "
                    + a.getCycleCount() + " cycle(s).");
        }
    }

    /**
     * Rebuild the set of distinct visitors from every attraction's history,
     * then report the park-wide distinct visitor count.
     *
     * @return number of distinct visitors admitted today
     */
    public int reportDistinctVisitors() {
        allVisitors.clear();
        for (Attraction a : attractions.values()) {
            allVisitors.addAll(a.getHistory());
        }
        System.out.println("[Park] Distinct visitors admitted across the park: "
                + allVisitors.size());
        return allVisitors.size();
    }

    /**
     * @return all registered attractions (defensive copy)
     */
    public List<Attraction> listAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * @return the internal ID-to-attraction map (used by backup/restore)
     */
    public Map<String, Attraction> getAttractions() {
        return attractions;
    }
}
