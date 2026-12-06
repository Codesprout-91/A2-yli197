import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Demonstrates all eight assessment parts for the theme park management system.
 */
public class AssignmentTwo {

    /**
     * Starts the scripted console simulation.
     *
     * @param args command-line arguments, which are not used
     */
    public static void main(String[] args) {
        if (args.length > 0 && "menu".equalsIgnoreCase(args[0])) {
            try (Scanner scanner = new Scanner(System.in)) {
                new ParkManagementMenu(scanner, System.out).run();
            }
            return;
        }

        System.out.println("==================================================");
        System.out.println(" PROG2004 Assessment 2 - Theme Park Backbone Demo");
        System.out.println("==================================================");

        // Part 1 - Modelling the park's people
        demonstratePartOne();

        // Part 2 - Modelling the park's attractions and capabilities
        demonstratePartTwo();

        // Part 3 - The waiting line
        demonstratePartThree();

        // Part 4 - The visit history
        demonstratePartFour();

        // Part 5 - Operating an attraction
        demonstratePartFive();

        // Part 6 - Managing the park
        demonstratePartSix();

        // Part 7 - Backing up and restoring the park
        boolean partSevenCompleted = demonstratePartSeven();

        // Part 8 - Running the park concurrently
        demonstratePartEight();

        // Extension - Integrated people and attraction management (CRUD)
        demonstrateManagementExtension();

        System.out.println("==================================================");
        System.out.println(completionMessage(partSevenCompleted));
        System.out.println(" Keyboard menu: java AssignmentTwo menu");
        System.out.println("==================================================");
    }

    /**
     * Reports whether every part completed or whether Part 7 was skipped.
     *
     * @param allPartsCompleted true when the backup demonstration completed
     * @return a user-readable completion summary
     */
    static String completionMessage(boolean allPartsCompleted) {
        return allPartsCompleted
                ? " Simulation complete: all eight parts demonstrated"
                : " Simulation finished: Part 7 was skipped; other parts completed";
    }

    private static void demonstratePartOne() {
        printSection("Part 1 - Modelling the park's people");

        Staff operator = new Staff("2001", "Alex", 31, "Ride Operator");
        Visitor visitorOne = new Visitor("3001", "Ben", 18);
        Visitor visitorTwo = new Visitor("3002", "Ava", 22, "Adult");
        Visitor visitorThree = new Visitor("3003", "Mia", 16, "Student");

        System.out.println("Created staff and visitors:");
        System.out.println("  " + operator);
        System.out.println("  " + visitorOne);
        System.out.println("  " + visitorTwo);
        System.out.println("  " + visitorThree);

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(visitorTwo);
        visitors.add(visitorThree);
        visitors.add(visitorOne);
        Collections.sort(visitors);

        System.out.println("Visitors ordered by age using Comparable:");
        displayVisitorList(visitors);

        Visitor duplicateIdentity = new Visitor("3001", "Ben's other record", 18, "VIP");
        System.out.println("Identity check: visitorOne.equals(duplicateIdentity) = "
                + visitorOne.equals(duplicateIdentity));
    }

    private static void demonstratePartTwo() {
        printSection("Part 2 - Modelling attractions and inspection");

        Staff operator = new Staff("2101", "Taylor", 29, "Senior Operator");
        Staff inspector = new Staff("2102", "Morgan", 40, "Safety Inspector");
        Ride ride = new Ride("101", "Thunder Run", 4);
        Show show = new Show("201", "Starlight Show", 20);
        Toilet toilet = new Toilet("501", "Central Toilet");

        System.out.println("Created attractions and facility:");
        System.out.println("  " + ride);
        System.out.println("  " + show);
        System.out.println("  " + toilet);

        ride.assignOperator(operator);
        show.assignOperator(operator);
        show.removeOperator();
        show.assignOperator(operator);

        ride.addVisitorToQueue(new Visitor("3101", "Zoe", 20, "Adult"));
        inspector.startInspection(ride);
        System.out.println("Ride closed during inspection? "
                + ride.isClosedForInspection());
        System.out.println("Attempting the ride while inspection is underway:");
        ride.runCycle();
        inspector.finishInspection(ride, "PASS");
        System.out.println("Ride closed after inspection? "
                + ride.isClosedForInspection());

        inspector.startInspection(toilet);
        System.out.println("Toilet closed during inspection? "
                + toilet.isClosedForInspection());
        inspector.finishInspection(toilet, "CLEAN");
        System.out.println("Toilet closed after inspection? "
                + toilet.isClosedForInspection());
        System.out.println("Show implements Inspectable? "
                + (show instanceof Inspectable));
    }

