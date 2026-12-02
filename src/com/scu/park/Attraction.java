package com.scu.park;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract base for every attraction in the park (rides and shows).
 * <p>
 * It holds all shared state and behaviour: identifier, name, waiting line,
 * served-visitor history, operator, batch size, cycle count and inspection
 * state. Subclasses supply their own rule for whether a cycle may run.
 * <p>
 * The waiting line uses a {@link LinkedList} acting as a FIFO queue because
 * visitors are served strictly in arrival order with no fixed capacity.
 * The history uses an {@link ArrayList} because it grows, is traversed often,
 * and may legitimately contain the same visitor on multiple occasions.
 */
public abstract class Attraction {

    /** Unique attraction identifier (numeric). */
    private final String attractionId;

    /** Human-readable attraction name. */
    private final String name;

    /** Maximum number of visitors served in one cycle. */
    private final int batchSize;

    /** Operator currently assigned; null when unstaffed. */
    private Staff operator;

    /** FIFO waiting line, preserving arrival order. */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Served-visitor history (may repeat a visitor across cycles). */
    private final List<Visitor> history = new ArrayList<>();

    /** Number of cycles completed during the day. */
    private int cycleCount = 0;

    /** Closed while an inspection is underway. */
    private boolean closedForInspection = false;

    /** Last recorded inspection note; null if not yet inspected. */
    private String lastInspectionNote = null;

    /**
     * @param attractionId numeric unique ID
     * @param name         attraction name
     * @param batchSize    visitors served per cycle (must be positive)
     */
    public Attraction(String attractionId, String name, int batchSize) {
        if (attractionId == null || !attractionId.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Attraction ID must be letters and digits only.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be positive.");
        }
        this.attractionId = attractionId;
        this.name = name;
        this.batchSize = batchSize;
    }

    // ------------------------------------------------------------------
    // Operator management
    // ------------------------------------------------------------------

    /**
     * Assign an operator to this attraction.
     *
     * @param staff the staff member to assign
     */
    public void assignOperator(Staff staff) {
        this.operator = staff;
        System.out.println("[Operator] " + name + " (" + attractionId + ") assigned to "
                + (staff == null ? "nobody" : staff.getName() + " [" + staff.getStaffId() + "]"));
    }

    /** Remove the current operator. */
    public void removeOperator() {
        System.out.println("[Operator] " + name + " (" + attractionId + ") operator "
                + (operator == null ? "was already unassigned" : operator.getName() + " removed"));
        this.operator = null;
    }

    // ------------------------------------------------------------------
    // Part 3 - waiting line (FIFO)
    // ------------------------------------------------------------------

