import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Lightweight acceptance tests for the assignment project.
 *
 * <p>Run with assertions enabled after compiling the source files.</p>
 */
public class AssignmentTwoSelfTest {

    private static int checks;

    public static void main(String[] args) throws Exception {
        testPeopleAndOrdering();
        testQueueHistoryAndAttractionCycles();
        testInspectionContract();
        testParkManagement();
        testAttractionListUsesStableIdOrder();
        testBackupAndRestore();
        testManagementSystemCrud();
        testPersonListsUseStableIdOrder();
        testSystemBackupAndSharedReferences();
        testDamagedSystemBackupReRegistersPeople();
        testUnsupportedAttractionBackupFailure();
        testUnsupportedAttractionSavePreservesExistingBackup();
        testCorruptBackupRecovery();
        testConcurrentParkTotal();
        testConcurrentSameAttractionRequestsAreCombined();
        testConcurrentRunRejectsUnregisteredAttraction();
        testConcurrentTaskFailureIsReported();
        testCompletionMessageReflectsSkippedBackup();
        testMenuUsesVisiblePrompts();

        System.out.println("SELF-TEST PASSED: " + checks + " checks");
    }

    private static void testPeopleAndOrdering() {
        Visitor older = new Visitor("3002", "Ava", 22, "Adult");
        Visitor younger = new Visitor("3001", "Ben", 18, "Student");
        Visitor samePerson = new Visitor("3001", "Different Name", 99, "Adult");

        check(older.getAge() == 22, "visitor age is readable");
        check(younger.equals(samePerson), "visitor identity uses the numeric ID");
        check(younger.hashCode() == samePerson.hashCode(), "equal visitors share a hash code");

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(older);
        visitors.add(younger);
        Collections.sort(visitors);
        check(visitors.get(0).equals(younger), "visitors sort by age");
        check(younger.toString().contains("Ben"), "visitor printing includes all readable details");

        Visitor adultTicket = new Visitor("3003", "Sam", 20, "Adult");
        Visitor studentTicket = new Visitor("3004", "Sam", 20, "Student");
        List<Visitor> sameName = new ArrayList<>();
        sameName.add(studentTicket);
        sameName.add(adultTicket);
        Collections.sort(sameName, new VisitorNameTicketComparator());
        check(sameName.get(0).equals(adultTicket),
                "the separate comparator orders same-name visitors by ticket type");

        boolean pipeRejected = false;
        try {
            new Visitor("3005", "Bad|Name", 20, "Adult");
        } catch (IllegalArgumentException exception) {
            pipeRejected = true;
        }
        check(pipeRejected,
                "visitor text that would break the backup delimiter is rejected");
    }

    private static void testQueueHistoryAndAttractionCycles() {
        Staff operator = new Staff("2001", "Alex", 31, "Ride Operator");
        Visitor first = new Visitor("3101", "Zoe", 20, "Adult");
        Visitor second = new Visitor("3102", "Liam", 24, "Adult");
        Visitor third = new Visitor("3103", "Noah", 17, "Student");

        Ride ride = new Ride("101", "Thunder Run", 2);
        ride.addVisitorToQueue(first);
        ride.addVisitorToQueue(second);
        ride.addVisitorToQueue(third);

        check(!ride.runCycle(), "a ride refuses to run without an operator");
        ride.assignOperator(operator);
        check(ride.runCycle(), "a ride runs when it has an operator and visitors");
        check(ride.getWaitingLineSize() == 1, "a ride serves at most its batch size");
        check(ride.getVisitHistorySize() == 2, "served visitors move into history");
        check(ride.getCyclesRun() == 1, "a successful cycle is counted");

        check(ride.runCycle(), "a ride serves the remaining visitor");
        check(ride.getWaitingLineSize() == 0, "the FIFO queue is empty after service");
        check(ride.getVisitHistorySize() == 3, "history keeps every served visitation");
        check(!ride.runCycle(), "an empty ride refuses another cycle");

        Show show = new Show("201", "Starlight Show", 4);
        check(!show.runCycle(), "a show refuses to run without an operator");
        show.assignOperator(operator);
        check(show.runCycle(), "a show runs even when its audience is empty");
        check(show.getCyclesRun() == 1, "an empty show cycle is counted");

        show.addVisitorToQueue(first);
        show.addVisitorToQueue(first);
        check(show.runCycle(), "a show can serve multiple visits");
        check(show.getVisitHistorySize() == 2,
                "history permits the same visitor to appear more than once");
    }

