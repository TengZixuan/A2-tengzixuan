package com.scu.park;

/**
 * Contract for anything in the park that staff can inspect for safety.
 * <p>
 * The contract is deliberately generic: a ride and a toilet share nothing
 * else in the type hierarchy, yet both must be closable during inspection,
 * record the inspection outcome, and report their current status.
 * Attraction-specific behaviour (queues, cycles) does NOT belong here.
 */
public interface Inspectable {

    /**
     * Begin an inspection. The object must be closed while inspection
     * is underway so it cannot be used.
     */
    void startInspection();

    /**
     * Record the outcome of an inspection and reopen the object.
     *
     * @param passed true if the inspection passed, false otherwise
     * @param note   short inspector note/comment
     */
    void finishInspection(boolean passed, String note);

    /**
     * @return true while the object is closed for inspection and cannot be used
     */
    boolean isClosed();

    /**
     * @return a short human-readable status including the last inspection result
     */
    String inspectionStatus();
}
