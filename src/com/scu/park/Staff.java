package com.scu.park;

/**
 * Represents a member of park staff who operates an attraction.
 * A staff member is identified by a numeric ID and has a name, an age,
 * and a role-specific job title.
 */
public class Staff {

    /** Numeric-only identifier for the staff member. */
    private final String staffId;

    /** Staff member's full name. */
    private String name;

    /** Staff member's age in years. */
    private int age;

    /** Role held by the staff member (e.g. "Ride Operator", "Performer"). */
    private String jobTitle;

    /**
     * Full constructor with validation.
     *
     * @param staffId  numeric-only ID
     * @param name     full name
     * @param age      age in years (must be positive)
     * @param jobTitle role in the park
     */
    public Staff(String staffId, String name, int age, String jobTitle) {
        if (staffId == null || !staffId.matches("\\d+")) {
            throw new IllegalArgumentException("Staff ID must contain digits only.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Staff name must not be blank.");
        }
        if (age <= 0) {
            throw new IllegalArgumentException("Staff age must be positive.");
        }
        this.staffId = staffId;
        this.name = name;
        this.age = age;
        this.jobTitle = jobTitle;
    }

    /**
     * Convenience constructor that applies a default job title.
     *
     * @param staffId numeric-only ID
     * @param name    full name
     * @param age     age in years
     */
    public Staff(String staffId, String name, int age) {
        this(staffId, name, age, "Attendant");
    }

    // --- Getters (controlled read access; fields are not exposed for direct mutation) ---

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * Carry out an inspection on any {@link Inspectable} item (a ride, a
     * toilet, ...). The same method works through the shared interface, so
     * the staff member does not need to know the concrete type.
     *
     * @param item   the item to inspect
     * @param passed inspection outcome
     * @param note   inspector note
     */
    public void performInspection(Inspectable item, boolean passed, String note) {
        if (item == null) {
            System.out.println("[Inspect] " + name + " has nothing to inspect.");
            return;
        }
        System.out.println("[Inspect] " + name + " [" + staffId + "] begins inspecting: "
                + item.inspectionStatus());
        item.startInspection();
        System.out.println("[Inspect] While closed, status: " + item.inspectionStatus());
        item.finishInspection(passed, note);
        System.out.println("[Inspect] After inspection: " + item.inspectionStatus());
    }

    // --- Setters with light validation, keeping the object in a valid state ---

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }

    public void setAge(int age) {
        if (age > 0) {
            this.age = age;
        }
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    /**
     * Staff equality is based on the unique staff ID.
     *
     * @param o object to compare
     * @return true if both staff members share the same ID
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Staff other)) {
            return false;
        }
        return staffId.equals(other.staffId);
    }

    @Override
    public int hashCode() {
        return staffId.hashCode();
    }

    /**
     * @return readable multi-field description used by System.out.println
     */
    @Override
    public String toString() {
        return "Staff{ID='" + staffId + "', name='" + name + "', age=" + age
                + ", jobTitle='" + jobTitle + "'}";
    }
}
