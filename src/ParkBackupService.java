import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Saves and restores a park using one pipe-delimited record per line.
 */
public class ParkBackupService {

    private static final String DELIMITER = "\\|";

    /**
     * Saves both managed people and the complete park state.
     *
     * @param system the park management system
     * @param filePath the destination file
     * @return true when the file is written successfully
     */
    public boolean saveSystem(ParkManagementSystem system, Path filePath) {
        if (system == null) {
            System.out.println("System backup failed: management system is required.");
            return false;
        }
        return saveComponents(system.getPark(), system.getPeople(), filePath);
    }

    /**
     * Saves the complete park state to a text file.
     *
     * @param park the park to save
     * @param filePath the destination file
     * @return true when the file is written successfully
     */
    public boolean savePark(Park park, Path filePath) {
        return saveComponents(park, null, filePath);
    }

    private boolean saveComponents(Park park, PersonRegistry people, Path filePath) {
        if (park == null || filePath == null) {
            System.out.println("Backup failed: park and file path are required.");
            return false;
        }

        // Validate every attraction before opening the writer so an unsupported
        // type cannot truncate a previously valid backup.
        for (Attraction attraction : park.getAttractions()) {
            try {
                getKind(attraction);
            } catch (RuntimeException exception) {
                System.out.println("Backup failed: " + exception.getMessage());
                return false;
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            if (people != null) {
                for (Person person : people.getAllPeople()) {
                    if (person instanceof Staff) {
                        Staff staff = (Staff) person;
                        writer.write("PERSON|STAFF|" + staff.getId() + "|"
                                + staff.getName() + "|" + staff.getAge() + "|"
                                + staff.getRole());
                    } else if (person instanceof Visitor) {
                        Visitor visitor = (Visitor) person;
                        writer.write("PERSON|VISITOR|" + visitor.getId() + "|"
                                + visitor.getName() + "|" + visitor.getAge() + "|"
                                + visitor.getTicketType());
                    }
                    writer.newLine();
                }
            }

            writer.write("PARK|" + park.getName());
            writer.newLine();

            // Each attraction is written as a header followed by its dependent
            // operator, queue, and history rows so restoration resolves owners.
            for (Attraction attraction : park.getAttractions()) {
                String kind = getKind(attraction);
                String fields = kind + "|" + attraction.getId() + "|"
                        + attraction.getName() + "|" + attraction.getBatchSize()
                        + "|" + attraction.getCyclesRun();
                if (attraction instanceof Ride) {
                    Ride ride = (Ride) attraction;
                    fields += "|" + ride.isClosedForInspection()
                            + "|" + ride.getLastInspectionResult();
                }
                writer.write("ATTRACTION|" + fields);
                writer.newLine();

                Staff operator = attraction.getOperator();
                if (operator != null) {
                    writer.write("OPERATOR|" + attraction.getId() + "|"
                            + operator.getId() + "|" + operator.getName() + "|"
                            + operator.getAge() + "|" + operator.getRole());
                    writer.newLine();
                }

                for (Visitor visitor : attraction.snapshotWaitingLine()) {
                    writer.write("QUEUE|" + attraction.getId() + "|"
                            + visitorToRecord(visitor));
                    writer.newLine();
                }

                for (Visitor visitor : attraction.snapshotHistory()) {
                    writer.write("HISTORY|" + attraction.getId() + "|"
                            + visitorToRecord(visitor));
                    writer.newLine();
                }
            }
            String peopleSummary = people == null
                    ? ""
                    : ", " + people.size() + " people";
            System.out.println("Backup succeeded: saved " + park.getAttractionCount()
                    + " attractions" + peopleSummary + " to "
                    + filePath + ".");
            return true;
        } catch (IOException exception) {
            System.out.println("Backup failed while writing "
                    + filePath + ": " + exception.getMessage());
            return false;
        } catch (RuntimeException exception) {
            System.out.println("Backup failed: " + exception.getMessage());
            return false;
        }
    }

    /**
     * Loads a park while skipping individual malformed records.
     *
     * @param filePath the backup file
     * @return the restored park, or null when the file cannot be opened
     */
    public Park loadPark(Path filePath) {
        LoadResult result = loadComponents(filePath, false);
        return result == null ? null : result.park;
    }

    /**
     * Loads both managed people and a park into a complete system.
     *
     * @param filePath the backup file
     * @return the restored system, or null when the file cannot be opened
     */
    public ParkManagementSystem loadSystem(Path filePath) {
        LoadResult result = loadComponents(filePath, true);
        if (result == null) {
            return null;
        }
        return new ParkManagementSystem(result.people, result.park);
    }

    private LoadResult loadComponents(Path filePath, boolean includePeople) {
        if (filePath == null) {
            System.out.println("Restore failed: file path is required.");
            return null;
        }

        Park park = new Park("Restored Park");
        PersonRegistry people = includePeople ? new PersonRegistry() : null;
        int validRecords = 0;
        int skippedRecords = 0;

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().length() == 0) {
                    continue;
                }

                try {
                    restoreLine(park, people, line);
                    validRecords++;
                } catch (RuntimeException exception) {
                    skippedRecords++;
                    System.out.println("Restore skipped malformed line " + lineNumber
                            + ": " + exception.getMessage());
                }
            }