    private static void testInspectionContract() {
        Staff inspector = new Staff("2002", "Morgan", 40, "Safety Inspector");
        Staff operator = new Staff("2003", "Avery", 28, "Ride Operator");
        Ride ride = new Ride("102", "Mini Coaster", 3);
        Toilet toilet = new Toilet("501", "Central Toilet");
        Show show = new Show("202", "Puppet Show", 5);

        ride.assignOperator(operator);
        inspector.startInspection(ride);
        check(ride.isClosedForInspection(), "ride closes while inspection is underway");
        check(!ride.runCycle(), "a closed ride refuses to run during inspection");
        inspector.finishInspection(ride, "PASS");
        check(!ride.isClosedForInspection(), "ride reopens after the inspection");
        check("PASS".equals(ride.getLastInspectionResult()),
                "ride records the inspection result");

        check(inspector.performInspection(toilet, "CLEAN"),
                "the same inspection contract works for a toilet");
        check("CLEAN".equals(toilet.getLastInspectionResult()),
                "toilet records the inspection result");

        Toilet blankResultToilet = new Toilet("502", "Blank Result Toilet");
        check(!inspector.performInspection(blankResultToilet, " "),
                "a blank inspection result is rejected");
        check(!blankResultToilet.isClosedForInspection(),
                "a rejected inspection does not leave a facility closed");

        check(!(show instanceof Inspectable),
                "shows do not implement the inspection contract");
    }

    private static void testParkManagement() {
        Staff operator = new Staff("2101", "Taylor", 29, "Operator");
        Staff inspector = new Staff("2102", "Jordan", 35, "Inspector");
        Visitor repeated = new Visitor("4101", "Sam", 25, "Adult");
        Visitor unique = new Visitor("4102", "Riley", 16, "Student");

        Ride ride = new Ride("301", "Sky Drop", 2);
        Show show = new Show("302", "Magic Hall", 2);
        Toilet toilet = new Toilet("601", "East Toilet");
        Park park = new Park("Sunshine Park");

        check(park.registerAttraction(ride), "park registers a ride");
        check(park.registerAttraction(show), "park registers a show");
        check(!park.registerAttraction(new Ride("301", "Duplicate", 1)),
                "park rejects duplicate attraction IDs");
        check(park.findAttraction("301") == ride, "park retrieves an attraction by ID");

        ride.assignOperator(operator);
        show.assignOperator(operator);
        ride.addVisitorToQueue(repeated);
        ride.addVisitorToQueue(unique);
        show.addVisitorToQueue(repeated);
        ride.runCycle();
        show.runCycle();

        check(park.getSeatCount(ride) == 2, "park reports seats served per attraction");
        check(park.getTotalSeatsServed() == 3, "park reports total seats across attractions");
        check(park.getDistinctVisitorCount() == 2,
                "park counts a multi-attraction visitor only once");
        check(park.getSeatCount(new Ride("999", "Unregistered", 1)) == 0,
                "park reports zero seats for an unregistered attraction");

        inspector.performInspection(toilet, "PASS");
        check(toilet.getName().equals("East Toilet"), "toilet remains an independent facility");
    }

