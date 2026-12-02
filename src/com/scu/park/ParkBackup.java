package com.scu.park;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Backs a {@link Park} up to a plain text file and restores it on restart.
 * <p>
 * Format (one record per line, comma-delimited):
 * <ul>
 *   <li>{@code A,<type>,<id>,<name>,<batchSize>,<cycleCount>,<operatorId|->,<operatorName|->,<operatorAge|->,<operatorTitle|->}</li>
 *   <li>{@code W,<attractionId>,<visitorId>,<name>,<age>,<ticketType>} - waiting line</li>
 *   <li>{@code H,<attractionId>,<visitorId>,<name>,<age>,<ticketType>} - history</li>
 * </ul>
 * Missing files, unreadable files and malformed lines are reported clearly
 * without crashing the program; one bad line does not discard the rest.
 */
public class ParkBackup {

    /** Delimiter used between fields. */
    private static final String DELIM = ",";

    /**
     * Write the park's attractions, operators, waiting lines and histories.
     *
     * @param park     the park to back up
     * @param fileName output file name (relative to the data folder)
     */
    public void backup(Park park, String fileName) {
        Path path = Paths.get("data", fileName);
        try {
            Files.createDirectories(path.getParent());
        } catch (IOException e) {
            System.out.println("[Backup] Could not create data folder: " + e.getMessage());
            return;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (Attraction a : park.listAttractions()) {
                Staff op = a.getOperator();
                String opField = op == null
                        ? "-"
                        : String.join(DELIM, op.getStaffId(), op.getName(),
                                String.valueOf(op.getAge()), op.getJobTitle());
                writer.write(String.join(DELIM, "A", a.getType(), a.getAttractionId(),
                        a.getName(), String.valueOf(a.getBatchSize()),
                        String.valueOf(a.getCycleCount()), opField));
                writer.newLine();

                for (Visitor v : a.getWaitingLine()) {
                    writer.write(visitorLine("W", a.getAttractionId(), v));
                    writer.newLine();
                }
                for (Visitor v : a.getHistory()) {
                    writer.write(visitorLine("H", a.getAttractionId(), v));
                    writer.newLine();
                }
            }
            System.out.println("[Backup] Park saved to " + path.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("[Backup] FAILED to write file: " + e.getMessage());
        }
    }

    /**
     * Build a W/H record line for a visitor.
     *
     * @param tag          W or H
     * @param attractionId owning attraction
     * @param v            the visitor
     * @return formatted line
     */
    private String visitorLine(String tag, String attractionId, Visitor v) {
        return String.join(DELIM, tag, attractionId, v.getVisitorId(), v.getName(),
                String.valueOf(v.getAge()), v.getTicketType());
    }

    /**
     * Load a previously backed-up park into a fresh {@link Park}.
     *
     * @param fileName input file name (relative to the data folder)
     * @return the restored park (may be partial if the file had issues)
     */
    public Park restore(String fileName) {
        Park park = new Park();
        Path path = Paths.get("data", fileName);

        if (!Files.exists(path)) {
            System.out.println("[Restore] File not found: " + path
                    + ". Starting from an empty park.");
            return park;
        }

        int badLines = 0;
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    restoreLine(park, line);
                } catch (RuntimeException e) {
                    badLines++;
                    System.out.println("[Restore] Skipping malformed line: \"" + line
                            + "\" (" + e.getMessage() + ")");
                }
            }
            System.out.println("[Restore] Loaded from " + path.toAbsolutePath()
                    + (badLines == 0 ? "." : ". " + badLines + " bad line(s) skipped."));
        } catch (IOException e) {
            System.out.println("[Restore] FAILED to read file: " + e.getMessage()
                    + ". Park is empty.");
        }
        return park;
    }

    /**
     * Parse and apply a single record line.
     *
     * @param park destination park
     * @param line one record
     */
    private void restoreLine(Park park, String line) {
        String[] f = line.split(DELIM);
        String tag = f[0];

        switch (tag) {
            case "A" -> restoreAttraction(park, f);
            case "W", "H" -> restoreVisitorRecord(park, f, tag);
            default -> throw new IllegalArgumentException("unknown record tag '" + tag + "'");
        }
    }

    /** Recreate an attraction record from an A line. */
    private void restoreAttraction(Park park, String[] f) {
        // A,type,id,name,batchSize,cycleCount,opId?,opName?,opAge?,opTitle?
        if (f.length < 6) {
            throw new IllegalArgumentException("attraction record too short");
        }
        String type = f[1];
        String id = f[2];
        String name = f[3];
        int batchSize = Integer.parseInt(f[4]);
        int cycleCount = Integer.parseInt(f[5]);

        Attraction a = switch (type) {
            case "Ride" -> new Ride(id, name, batchSize);
            case "Show" -> new Show(id, name, batchSize);
            default -> throw new IllegalArgumentException("unknown attraction type '" + type + "'");
        };

        // Operator fields are present only when not '-'
        if (f.length >= 7 && !f[6].equals("-")) {
            if (f.length < 10) {
                throw new IllegalArgumentException("incomplete operator record");
            }
            Staff op = new Staff(f[6], f[7], Integer.parseInt(f[8]), f[9]);
            a.assignOperator(op);
        }
        // Replay stored cycles (kept for record only; history is restored separately)
        a.restoreCycleCount(cycleCount);
        park.registerAttraction(a);
    }

    /** Reattach a waiting or history visitor record to its attraction. */
    private void restoreVisitorRecord(Park park, String[] f, String tag) {
        // W/H,attractionId,visitorId,name,age,ticketType
        if (f.length < 6) {
            throw new IllegalArgumentException("visitor record too short");
        }
        String attractionId = f[1];
        Visitor v = new Visitor(f[2], f[3], Integer.parseInt(f[4]), f[5]);
        Attraction a = park.findById(attractionId);
        if (a == null) {
            throw new IllegalArgumentException("visitor references unknown attraction '"
                    + attractionId + "'");
        }
        if (tag.equals("W")) {
            a.joinLine(v);
        } else {
            a.recordHistory(v);
        }
    }
}
