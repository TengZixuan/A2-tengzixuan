package com.scu.park;

/**
 * A show runs whether or not anyone is waiting: a performance goes ahead
 * even to an empty house, and an empty performance still counts as a cycle.
 * Shows are NOT inspectable.
 */
public class Show extends Attraction {

    /**
     * @param showId    numeric unique ID
     * @param name      show name
     * @param batchSize visitors admitted per performance
     */
    public Show(String showId, String name, int batchSize) {
        super(showId, name, batchSize);
    }

    /** A show always may run once it has an operator; the queue may be empty. */
    @Override
    protected boolean canRun() {
        return true;
    }

    @Override
    protected String refusalReason() {
        return "a show should always be able to perform.";
    }

    @Override
    public String getType() {
        return "Show";
    }
}