    private static void testAttractionListUsesStableIdOrder() throws Exception {
        Park park = new Park("Ordered Park");
        park.registerAttraction(new Ride("012", "Third", 1));
        park.registerAttraction(new Ride("000", "First", 1));
        park.registerAttraction(new Ride("002", "Second", 1));

        List<String> ids = new ArrayList<>();
        for (Attraction attraction : park.getAttractions()) {
            ids.add(attraction.getId());
        }

        List<String> expected = new ArrayList<>();
        expected.add("000");
        expected.add("002");
        expected.add("012");
        check(ids.equals(expected),
                "attraction lists use a stable numeric ID order");

        PrintStream originalOutput = System.out;
        ByteArrayOutputStream reportBytes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(reportBytes, true, "UTF-8"));
        try {
            park.displayAttractionReport();
        } finally {
            System.setOut(originalOutput);
        }
        String report = reportBytes.toString("UTF-8");
        int first = report.indexOf("ID=000");
        int second = report.indexOf("ID=002");
        int third = report.indexOf("ID=012");
        check(first >= 0 && first < second && second < third,
                "attraction reports use a stable numeric ID order");
    }

    private static void testBackupAndRestore() throws Exception {
        Staff operator = new Staff("2201", "Casey", 33, "Operator");
        Visitor waiting = new Visitor("4201", "Ari", 19, "Adult");
        Visitor served = new Visitor("4202", "Jamie", 20, "Adult");
        Park park = new Park("Backup Park");
        Ride ride = new Ride("401", "Loop Ride", 1);
        Show show = new Show("402", "Dance Show", 2);

        ride.assignOperator(operator);
        ride.addVisitorToQueue(waiting);
        ride.recordVisitorInHistory(served);
        ride.restoreCyclesRun(2);
        Staff inspector = new Staff("2202", "Drew", 36, "Inspector");
        inspector.startInspection(ride);
        inspector.finishInspection(ride, "PASS");
        inspector.startInspection(ride);
        park.registerAttraction(ride);
        park.registerAttraction(show);

        Path file = Path.of("data", "self-test-park-backup.csv");
        ParkBackupService backup = new ParkBackupService();
        check(backup.savePark(park, file), "park backup succeeds");

        Park restored = backup.loadPark(file);
        Attraction restoredRide = restored.findAttraction("401");
        check(restoredRide instanceof Ride, "backup restores the attraction type");
        check(restoredRide.getWaitingLineSize() == 1, "backup restores the waiting queue");
        check(restoredRide.getVisitHistorySize() == 1, "backup restores visit history");
        check(restoredRide.getCyclesRun() == 2, "backup restores cycle count");
        check(restoredRide.getOperator() != null, "backup restores the operator");
        Staff restoredOperator = restoredRide.getOperator();
        check("2201".equals(restoredOperator.getId())
                        && "Casey".equals(restoredOperator.getName())
                        && restoredOperator.getAge() == 33
                        && "Operator".equals(restoredOperator.getRole()),
                "backup restores complete operator details");
        Visitor restoredWaiting = restoredRide.snapshotWaitingLine().get(0);
        check("4201".equals(restoredWaiting.getId())
                        && "Ari".equals(restoredWaiting.getName())
                        && restoredWaiting.getAge() == 19
                        && "Adult".equals(restoredWaiting.getTicketType()),
                "backup restores complete queued-visitor details");
        Visitor restoredServed = restoredRide.snapshotHistory().get(0);
        check("4202".equals(restoredServed.getId())
                        && "Jamie".equals(restoredServed.getName())
                        && restoredServed.getAge() == 20
                        && "Adult".equals(restoredServed.getTicketType()),
                "backup restores complete history details");
        Ride restoredAsRide = (Ride) restoredRide;
        check(restoredAsRide.isClosedForInspection(),
                "backup restores an in-progress ride inspection");
        check("PASS".equals(restoredAsRide.getLastInspectionResult()),
                "backup restores the last completed inspection result");
    }

    private static void testCorruptBackupRecovery() throws Exception {
        Path file = Path.of("data", "self-test-corrupt-backup.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("ATTRACTION|RIDE|701|Valid Ride|2|0");
            writer.newLine();
            writer.write("THIS|IS|A|MALFORMED|LINE");
            writer.newLine();
            writer.write("ATTRACTION|SHOW|702|Valid Show|3|0");
            writer.newLine();
        }

        ParkBackupService backup = new ParkBackupService();
        Park restored = backup.loadPark(file);
        check(restored.findAttraction("701") != null,
                "restore keeps valid records before a malformed line");
        check(restored.findAttraction("702") != null,
                "restore continues after a malformed line");

        Path missing = Path.of("data", "missing-self-test-folder",
                "missing-backup.csv");
        check(backup.loadPark(missing) == null,
                "a missing file fails gracefully without crashing");
    }

    private static void testManagementSystemCrud() {
        ParkManagementSystem system =
                new ParkManagementSystem("CRUD Test Park");
        Staff staff = new Staff("5201", "Alex", 30, "Operator");
        Visitor visitor = new Visitor("5301", "Mia", 20, "Adult");
        Ride ride = new Ride("5401", "CRUD Ride", 2);

        check(system.addStaff(staff), "system adds a new staff member");
        check(system.addVisitor(visitor), "system adds a new visitor");
        check(!system.addStaff(new Staff("5201", "Duplicate", 25, "Operator")),
                "system rejects duplicate person IDs across staff and visitors");
        check(system.findPerson("5301") == visitor, "system queries a person by ID");

        check(system.updateStaff("5201", "Alex Updated", 31, "Senior Operator"),
                "system updates staff details");
        check(system.getPeople().findStaff("5201") == staff,
                "staff update preserves the registered object identity");
        check("Senior Operator".equals(staff.getRole()),
                "staff update changes the role");

        check(system.updateVisitor("5301", "Mia Updated", 21, "VIP"),
                "system updates visitor details");
        check("VIP".equals(visitor.getTicketType()),
                "visitor update changes the ticket type");

        check(system.addAttraction(ride), "system adds an attraction");
        check(system.updateAttraction("5401", "Updated Ride", 4),
                "system updates attraction details");
        check("Updated Ride".equals(ride.getName()) && ride.getBatchSize() == 4,
                "attraction update preserves identity and changes details");
        check(system.findAttraction("5401") == ride, "system queries an attraction by ID");

        system.assignOperator("5401", "5201");
        check(ride.getOperator() == staff,
                "operator assignment uses the registered staff object");
        check(!system.deleteStaff("5201"),
                "system refuses to delete staff still assigned to an attraction");
        system.removeOperator("5401");
        check(system.deleteStaff("5201"), "system deletes unassigned staff");

        system.queueVisitor("5401", "5301");
        check(ride.snapshotWaitingLine().get(0) == visitor,
                "queue operation uses the registered visitor object");
        check(!system.deleteVisitor("5301"),
                "system refuses to delete a visitor referenced by a queue");

        check(system.deleteAttraction("5401"), "system deletes an attraction");
        check(system.deleteVisitor("5301"),
                "system deletes a visitor after dependent attraction data is removed");
    }

    private static void testPersonListsUseStableIdOrder() {
        PersonRegistry registry = new PersonRegistry();
        registry.addVisitor(new Visitor("012", "Third", 20, "Adult"));
        registry.addStaff(new Staff("000", "First", 30, "Operator"));
        registry.addVisitor(new Visitor("002", "Second", 21, "Student"));

        List<String> ids = new ArrayList<>();
        for (Person person : registry.getAllPeople()) {
            ids.add(person.getId());
        }

        List<String> expected = new ArrayList<>();
        expected.add("000");
        expected.add("002");
        expected.add("012");
        check(ids.equals(expected),
                "person lists use a stable numeric ID order");
    }

    private static void testSystemBackupAndSharedReferences() throws Exception {
        ParkManagementSystem system =
                new ParkManagementSystem("System Backup Park");
        Staff operator = new Staff("5501", "Casey", 32, "Operator");
        Visitor visitor = new Visitor("5601", "Noah", 19, "Student");
        Ride ride = new Ride("5701", "Backup Ride", 2);
        system.addStaff(operator);
        system.addVisitor(visitor);
        system.addAttraction(ride);
        system.assignOperator("5701", "5501");
        system.queueVisitor("5701", "5601");

        Path file = Path.of("data", "self-test-system-backup.csv");
        ParkBackupService backup = new ParkBackupService();
        check(backup.saveSystem(system, file), "complete system backup succeeds");

        ParkManagementSystem restored = backup.loadSystem(file);
        check(restored != null, "complete system restore succeeds");
        Staff restoredOperator = restored.getPeople().findStaff("5501");
        Visitor restoredVisitor = restored.getPeople().findVisitor("5601");
        Attraction restoredRide = restored.getPark().findAttraction("5701");
        check(restoredOperator != null && restoredVisitor != null,
                "system backup restores registered people");
        check(restoredRide.getOperator() == restoredOperator,
                "restored attraction references the registered staff object");
        check(restoredRide.snapshotWaitingLine().get(0) == restoredVisitor,
                "restored queue references the registered visitor object");

        restored.updateStaff("5501", "Casey Updated", 33, "Senior Operator");
        check("Senior Operator".equals(restoredRide.getOperator().getRole()),
                "updating restored staff also updates the attraction operator");
        restored.updateVisitor("5601", "Noah Updated", 20, "Adult");
        check("Noah Updated".equals(
                restoredRide.snapshotWaitingLine().get(0).getName()),
                "updating restored visitor also updates the queued visitor");
    }

    private static void testDamagedSystemBackupReRegistersPeople() throws Exception {
        ParkManagementSystem system =
                new ParkManagementSystem("Damaged Backup Park");
        Staff operator = new Staff("5502", "Dana", 34, "Operator");
        Visitor visitor = new Visitor("5602", "Alex", 20, "Adult");
        Ride ride = new Ride("5702", "Damaged Backup Ride", 2);
        system.addStaff(operator);
        system.addVisitor(visitor);
        system.addAttraction(ride);
        system.assignOperator("5702", "5502");
        system.queueVisitor("5702", "5602");

        Path complete = Path.of("data", "self-test-complete-system.csv");
        Path damaged = Path.of("data", "self-test-damaged-system.csv");
        ParkBackupService backup = new ParkBackupService();
        check(backup.saveSystem(system, complete),
                "complete system backup is created for damage test");

        try (BufferedReader reader = Files.newBufferedReader(complete);
             BufferedWriter writer = Files.newBufferedWriter(damaged)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("PERSON|")) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        }

        ParkManagementSystem restored = backup.loadSystem(damaged);
        check(restored != null
                        && restored.getPeople().findStaff("5502") != null,
                "restore re-registers an operator from a surviving operator record");
        check(restored != null
                        && restored.getPeople().findVisitor("5602") != null,
                "restore re-registers a visitor from a surviving queue record");
    }

    private static void testUnsupportedAttractionBackupFailure() {
        Park park = new Park("Unsupported Attraction Park");
        UnsupportedAttraction attraction = new UnsupportedAttraction();
        park.registerAttraction(attraction);

        boolean saved;
        try {
            saved = new ParkBackupService().savePark(
                    park, Path.of("data", "self-test-unsupported.csv"));
        } catch (RuntimeException exception) {
            saved = false;
        }
        check(!saved, "an unsupported attraction type returns backup failure");
    }

    private static void testUnsupportedAttractionSavePreservesExistingBackup()
            throws Exception {
        Path file = Path.of("data", "self-test-preserve-backup.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("existing backup");
            writer.newLine();
        }

        Park park = new Park("Unsupported Attraction Park");
        park.registerAttraction(new UnsupportedAttraction());
        boolean saved = new ParkBackupService().savePark(park, file);

        String firstLine;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            firstLine = reader.readLine();
        }
        check(!saved && "existing backup".equals(firstLine),
                "a failed unsupported save preserves the existing backup");
    }

    private static void testConcurrentParkTotal() {
        Staff operator = new Staff("2301", "Robin", 27, "Operator");
        Park park = new Park("Concurrent Park");
        Ride ride = new Ride("801", "Fast Ride", 1);
        Show show = new Show("802", "Fast Show", 1);
        ride.assignOperator(operator);
        show.assignOperator(operator);

        for (int i = 0; i < 4; i++) {
            ride.addVisitorToQueue(new Visitor("43" + (10 + i), "Rider" + i, 20, "Adult"));
            show.addVisitorToQueue(new Visitor("44" + (10 + i), "Viewer" + i, 21, "Adult"));
        }

        park.registerAttraction(ride);
        park.registerAttraction(show);
        int finalTotal = park.runConcurrentCycles(ride, 4, show, 4);

        check(finalTotal == 8, "concurrent updates produce the correct park-wide total");
        check(park.getSeatCount(ride) == 4, "ride completes its requested concurrent cycles");
        check(park.getSeatCount(show) == 4, "show completes its requested concurrent cycles");
    }

    private static void testConcurrentSameAttractionRequestsAreCombined() {
        Staff operator = new Staff("2302", "Morgan", 30, "Operator");
        Park park = new Park("Repeated Attraction Park");
        Ride ride = new Ride("803", "Repeated Ride", 1);
        ride.assignOperator(operator);
        ride.addVisitorToQueue(new Visitor("4510", "First", 20, "Adult"));
        ride.addVisitorToQueue(new Visitor("4511", "Second", 21, "Adult"));
        park.registerAttraction(ride);

        int total = park.runConcurrentCycles(ride, 1, ride, 1);
        check(total == 2,
                "two requests for the same attraction are both combined into the total");
        check(ride.getVisitHistorySize() == 2,
                "two requests for the same attraction both serve visitors");
    }

    private static void testConcurrentRunRejectsUnregisteredAttraction() {
        Staff operator = new Staff("2303", "Jamie", 31, "Operator");
        Park park = new Park("Registration Check Park");
        Ride unregistered = new Ride("804", "Unregistered Ride", 1);
        unregistered.assignOperator(operator);
        unregistered.addVisitorToQueue(new Visitor(
                "4512", "Unregistered Visitor", 22, "Adult"));

        boolean rejected = false;
        try {
            park.runConcurrentCycles(unregistered, 1, null, 0);
        } catch (IllegalArgumentException exception) {
            rejected = exception.getMessage().contains("not registered");
        }

        check(rejected && unregistered.getVisitHistorySize() == 0,
                "concurrent run rejects an unregistered attraction before serving");
    }

    private static void testConcurrentTaskFailureIsReported() {
        Park park = new Park("Failure Test Park");
        FailingAttraction failing = new FailingAttraction();
        park.registerAttraction(failing);

        boolean failureReported = false;
        try {
            park.runConcurrentCycles(failing, 1, failing, 1);
        } catch (IllegalStateException exception) {
            failureReported = exception.getMessage().contains("did not complete");
        }

        check(failureReported,
                "a failed concurrent task is reported instead of returning a partial total");
    }

    private static void testCompletionMessageReflectsSkippedBackup() {
        check(AssignmentTwo.completionMessage(true)
                        .contains("all eight parts demonstrated"),
                "a complete demonstration reports all eight parts");
        check(AssignmentTwo.completionMessage(false)
                        .contains("Part 7 was skipped"),
                "a skipped backup demonstration does not claim all parts completed");
    }

    private static void testMenuUsesVisiblePrompts() throws Exception {
        String input = "0\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(
                input.getBytes("UTF-8")));
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(captured, true, "UTF-8");

        new ParkManagementMenu(scanner, output).run();
        String menuOutput = captured.toString("UTF-8");
        check(menuOutput.contains("Select an option:"),
                "keyboard menu prints a visible input prompt");
        check(menuOutput.contains("Theme park management system closed."),
                "keyboard menu exits cleanly on option zero");

        ParkManagementSystem system =
                new ParkManagementSystem("Menu CRUD Test");
        String addStaffInput = "2\n5901\nMenu Staff\n28\nOperator\n0\n";
        Scanner addScanner = new Scanner(new ByteArrayInputStream(
                addStaffInput.getBytes("UTF-8")));
        ByteArrayOutputStream addCaptured = new ByteArrayOutputStream();
        PrintStream addOutput =
                new PrintStream(addCaptured, true, "UTF-8");
        new ParkManagementMenu(addScanner, addOutput, system).run();

        check(system.getPeople().findStaff("5901") != null,
                "keyboard menu routes new staff through the management system");
        check(addCaptured.toString("UTF-8")
                        .contains("Enter a numeric staff ID:"),
                "staff entry prints each keyboard instruction with println");

        String updateInput =
                "5\nSTAFF\n5901\nMenu Staff Updated\n29\nSenior Operator\n0\n";
        Scanner updateScanner = new Scanner(new ByteArrayInputStream(
                updateInput.getBytes("UTF-8")));
        new ParkManagementMenu(updateScanner, new PrintStream(
                new ByteArrayOutputStream(), true, "UTF-8"), system).run();
        check("Senior Operator".equals(
                system.getPeople().findStaff("5901").getRole()),
                "combined keyboard menu updates staff through CRUD");

        String deleteInput = "6\nSTAFF\n5901\n0\n";
        Scanner deleteScanner = new Scanner(new ByteArrayInputStream(
                deleteInput.getBytes("UTF-8")));
        new ParkManagementMenu(deleteScanner, new PrintStream(
                new ByteArrayOutputStream(), true, "UTF-8"), system).run();
        check(system.getPeople().findStaff("5901") == null,
                "combined keyboard menu deletes staff through CRUD");
    }

    private static void check(boolean condition, String description) {
        checks++;
        if (!condition) {
            throw new AssertionError("FAILED: " + description);
        }
        System.out.println("PASS: " + description);
    }

    private static class FailingAttraction extends Attraction {

        private FailingAttraction() {
            super("991", "Failing Attraction", 1);
        }

        @Override
        protected boolean canRunCycle() {
            return true;
        }

        @Override
        protected String getRefusalReason() {
            return "test failure";
        }

        @Override
        protected String getKindLabel() {
            return "Test Attraction";
        }

        @Override
        public synchronized boolean runCycle() {
            throw new IllegalStateException("forced test failure");
        }
    }

    private static class UnsupportedAttraction extends Attraction {

        private UnsupportedAttraction() {
            super("992", "Unsupported Attraction", 1);
        }

        @Override
        protected boolean canRunCycle() {
            return true;
        }

        @Override
        protected String getRefusalReason() {
            return "unsupported";
        }

        @Override
        protected String getKindLabel() {
            return "Unsupported Attraction";
        }
    }
}
