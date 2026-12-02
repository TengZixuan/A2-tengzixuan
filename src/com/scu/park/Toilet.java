package com.scu.park;

/**
 * A park toilet: a facility that is NOT an attraction but IS inspectable.
 * It shares no common ancestor with a ride, which demonstrates why the
 * {@link Inspectable} contract is an interface rather than a superclass.
 */
public class Toilet implements Inspectable {

    /** Facility identifier (numeric). */
    private final String facilityId;

    /** Location/label, e.g. "Near Roller Coaster". */
    private final String location;

    /** Closed while an inspection is underway. */
    private boolean closedForInspection = false;

    /** Last recorded inspection note. */
    private String lastInspectionNote = null;

    /**
     * @param facilityId numeric unique ID
     * @param location   where the toilet is located
     */
    public Toilet(String facilityId, String location) {
        if (facilityId == null || !facilityId.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Facility ID must be letters and digits only.");
        }
        this.facilityId = facilityId;
        this.location = location;
    }

    @Override
    public void startInspection() {
        this.closedForInspection = true;
        System.out.println("[Inspect] Toilet " + facilityId + " (" + location
                + ") is now CLOSED for inspection.");
    }

    @Override
    public void finishInspection(boolean passed, String note) {
        this.closedForInspection = false;
        this.lastInspectionNote = (passed ? "PASS" : "FAIL") + " - " + note;
        System.out.println("[Inspect] Toilet " + facilityId + " inspection finished: "
                + lastInspectionNote + ". Reopened.");
    }

    @Override
    public boolean isClosed() {
        return closedForInspection;
    }

    @Override
    public String inspectionStatus() {
        return "Toilet [" + facilityId + "] " + location + ": "
                + (closedForInspection ? "CLOSED for inspection" : "OPEN")
                + (lastInspectionNote == null ? " (not yet inspected)" : "; last: " + lastInspectionNote);
    }

    public String getFacilityId() {
        return facilityId;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return "Toilet{ID='" + facilityId + "', location='" + location + "', closed=" + closedForInspection + "}";
    }
}
