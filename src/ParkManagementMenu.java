import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Provides a keyboard-driven menu over the ParkManagementSystem API.
 *
 * <p>Every prompt uses println so the user always sees a complete instruction
 * before keyboard input is requested. All user-facing text is English so the
 * console remains readable regardless of the host terminal's default code page.</p>
 */
public class ParkManagementMenu {

    private final Scanner scanner;
    private final PrintStream output;
    private final ParkBackupService backupService;
    private ParkManagementSystem system;

    /**
     * Creates a menu for an empty management system.
     *
     * @param scanner the keyboard input source
     * @param output the user-facing prompt destination
     */
    public ParkManagementMenu(Scanner scanner, PrintStream output) {
        this(scanner, output, new ParkManagementSystem("Interactive Theme Park"));
    }

    /**
     * Creates a menu for an existing management system.
     *
     * @param scanner the keyboard input source
     * @param output the user-facing prompt destination
     * @param system the management system to operate
     */
    public ParkManagementMenu(Scanner scanner, PrintStream output,
                              ParkManagementSystem system) {
        if (scanner == null || output == null || system == null) {
            throw new IllegalArgumentException(
                    "Scanner, output and management system are required.");
        }
        this.scanner = scanner;
        this.output = output;
        this.system = system;
        this.backupService = new ParkBackupService();
    }

    /**
     * Runs the menu until the user selects exit or keyboard input ends.
     */
    public void run() {
        output.println("Theme Park Management System");
        output.println("Manage people, attractions, operations, and backups.");

        boolean running = true;
        while (running) {
            displayMenu();
            try {
                int choice = readInt("Select an option:");
                running = executeChoice(choice);
            } catch (InputEndedException exception) {
                output.println("Keyboard input ended. Exiting the system.");
                running = false;
            } catch (IllegalArgumentException exception) {
                output.println("Operation failed: " + exception.getMessage());
            }
        }
        output.println("Theme park management system closed.");
    }

    /**
     * Dispatches one validated menu selection to its focused handler.
     *
     * @param choice the selected menu number
     * @return false only when the user requested exit
     */
    private boolean executeChoice(int choice) {
        switch (choice) {
            case 0:
                return false;
            case 1:
                system.displaySystemReport();
                return true;
            case 2:
                addStaff();
                return true;
            case 3:
                addVisitor();
                return true;
            case 4:
                findPerson();
                return true;
            case 5:
                updatePerson();
                return true;
            case 6:
                deletePerson();
                return true;
            case 7:
                addAttraction();
                return true;
            case 8:
                listAttractions();
                return true;
            case 9:
                findAttraction();
                return true;
            case 10:
                updateAttraction();
                return true;
            case 11:
                deleteAttraction();
                return true;
            case 12:
                manageOperator();
                return true;
            case 13:
                queueVisitor();
                return true;
            case 14:
                runCycle();
                return true;
            case 15:
                saveSystem();
                return true;
            case 16:
                loadSystem();
                return true;
            default:
                output.println("Invalid option. Enter a number from 0 to 16.");
                return true;
        }
    }

    private void displayMenu() {
        output.println();
        output.println("========== Main Menu ==========");
        output.println(" 1. View system and people");
        output.println(" 2. Add staff member");
        output.println(" 3. Add visitor");
        output.println(" 4. Find person by ID");
        output.println(" 5. Update staff member or visitor");
        output.println(" 6. Delete staff member or visitor");
        output.println(" 7. Add attraction");
        output.println(" 8. List attractions");
        output.println(" 9. Find attraction by ID");
        output.println("10. Update attraction");
        output.println("11. Delete attraction");
        output.println("12. Assign or remove attraction operator");
        output.println("13. Queue visitor");
        output.println("14. Run one attraction cycle");
        output.println("15. Save complete system");
        output.println("16. Restore complete system");
        output.println(" 0. Exit");
        output.println("===============================");
    }

    /** Handles option 2: collects and registers a staff member. */
    private void addStaff() {
        output.println("--- Add Staff Member ---");
        String id = readLine("Enter a numeric staff ID:");
        String name = readLine("Enter the staff member's name:");
        int age = readInt("Enter the staff member's age:");
        String role = readLine("Enter the role (for example, Ride Operator):");
        system.addStaff(new Staff(id, name, age, role));
    }

    /** Handles option 3: collects and registers a visitor. */
    private void addVisitor() {
        output.println("--- Add Visitor ---");
        String id = readLine("Enter a numeric visitor ID:");
        String name = readLine("Enter the visitor's name:");
        int age = readInt("Enter the visitor's age:");
        String ticket = readLine("Enter the ticket type (for example, Adult or Student):");
        system.addVisitor(new Visitor(id, name, age, ticket));
    }

    /** Handles option 4: displays a person selected by ID. */
    private void findPerson() {
        output.println("--- Find Person ---");
        String id = readLine("Enter the person ID:");
        system.findPerson(id);
    }

    /** Handles option 5: updates a staff member or visitor in place. */
    private void updatePerson() {
        output.println("--- Update Person ---");
        String type = readLine("Enter the person type, STAFF or VISITOR:");
        String id = readLine("Enter the person ID:");
        String name = readLine("Enter the new name:");
        int age = readInt("Enter the new age:");
        if ("STAFF".equalsIgnoreCase(type)) {
            String role = readLine("Enter the new role:");
            system.updateStaff(id, name, age, role);
        } else if ("VISITOR".equalsIgnoreCase(type)) {
            String ticket = readLine("Enter the new ticket type:");
            system.updateVisitor(id, name, age, ticket);
        } else {
            output.println("Update failed: the person type must be STAFF or VISITOR.");
        }
    }