    /**
     * Add a visitor to the back of the waiting line.
     *
     * @param visitor the visitor joining
     */
    public void joinLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[Line] Cannot add a null visitor to " + name + ".");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("[Line] " + visitor.getName() + " [" + visitor.getVisitorId()
                + "] joined the line for " + name + ". Waiting: " + waitingLine.size());
    }

    /**
     * Remove and return the visitor at the front of the line.
     *
     * @return the next visitor, or null if the line is empty
     */
    public Visitor serveNext() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[Line] No one is waiting for " + name + " to serve.");
        } else {
            System.out.println("[Line] " + next.getName() + " [" + next.getVisitorId()
                    + "] is next to be served at " + name + ".");
        }
        return next;
    }

    /** Print all waiting visitors in arrival order. */
    public void displayWaitingLine() {
        System.out.println("[Line] Waiting line for " + name + " (" + attractionId
                + "), " + waitingLine.size() + " visitor(s):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int position = 1;
        for (Visitor v : waitingLine) {
            System.out.println("  " + position + ". " + v);
            position++;
        }
    }

    // ------------------------------------------------------------------
    // Part 4 - visit history
    // ------------------------------------------------------------------

    /**
     * Record a visitor as having been served.
     *
     * @param visitor the served visitor
     */
    public void recordHistory(Visitor visitor) {
        if (visitor == null) {
            return;
        }
        history.add(visitor);
        System.out.println("[History] " + visitor.getName() + " [" + visitor.getVisitorId()
                + "] recorded in the history of " + name + ". Total served: " + history.size());
    }

    /**
     * Check whether a visitor already appears in the history.
     *
     * @param visitor visitor to look for
     * @return true if present (equality by visitor ID)
     */
    public boolean hasServed(Visitor visitor) {
        return visitor != null && history.contains(visitor);
    }

    /**
     * @return number of visitor records in the history (repeats count)
     */
    public int historyCount() {
        return history.size();
    }

    /** Print the history in insertion order. */
    public void displayHistory() {
        System.out.println("[History] Visit history for " + name + " (" + attractionId
                + "), " + history.size() + " record(s):");
        if (history.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : history) {
            System.out.println("  - " + v);
        }
    }

    /** Print the history ordered by visitor age (natural ordering). */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        sorted.sort(Visitor::compareTo);
        System.out.println("[History] " + name + " history ordered by age:");
        if (sorted.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : sorted) {
            System.out.println("  - " + v);
        }
    }

    /** Print the history ordered by name, then visitor ID. */
    public void displayHistoryByNameThenId() {
        List<Visitor> sorted = new ArrayList<>(history);
        sorted.sort(Visitor.BY_NAME_THEN_ID);
        System.out.println("[History] " + name + " history ordered by name then ID:");
        if (sorted.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : sorted) {
            System.out.println("  - " + v);
        }
    }

    // ------------------------------------------------------------------
    // Part 5 - operating a cycle (template method)
    // ------------------------------------------------------------------

    /**
     * Attempt to run one cycle. The shared skeleton checks common preconditions,
     * delegates the attraction-specific rule to {@link #canRun()}, then serves
     * up to {@code batchSize} visitors from the line into the history.
     */
    public final void runCycle() {
        System.out.println("----- Cycle attempt: " + name + " (" + attractionId + ") -----");

        if (operator == null) {
            System.out.println("[Cycle] REFUSED: " + name + " has no operator assigned.");
            return;
        }
        if (closedForInspection) {
            System.out.println("[Cycle] REFUSED: " + name + " is closed for inspection.");
            return;
        }
        if (!canRun()) {
            System.out.println("[Cycle] REFUSED: " + refusalReason());
            return;
        }

        int servedThisCycle = 0;
        for (int i = 0; i < batchSize; i++) {
            Visitor v = waitingLine.poll();
            if (v == null) {
                break; // line exhausted before the batch filled
            }
            recordHistory(v);
            servedThisCycle++;
        }
        cycleCount++;
        System.out.println("[Cycle] Completed at " + name + ": " + servedThisCycle
                + " visitor(s) served. Cycles so far: " + cycleCount);
    }

    /**
     * Attraction-specific rule deciding whether a cycle may run.
     *
     * @return true if the cycle is allowed to proceed
     */
    protected abstract boolean canRun();

    /**
     * Human-readable reason used when {@link #canRun()} returns false.
     *
     * @return refusal reason
     */
    protected abstract String refusalReason();

    // ------------------------------------------------------------------
    // Inspection state (shared by attractions that are inspectable)
    // ------------------------------------------------------------------

    /** Mark the attraction closed at the start of an inspection. */
    protected void beginInspection() {
        this.closedForInspection = true;
        System.out.println("[Inspect] " + name + " is now CLOSED for inspection.");
    }

    /**
     * Record the inspection outcome and reopen the attraction.
     *
     * @param passed inspection result
     * @param note   inspector note
     */
    protected void completeInspection(boolean passed, String note) {
        this.closedForInspection = false;
        this.lastInspectionNote = (passed ? "PASS" : "FAIL") + " - " + note;
        System.out.println("[Inspect] " + name + " inspection finished: " + lastInspectionNote
                + ". Reopened.");
    }

    /** @return true while closed for inspection */
    public boolean isClosed() {
        return closedForInspection;
    }

    /** @return inspection status text */
    public String inspectionStatus() {
        return name + " [" + attractionId + "]: "
                + (closedForInspection ? "CLOSED for inspection" : "OPEN")
                + (lastInspectionNote == null ? " (not yet inspected)" : "; last: " + lastInspectionNote);
    }

    // ------------------------------------------------------------------
    // Getters used by the park manager and persistence
    // ------------------------------------------------------------------

    public String getAttractionId() {
        return attractionId;
    }

    public String getName() {
        return name;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public Staff getOperator() {
        return operator;
    }

    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * Restore the recorded cycle count during file reload.
     *
     * @param count cycle count to restore
     */
    void restoreCycleCount(int count) {
        this.cycleCount = Math.max(0, count);
    }

    /** @return a copy of the waiting line for persistence/reporting */
    public List<Visitor> getWaitingLine() {
        return new ArrayList<>(waitingLine);
    }

    /** @return a copy of the served history for persistence/reporting */
    public List<Visitor> getHistory() {
        return new ArrayList<>(history);
    }

    /** @return true if this attraction is a show (used by file persistence) */
    public abstract String getType();

    @Override
    public String toString() {
        return getType() + "{" + "ID='" + attractionId + "', name='" + name
                + "', batchSize=" + batchSize + ", cycles=" + cycleCount
                + ", waiting=" + waitingLine.size() + ", served=" + history.size()
                + ", operator=" + (operator == null ? "none" : operator.getName()) + "}";
    }
}