    private static void demonstratePartThree() {
        printSection("Part 3 - The waiting line");

        Staff operator = new Staff("2201", "Casey", 33, "Operator");
        Ride ride = new Ride("102", "Queue Demo Ride", 1);
        ride.assignOperator(operator);
        ride.addVisitorToQueue(new Visitor("3201", "Anna", 19, "Adult"));
        ride.addVisitorToQueue(new Visitor("3202", "Blake", 17, "Student"));
        ride.addVisitorToQueue(new Visitor("3203", "Chris", 25, "Adult"));

        ride.displayWaitingLine();
        Visitor next = ride.removeNextVisitor();
        System.out.println("Removed next visitor: " + next);
        ride.displayWaitingLine();
    }

    private static void demonstratePartFour() {
        printSection("Part 4 - The visit history");

        Ride ride = new Ride("103", "History Demo Ride", 3);
        Visitor avaAdult = new Visitor("3301", "Ava", 22, "Adult");
        Visitor benStudent = new Visitor("3302", "Ben", 18, "Student");
        Visitor avaStudent = new Visitor("3303", "Ava", 17, "Student");

        ride.recordVisitorInHistory(avaAdult);
        ride.recordVisitorInHistory(benStudent);
        ride.recordVisitorInHistory(avaStudent);
        ride.recordVisitorInHistory(avaAdult);

        System.out.println("History contains Ava Adult? "
                + ride.hasVisitorInHistory(avaAdult));
        System.out.println("History count: " + ride.getVisitHistorySize());
        ride.displayVisitHistory();
        ride.displayHistoryByAge();
        ride.displayHistoryByNameAndTicket();
    }

    private static void demonstratePartFive() {
        printSection("Part 5 - Operating an attraction");

        Staff operator = new Staff("2401", "Robin", 27, "Operator");
        Staff inspector = new Staff("2402", "Drew", 38, "Inspector");
        Ride ride = new Ride("104", "Cycle Demo Ride", 2);
        Show show = new Show("204", "Cycle Demo Show", 3);

        System.out.println("Cycles before operation: " + ride.getCyclesRun());
        System.out.println("Attempt without an operator:");
        ride.runCycle();

        ride.assignOperator(operator);
        ride.addVisitorToQueue(new Visitor("3401", "Eli", 18, "Adult"));
        ride.addVisitorToQueue(new Visitor("3402", "Faye", 20, "Adult"));
        ride.addVisitorToQueue(new Visitor("3403", "Gus", 22, "Adult"));

        System.out.println("First ride cycle:");
        ride.runCycle();
        ride.displayWaitingLine();
        ride.displayVisitHistory();

        System.out.println("Second ride cycle:");
        ride.runCycle();
        System.out.println("Ride cycles after successful cycles: " + ride.getCyclesRun());

        System.out.println("Attempt with an empty ride queue:");
        ride.runCycle();

        ride.addVisitorToQueue(new Visitor("3404", "Hana", 21, "Adult"));
        inspector.startInspection(ride);
        System.out.println("Attempt while the ride is closed for inspection:");
        ride.runCycle();
        inspector.finishInspection(ride, "PASS");
        System.out.println("Run after the ride reopens:");
        ride.runCycle();

        show.assignOperator(operator);
        System.out.println("Show cycle before empty-house run: " + show.getCyclesRun());
        show.runCycle();
        System.out.println("Show cycles after empty-house run: " + show.getCyclesRun());
    }

    private static void demonstratePartSix() {
        printSection("Part 6 - Managing the park");

        Staff operator = new Staff("2501", "Jamie", 30, "Operator");
        Visitor repeatVisitor = new Visitor("3501", "Kim", 24, "Adult");
        Visitor secondVisitor = new Visitor("3502", "Lee", 19, "Student");
        Park park = new Park("Park Management Demo");
        Ride ride = new Ride("301", "Sky Drop", 2);
        Show show = new Show("302", "Magic Hall", 2);

        park.registerAttraction(ride);
        park.registerAttraction(show);
        park.findAttraction("301");
        park.findAttraction("999");

        ride.assignOperator(operator);
        show.assignOperator(operator);
        ride.addVisitorToQueue(repeatVisitor);
        ride.addVisitorToQueue(secondVisitor);
        show.addVisitorToQueue(repeatVisitor);
        ride.runCycle();
        show.runCycle();

        park.displayAttractionReport();
        System.out.println("Kim attended both attractions, but distinct visitor count="
                + park.getDistinctVisitorCount() + ".");
    }

