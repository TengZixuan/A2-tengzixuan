package com.scu.park;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Demonstration driver for Assessment 2.
 * <p>
 * The main method is split into eight logical parts matching the brief.
 * There is no UI; every action prints a clear log to the console.
 */
public class AssignmentTwo {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" PROG2004 Assessment 2 - Theme Park Management ");
        System.out.println("==================================================");

        partOne();
        partTwo();
        partThree();
        partFour();
        partFive();
        partSix();
        partSeven();
        partEight();

        System.out.println("\n===== Demonstration complete =====");
    }

    // ==================================================================
    // PART 1 - Modelling the park's people
    // ==================================================================
    private static void partOne() {
        System.out.println("\n----- PART 1: People (Staff / Visitor) -----");

        Staff alice = new Staff("101", "Alice Brown", 34, "Ride Operator");
        Staff bob = new Staff("102", "Bob Chen", 28); // default job title

        Visitor v1 = new Visitor("201", "Zhang Wei", 22, "Single");
        Visitor v2 = new Visitor("202", "Li Na", 30, "Family");
        Visitor v3 = new Visitor("203", "Wang Fang", 18, "VIP");
        Visitor v4 = new Visitor("204", "Chen Jie", 25, "Single");

        System.out.println("Staff members:");
        System.out.println("  " + alice);
        System.out.println("  " + bob);

        System.out.println("Visitors (original order):");
        List<Visitor> visitors = new ArrayList<>(List.of(v1, v2, v3, v4));
        visitors.forEach(v -> System.out.println("  " + v));

        // Natural ordering by age (Comparable)
        Collections.sort(visitors);
        System.out.println("Visitors ordered by age:");
        visitors.forEach(v -> System.out.println("  " + v));

        // Equality: same ID means the same person
        Visitor duplicate = new Visitor("201", "Zhang Wei", 22, "Single");
        System.out.println("v1 equals duplicate (same ID)? " + v1.equals(duplicate));
    }

    // ==================================================================
    // PART 2 - Modelling the park's attractions and inspectable items
    // ==================================================================
    private static void partTwo() {
        System.out.println("\n----- PART 2: Attractions & Inspection -----");

        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        Show theatre = new Show("S1", "Magic Theatre", 3);
        Toilet toilet = new Toilet("T1", "Near Main Entrance");

        System.out.println("Created: " + coaster);
        System.out.println("Created: " + theatre);
        System.out.println("Created: " + toilet);

        Staff inspector = new Staff("103", "Diana Liu", 40, "Safety Inspector");

        // Assign then remove an operator
        coaster.assignOperator(inspector);
        coaster.removeOperator();

        // Inspect a ride and a toilet through the shared Inspectable contract
        inspector.performInspection(coaster, true, "All restraints secure.");
        inspector.performInspection(toilet, false, "Door lock faulty, follow-up needed.");

        System.out.println("Ride status: " + coaster.inspectionStatus());
        System.out.println("Toilet status: " + toilet.inspectionStatus());
    }

    // ==================================================================
    // PART 3 - The waiting line
    // ==================================================================
    private static void partThree() {
        System.out.println("\n----- PART 3: Waiting Line -----");

        Ride carousel = new Ride("R2", "Merry-Go-Round", 2);
        Visitor a = new Visitor("301", "Emma", 19);
        Visitor b = new Visitor("302", "Frank", 27);
        Visitor c = new Visitor("303", "Grace", 21);

        carousel.joinLine(a);
        carousel.joinLine(b);
        carousel.joinLine(c);
        carousel.displayWaitingLine();

        System.out.println("Serving the next visitor...");
        carousel.serveNext();
        carousel.displayWaitingLine();
    }

    // ==================================================================
    // PART 4 - The visit history
    // ==================================================================
    private static void partFour() {
        System.out.println("\n----- PART 4: Visit History -----");

        Show show = new Show("S2", "Street Parade", 4);
        Visitor x = new Visitor("401", "Helen", 33, "Family");
        Visitor y = new Visitor("402", "Ivan", 16, "Single");
        Visitor z = new Visitor("403", "Helen", 28, "VIP"); // same name, different person

        show.recordHistory(x);
        show.recordHistory(y);
        show.recordHistory(z);

        System.out.println("History contains Ivan? " + show.hasServed(y));
        System.out.println("History contains a stranger? "
                + show.hasServed(new Visitor("404", "Jack", 40)));
        System.out.println("History record count: " + show.historyCount());

        show.displayHistory();
        show.displayHistoryByAge();
        show.displayHistoryByNameThenId();
    }

    // ==================================================================
    // PART 5 - Operating an attraction
    // ==================================================================
    private static void partFive() {
        System.out.println("\n----- PART 5: Operating Cycles -----");

        Staff op = new Staff("104", "Kevin", 31, "Operator");

        Ride ride = new Ride("R3", "Log Flume", 2);
        Show show = new Show("S3", "Night Concert", 3);

        ride.assignOperator(op);
        show.assignOperator(op);

        // Ride with waiting visitors
        ride.joinLine(new Visitor("501", "Lily", 20));
        ride.joinLine(new Visitor("502", "Mike", 24));
        ride.joinLine(new Visitor("503", "Nina", 22));

        System.out.println("> Ride first cycle:");
        ride.runCycle();
        System.out.println("Ride cycles: " + ride.getCycleCount()
                + ", waiting: " + ride.getWaitingLine().size()
                + ", served: " + ride.historyCount());

        // Ride refuses: queue now has one left, run again then empty
        System.out.println("> Ride second cycle:");
        ride.runCycle();
        System.out.println("> Ride third cycle (line should be empty -> refuse):");
        ride.runCycle();

        // Ride refuses: closed for inspection
        ride.startInspection();
        System.out.println("> Ride while closed -> refuse:");
        ride.runCycle();
        ride.finishInspection(true, "Passed after check.");

        // Show performs to an empty house
        System.out.println("> Show cycle with an empty queue (still runs):");
        show.runCycle();
        System.out.println("Show cycles: " + show.getCycleCount());

        // Show without an operator refuses
        show.removeOperator();
        System.out.println("> Show with no operator -> refuse:");
        show.runCycle();
    }

    // ==================================================================
    // PART 6 - Managing the park
    // ==================================================================
    private static void partSix() {
        System.out.println("\n----- PART 6: Park Management -----");

        Park park = new Park();

        Ride r1 = new Ride("R10", "Coaster", 2);
        Ride r2 = new Ride("R11", "Drop Tower", 3);
        Show s1 = new Show("S10", "Cinema", 4);

        Staff op = new Staff("107", "Mason", 32, "Operator");
        r1.assignOperator(op);
        r2.assignOperator(op);
        s1.assignOperator(op);

        park.registerAttraction(r1);
        park.registerAttraction(r2);
        park.registerAttraction(s1);

        // Serve some visitors; one repeats across attractions
        Visitor common = new Visitor("601", "Oscar", 23);
        Visitor p2 = new Visitor("602", "Penny", 19);
        Visitor p3 = new Visitor("603", "Quinn", 30);

        r1.joinLine(common);
        r1.joinLine(p2);
        r1.runCycle();

        r2.joinLine(common); // same person again
        r2.joinLine(p3);
        r2.runCycle();

        s1.joinLine(p2);
        s1.runCycle();

        Attraction found = park.findById("R11");
        System.out.println("Lookup result: " + found);
        park.findById("R99");

        park.reportSeatCounts();
        park.reportDistinctVisitors();
    }

    // ==================================================================
    // PART 7 - Backing up and restoring the park
    // ==================================================================
    private static void partSeven() {
        System.out.println("\n----- PART 7: Backup & Restore -----");

        Park original = new Park();
        Ride r = new Ride("R20", "Backup Ride", 2);
        Show s = new Show("S20", "Backup Show", 3);
        Staff op = new Staff("105", "Rita", 36, "Operator");
        r.assignOperator(op);

        r.joinLine(new Visitor("701", "Sam", 21));
        r.joinLine(new Visitor("702", "Tina", 26));
        r.recordHistory(new Visitor("703", "Uma", 33));

        s.joinLine(new Visitor("704", "Victor", 28));
        s.recordHistory(new Visitor("705", "Wendy", 22));
        s.recordHistory(new Visitor("705", "Wendy", 22)); // repeat visit

        original.registerAttraction(r);
        original.registerAttraction(s);

        ParkBackup backup = new ParkBackup();
        backup.backup(original, "park_backup.csv");

        // Restore into a fresh park and compare
        Park restored = backup.restore("park_backup.csv");
        System.out.println("Restored attractions:");
        restored.listAttractions().forEach(a -> System.out.println("  " + a));

        for (Attraction a : restored.listAttractions()) {
            System.out.println("  " + a.getName() + " -> waiting " + a.getWaitingLine().size()
                    + ", history " + a.historyCount() + ", cycles " + a.getCycleCount());
        }

        // Missing file
        System.out.println("> Restore a missing file:");
        backup.restore("does_not_exist.csv");

        // Corrupted / malformed file
        try {
            java.nio.file.Path bad = java.nio.file.Paths.get("data", "corrupted.csv");
            java.nio.file.Files.createDirectories(bad.getParent());
            java.nio.file.Files.writeString(bad,
                    "A,Ride,R30,Broken Ride,2\n" + "W,R30,bad-line-no-comma-at-all\n"
                            + "A,UnknownType,R31,X,2,1\n");
            System.out.println("> Restore a corrupted file:");
            backup.restore("corrupted.csv");
        } catch (Exception e) {
            System.out.println("[Restore] Corruption test setup failed: " + e.getMessage());
        }
    }

    // ==================================================================
    // PART 8 - Running the park concurrently
    // ==================================================================
    private static void partEight() {
        System.out.println("\n----- PART 8: Concurrent Operation -----");

        Park park = new Park();
        Ride ride = new Ride("R30", "Concurrent Coaster", 2);
        Show show = new Show("S30", "Concurrent Show", 3);
        Staff op = new Staff("106", "Steve", 29, "Operator");
        ride.assignOperator(op);
        show.assignOperator(op);

        // Queue several visitors for the ride; the show starts empty.
        for (int i = 0; i < 6; i++) {
            ride.joinLine(new Visitor("80" + i, "Visitor" + i, 18 + i));
        }

        park.registerAttraction(ride);
        park.registerAttraction(show);

        ConcurrentParkRunner runner = new ConcurrentParkRunner();
        int total = runner.runConcurrently(park.listAttractions(), 3);

        System.out.println("Final park-wide total reported: " + total);
    }
}