            System.out.println("Restore finished: " + park.getAttractionCount()
                    + " attractions restored, " + validRecords + " valid records, "
                    + skippedRecords + " skipped records.");
            return new LoadResult(park, people);
        } catch (IOException exception) {
            System.out.println("Restore failed: cannot read " + filePath
                    + " (" + exception.getMessage() + ").");
            return null;
        }
    }

    private void restoreLine(Park park, PersonRegistry people, String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length == 0) {
            throw new IllegalArgumentException("record type is missing.");
        }

        // The record tag decides how many fields are valid and which object owns
        // the row. Unsupported or malformed records are rejected by the caller.
        String type = parts[0];
        if ("PARK".equals(type)) {
            requirePartCount(parts, 2);
            park.restoreName(parts[1]);
            return;
        }
        if ("PERSON".equals(type)) {
            restorePerson(people, parts);
            return;
        }
        if ("ATTRACTION".equals(type)) {
            restoreAttraction(park, parts);
            return;
        }
        if ("OPERATOR".equals(type)) {
            restoreOperator(park, people, parts);
            return;
        }
        if ("QUEUE".equals(type)) {
            restoreVisitorRecord(park, people, parts, false);
            return;
        }
        if ("HISTORY".equals(type)) {
            restoreVisitorRecord(park, people, parts, true);
            return;
        }
        throw new IllegalArgumentException("unknown record type " + type + ".");
    }

    private void restorePerson(PersonRegistry people, String[] parts) {
        if (people == null) {
            throw new IllegalArgumentException(
                    "person record requires loading the complete system.");
        }
        requirePartCount(parts, 6);
        String personType = parts[1];
        if ("STAFF".equals(personType)) {
            Staff staff = new Staff(parts[2], parts[3],
                    Integer.parseInt(parts[4]), parts[5]);
            if (!people.addStaff(staff)) {
                throw new IllegalArgumentException("duplicate person ID " + parts[2] + ".");
            }
        } else if ("VISITOR".equals(personType)) {
            Visitor visitor = new Visitor(parts[2], parts[3],
                    Integer.parseInt(parts[4]), parts[5]);
            if (!people.addVisitor(visitor)) {
                throw new IllegalArgumentException("duplicate person ID " + parts[2] + ".");
            }
        } else {
            throw new IllegalArgumentException("unknown person type " + personType + ".");
        }
    }

    private void restoreAttraction(Park park, String[] parts) {
        String kind = parts[1];
        String id = parts[2];
        String name = parts[3];
        int capacity = Integer.parseInt(parts[4]);
        int cycles = Integer.parseInt(parts[5]);

        Attraction attraction;
        if ("RIDE".equals(kind)) {
            if (parts.length != 6 && parts.length != 8) {
                throw new IllegalArgumentException(
                        "RIDE expects 6 or 8 fields but found " + parts.length + ".");
            }
            attraction = new Ride(id, name, capacity);
            if (parts.length == 8) {
                if (!"true".equals(parts[6]) && !"false".equals(parts[6])) {
                    throw new IllegalArgumentException(
                            "Invalid ride inspection state: " + parts[6]);
                }
                ((Ride) attraction).restoreInspectionState(
                        "true".equals(parts[6]), parts[7]);
            }
        } else if ("SHOW".equals(kind)) {
            requirePartCount(parts, 6);
            attraction = new Show(id, name, capacity);
        } else {
            throw new IllegalArgumentException("unknown attraction kind " + kind + ".");
        }
        attraction.restoreCyclesRun(cycles);
        if (!park.registerAttraction(attraction)) {
            throw new IllegalArgumentException("duplicate attraction ID " + id + ".");
        }
    }

    private void restoreOperator(Park park, PersonRegistry people, String[] parts) {
        requirePartCount(parts, 6);
        Attraction attraction = requireAttraction(park, parts[1]);
        Staff staff = people == null ? null : people.findStaff(parts[2]);
        if (staff == null) {
            staff = new Staff(parts[2], parts[3],
                    Integer.parseInt(parts[4]), parts[5]);
            if (people != null && !people.addStaff(staff)) {
                throw new IllegalArgumentException(
                        "operator ID " + parts[2] + " conflicts with the person registry.");
            }
        }
        attraction.assignOperator(staff);
    }

    private void restoreVisitorRecord(Park park, PersonRegistry people,
                                      String[] parts, boolean history) {
        requirePartCount(parts, 6);
        Attraction attraction = requireAttraction(park, parts[1]);
        Visitor visitor = people == null ? null : people.findVisitor(parts[2]);
        if (visitor == null) {
            visitor = new Visitor(parts[2], parts[3],
                    Integer.parseInt(parts[4]), parts[5]);
            if (people != null && !people.addVisitor(visitor)) {
                throw new IllegalArgumentException(
                        "visitor ID " + parts[2] + " conflicts with the person registry.");
            }
        }
        if (history) {
            attraction.recordVisitorInHistory(visitor);
        } else {
            attraction.addVisitorToQueue(visitor);
        }
    }

    private Attraction requireAttraction(Park park, String id) {
        Attraction attraction = park.findAttraction(id);
        if (attraction == null) {
            throw new IllegalArgumentException("attraction ID " + id + " is not loaded.");
        }
        return attraction;
    }

    private void requirePartCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("expected " + expected
                    + " fields but found " + parts.length + ".");
        }
    }

    private String getKind(Attraction attraction) {
        if (attraction instanceof Ride) {
            return "RIDE";
        }
        if (attraction instanceof Show) {
            return "SHOW";
        }
        throw new IllegalArgumentException("Unsupported attraction kind.");
    }

    private String visitorToRecord(Visitor visitor) {
        return visitor.getId() + "|" + visitor.getName() + "|" + visitor.getAge()
                + "|" + visitor.getTicketType();
    }

    private static class LoadResult {
        private final Park park;
        private final PersonRegistry people;

        private LoadResult(Park park, PersonRegistry people) {
            this.park = park;
            this.people = people;
        }
    }
}
