package com.scu.park;

import java.util.Comparator;

/**
 * Represents a visitor to the park. A visitor has a numeric ID, a name,
 * an age, and an additional ticket-type attribute.
 * <p>
 * The class implements {@link Comparable} so visitors can be ordered
 * naturally by age, and exposes a separate {@link Comparator} for ordering
 * by name then ID (used by the visit history in Part 4).
 */
public class Visitor implements Comparable<Visitor> {

    /** Numeric-only identifier for the visitor. */
    private final String visitorId;

    /** Visitor's full name. */
    private String name;

    /** Visitor's age in years. */
    private int age;

    /** Ticket type held by the visitor, e.g. "Single", "Family", "VIP". */
    private String ticketType;

    /**
     * Full constructor with validation.
     *
     * @param visitorId  numeric-only ID
     * @param name       full name
     * @param age        age in years (must be non-negative)
     * @param ticketType ticket type
     */
    public Visitor(String visitorId, String name, int age, String ticketType) {
        if (visitorId == null || !visitorId.matches("\\d+")) {
            throw new IllegalArgumentException("Visitor ID must contain digits only.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Visitor name must not be blank.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Visitor age must not be negative.");
        }
        this.visitorId = visitorId;
        this.name = name;
        this.age = age;
        this.ticketType = ticketType;
    }

    /**
     * Convenience constructor applying a default ticket type.
     *
     * @param visitorId numeric-only ID
     * @param name      full name
     * @param age       age in years
     */
    public Visitor(String visitorId, String name, int age) {
        this(visitorId, name, age, "Single");
    }

    // --- Getters ---

    public String getVisitorId() {
        return visitorId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getTicketType() {
        return ticketType;
    }

    // --- Setters with validation ---

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }

    public void setAge(int age) {
        if (age >= 0) {
            this.age = age;
        }
    }

    public void setTicketType(String ticketType) {
        this.ticketType = ticketType;
    }

    /**
     * Natural ordering: younger visitors first; ties broken by ID.
     *
     * @param other the visitor to compare against
     * @return negative, zero, or positive as in {@link Comparable}
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(this.age, other.age);
        if (byAge != 0) {
            return byAge;
        }
        return this.visitorId.compareTo(other.visitorId);
    }

    /**
     * Secondary ordering used by the history: name (alphabetical) first,
     * then visitor ID for visitors sharing the same name.
     */
    public static final Comparator<Visitor> BY_NAME_THEN_ID =
            Comparator.comparing(Visitor::getName)
                    .thenComparing(Visitor::getVisitorId);

    /**
     * Two visitors are the same person when their IDs match. This lets
     * collections such as {@link java.util.HashSet} and the history's
     * {@code contains} treat duplicates correctly.
     *
     * @param o object to compare
     * @return true if both visitors share the same ID
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Visitor other)) {
            return false;
        }
        return visitorId.equals(other.visitorId);
    }

    @Override
    public int hashCode() {
        return visitorId.hashCode();
    }

    /**
     * @return readable multi-field description used by System.out.println
     */
    @Override
    public String toString() {
        return "Visitor{ID='" + visitorId + "', name='" + name + "', age=" + age
                + ", ticketType='" + ticketType + "'}";
    }
}