    private static boolean demonstratePartSeven() {
        printSection("Part 7 - Backing up and restoring the park");

        Staff operator = new Staff("2601", "Morgan", 34, "Operator");
        Staff inspector = new Staff("2602", "Riley", 35, "Safety Inspector");
        Visitor waitingVisitor = new Visitor("3601", "Nia", 21, "Adult");
        Visitor servedVisitor = new Visitor("3602", "Omar", 23, "Adult");
        Park original = new Park("Backup Demo Park");
        Ride ride = new Ride("401", "Loop Ride", 2);
        Show show = new Show("402", "Dance Show", 5);

        ride.assignOperator(operator);
        ride.addVisitorToQueue(waitingVisitor);
        ride.recordVisitorInHistory(servedVisitor);
        inspector.startInspection(ride);
        original.registerAttraction(ride);
        original.registerAttraction(show);

        // Part 7 uses project-relative files. If they cannot be created, report
        // the failure and leave the remaining demonstrations runnable.
        Path backupPath = Path.of("data", "park-backup.csv");
        ParkBackupService backupService = new ParkBackupService();
        boolean saved = backupService.savePark(original, backupPath);
        System.out.println("Save operation returned: " + saved);
        if (!saved) {
            System.out.println(
                    "Part 7 backup scenario stopped because its data file is unavailable.");
            return false;
        }

        Park restored = backupService.loadPark(backupPath);
        boolean stateMatches = restored != null
                && restored.getAttractionCount() == original.getAttractionCount()
                && restored.getTotalSeatsServed() == original.getTotalSeatsServed()
                && restored.getDistinctVisitorCount() == original.getDistinctVisitorCount()
                && restoredAttractionMatches(original.findAttraction("401"),
                        restored.findAttraction("401"))
                && restoredAttractionMatches(original.findAttraction("402"),
                        restored.findAttraction("402"));
        System.out.println("Restored state matches saved state? " + stateMatches);

        Path missingPath = Path.of("data", "missing-backup-folder",
                "missing-backup.csv");
        backupService.loadPark(missingPath);

        Path corruptPath = Path.of("data", "corrupt-backup.csv");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(corruptPath)) {
                writer.write("PARK|Corrupt Recovery Demo");
                writer.newLine();
                writer.write("ATTRACTION|RIDE|451|Valid Ride One|2|0");
                writer.newLine();
                writer.write("THIS|LINE|IS|MALFORMED");
                writer.newLine();
                writer.write("ATTRACTION|SHOW|452|Valid Show Two|3|0");
                writer.newLine();
            }
        } catch (IOException exception) {
            System.out.println("Part 7 corrupt-file scenario could not be prepared: "
                    + exception.getMessage());
            return false;
        }
        Park partiallyRestored = backupService.loadPark(corruptPath);
        boolean partialRecoverySucceeded = partiallyRestored != null
                && partiallyRestored.findAttraction("451") != null
                && partiallyRestored.findAttraction("452") != null;
        System.out.println("Corrupt-file recovery kept attractions 451 and 452? "
                + partialRecoverySucceeded);
        return stateMatches && partialRecoverySucceeded;
    }

    private static void demonstratePartEight() {
        printSection("Part 8 - Running the park concurrently");

        Staff operator = new Staff("2701", "Riley", 26, "Operator");
        Park park = new Park("Concurrent Demo Park");
        Ride ride = new Ride("801", "Fast Ride", 1);
        Show show = new Show("802", "Fast Show", 1);
        ride.assignOperator(operator);
        show.assignOperator(operator);

        for (int index = 1; index <= 4; index++) {
            ride.addVisitorToQueue(new Visitor("38" + (10 + index),
                    "Rider" + index, 18 + index, "Adult"));
            show.addVisitorToQueue(new Visitor("39" + (10 + index),
                    "Viewer" + index, 18 + index, "Adult"));
        }

        park.registerAttraction(ride);
        park.registerAttraction(show);
        int finalParkTotal = park.runConcurrentCycles(ride, 4, show, 4);
        System.out.println("Final park-wide total reported to main: " + finalParkTotal);
        park.displayAttractionReport();
    }

    private static void demonstrateManagementExtension() {
        printSection("Extension - Integrated management system and CRUD");

        ParkManagementSystem system =
                new ParkManagementSystem("Integrated Management Demo");
        Staff staff = new Staff("2801", "Sam", 29, "Ride Operator");
        Visitor visitor = new Visitor("3901", "Sky", 20, "Adult");
        Ride ride = new Ride("901", "CRUD Demonstration Ride", 2);

        System.out.println("Create: add a staff member, visitor and attraction.");
        system.addStaff(staff);
        system.addVisitor(visitor);
        system.addAttraction(ride);

        System.out.println("Read: query the newly entered people and attraction.");
        system.findPerson("2801");
        system.findPerson("3901");
        system.findAttraction("901");

        System.out.println("Update: change staff role, visitor ticket and ride details.");
        system.updateStaff("2801", "Sam Updated", 30, "Senior Operator");
        system.updateVisitor("3901", "Sky Updated", 21, "VIP");
        system.updateAttraction("901", "Updated CRUD Ride", 3);

        system.assignOperator("901", "2801");
        system.queueVisitor("901", "3901");
        system.runAttractionCycle("901");
        system.displaySystemReport();

        System.out.println("Delete protection: staff and queued visitors cannot be removed");
        System.out.println("while an attraction still references them.");
        system.deleteStaff("2801");
        system.deleteVisitor("3901");
    }

    private static boolean restoredAttractionMatches(Attraction original,
                                                     Attraction restored) {
        if (original == null || restored == null) {
            return false;
        }
        Staff originalOperator = original.getOperator();
        Staff restoredOperator = restored.getOperator();
        boolean operatorsMatch = originalOperator == null
                ? restoredOperator == null
                : restoredOperator != null
                && originalOperator.getId().equals(restoredOperator.getId())
                && originalOperator.getName().equals(restoredOperator.getName())
                && originalOperator.getAge() == restoredOperator.getAge()
                && originalOperator.getRole().equals(restoredOperator.getRole());
        boolean inspectionMatches = true;
        if (original instanceof Ride && restored instanceof Ride) {
            Ride originalRide = (Ride) original;
            Ride restoredRide = (Ride) restored;
            inspectionMatches = originalRide.isClosedForInspection()
                    == restoredRide.isClosedForInspection()
                    && originalRide.getLastInspectionResult()
                    .equals(restoredRide.getLastInspectionResult());
        }

        return original.getClass().equals(restored.getClass())
                && original.getId().equals(restored.getId())
                && original.getName().equals(restored.getName())
                && original.getBatchSize() == restored.getBatchSize()
                && original.getCyclesRun() == restored.getCyclesRun()
                && original.getWaitingLineSize() == restored.getWaitingLineSize()
                && visitorListsMatch(original.snapshotWaitingLine(),
                        restored.snapshotWaitingLine())
                && original.getVisitHistorySize() == restored.getVisitHistorySize()
                && visitorListsMatch(original.snapshotHistory(),
                        restored.snapshotHistory())
                && operatorsMatch
                && inspectionMatches;
    }

    private static boolean visitorListsMatch(List<Visitor> original,
                                             List<Visitor> restored) {
        if (original.size() != restored.size()) {
            return false;
        }
        for (int index = 0; index < original.size(); index++) {
            Visitor first = original.get(index);
            Visitor second = restored.get(index);
            if (!first.getId().equals(second.getId())
                    || !first.getName().equals(second.getName())
                    || first.getAge() != second.getAge()
                    || !first.getTicketType().equals(second.getTicketType())) {
                return false;
            }
        }
        return true;
    }

    private static void displayVisitorList(List<Visitor> visitors) {
        for (int index = 0; index < visitors.size(); index++) {
            System.out.println("  " + (index + 1) + ". " + visitors.get(index));
        }
    }

    private static void printSection(String title) {
        System.out.println();
        System.out.println("--------------------------------------------------");
        System.out.println(title);
        System.out.println("--------------------------------------------------");
    }
}