    /** Handles option 6: deletes a staff member or visitor after reference checks. */
    private void deletePerson() {
        output.println("--- Delete Person ---");
        String type = readLine("Enter the person type, STAFF or VISITOR:");
        String id = readLine("Enter the person ID to delete:");
        if ("STAFF".equalsIgnoreCase(type)) {
            system.deleteStaff(id);
        } else if ("VISITOR".equalsIgnoreCase(type)) {
            system.deleteVisitor(id);
        } else {
            output.println("Delete failed: the person type must be STAFF or VISITOR.");
        }
    }

    /** Handles option 7: creates and registers a ride or show. */
    private void addAttraction() {
        output.println("--- Add Attraction ---");
        String type = readLine("Enter the attraction type, RIDE or SHOW:");
        String id = readLine("Enter a numeric attraction ID:");
        String name = readLine("Enter the attraction name:");
        int batchSize = readInt("Enter the maximum visitors served per cycle:");

        Attraction attraction;
        if ("RIDE".equalsIgnoreCase(type)) {
            attraction = new Ride(id, name, batchSize);
        } else if ("SHOW".equalsIgnoreCase(type)) {
            attraction = new Show(id, name, batchSize);
        } else {
            output.println("Add attraction failed: the type must be RIDE or SHOW.");
            return;
        }
        system.addAttraction(attraction);
    }

    /** Handles option 8: lists registered attractions in stable ID order. */
    private void listAttractions() {
        output.println("--- Attractions ---");
        List<Attraction> attractions = system.getPark().getAttractions();
        if (attractions.isEmpty()) {
            output.println("No attractions are registered.");
            return;
        }
        for (Attraction attraction : attractions) {
            output.println(attraction);
        }
    }

    /** Handles option 9: displays an attraction selected by ID. */
    private void findAttraction() {
        output.println("--- Find Attraction ---");
        String id = readLine("Enter the attraction ID:");
        system.findAttraction(id);
    }

    /** Handles option 10: updates an attraction's name and batch size. */
    private void updateAttraction() {
        output.println("--- Update Attraction ---");
        String id = readLine("Enter the attraction ID:");
        String name = readLine("Enter the new attraction name:");
        int batchSize = readInt("Enter the new batch size:");
        system.updateAttraction(id, name, batchSize);
    }

    /** Handles option 11: removes an attraction from the park. */
    private void deleteAttraction() {
        output.println("--- Delete Attraction ---");
        String id = readLine("Enter the attraction ID to delete:");
        system.deleteAttraction(id);
    }

    /** Handles option 12: assigns or removes an attraction operator. */
    private void manageOperator() {
        output.println("--- Manage Attraction Operator ---");
        String action = readLine("Enter ASSIGN or REMOVE:");
        String attractionId = readLine("Enter the attraction ID:");
        if ("ASSIGN".equalsIgnoreCase(action)) {
            String staffId = readLine("Enter the staff ID:");
            system.assignOperator(attractionId, staffId);
        } else if ("REMOVE".equalsIgnoreCase(action)) {
            system.removeOperator(attractionId);
        } else {
            output.println("Operation failed: enter ASSIGN or REMOVE.");
        }
    }

    /** Handles option 13: adds a registered visitor to an attraction queue. */
    private void queueVisitor() {
        output.println("--- Queue Visitor ---");
        String attractionId = readLine("Enter the attraction ID:");
        String visitorId = readLine("Enter the visitor ID:");
        system.queueVisitor(attractionId, visitorId);
    }

    /** Handles option 14: runs one cycle for a registered attraction. */
    private void runCycle() {
        output.println("--- Run Attraction Cycle ---");
        String attractionId = readLine("Enter the attraction ID:");
        system.runAttractionCycle(attractionId);
    }

    /** Handles option 15: saves the complete management system. */
    private void saveSystem() {
        output.println("--- Save Complete System ---");
        String pathText = readLine(
                "Enter a save path, or press Enter for data/system-backup.csv:");
        Path path = pathText.isEmpty()
                ? Path.of("data", "system-backup.csv")
                : Path.of(pathText);
        backupService.saveSystem(system, path);
    }

    /** Handles option 16: restores a complete system without losing the current one on failure. */
    private void loadSystem() {
        output.println("--- Restore Complete System ---");
        String pathText = readLine(
                "Enter a backup path, or press Enter for data/system-backup.csv:");
        Path path = pathText.isEmpty()
                ? Path.of("data", "system-backup.csv")
                : Path.of(pathText);
        ParkManagementSystem restored = backupService.loadSystem(path);
        if (restored == null) {
            output.println("Restore failed. The current system was kept.");
            return;
        }
        system = restored;
        output.println("Restore succeeded. The restored system is now active.");
    }

    private String readLine(String prompt) {
        output.println(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputEndedException();
        }
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException exception) {
                output.println("Invalid input: enter a complete integer.");
            }
        }
    }

    private static class InputEndedException extends NoSuchElementException {
        private static final long serialVersionUID = 1L;
    }
}
