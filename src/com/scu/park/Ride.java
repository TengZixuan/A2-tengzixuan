package com.scu.park;

/**
 * A ride only runs when there is at least one visitor waiting, it has an
 * operator, and it is not closed for inspection. Rides are inspectable.
 */
public class Ride extends Attraction implements Inspectable {

    /**
     * @param rideId   numeric unique ID
     * @param name     ride name
     * @param batchSize riders served per cycle
     */
    public Ride(String rideId, String name, int batchSize) {
        super(rideId, name, batchSize);
    }

    /** A ride may run only when the waiting line is non-empty. */
    @Override
    protected boolean canRun() {
        return !getWaitingLine().isEmpty();
    }

    @Override
    protected String refusalReason() {
        return "no visitors are waiting in the line.";
    }

    @Override
    public String getType() {
        return "Ride";
    }

    // --- Inspectable contract ---

    @Override
    public void startInspection() {
        beginInspection();
    }

    @Override
    public void finishInspection(boolean passed, String note) {
        completeInspection(passed, note);
    }

    @Override
    public String inspectionStatus() {
        return super.inspectionStatus();
    }
}
