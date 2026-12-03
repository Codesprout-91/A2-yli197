import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Holds the shared queue, visit history, operator and cycle behavior for attractions.
 */
public abstract class Attraction {

    private final String id;
    private String name;
    private int batchSize;
    private final Deque<Visitor> waitingLine;
    private final List<Visitor> visitHistory;
    private Staff operator;
    private int cyclesRun;
    private int lastCycleServedCount;

    /**
     * Creates an attraction with shared state ready for use.
     *
     * @param id a digits-only identifier
     * @param name the attraction name
     * @param batchSize the maximum visitors served in one cycle
     */
    protected Attraction(String id, String name, int batchSize) {
        this.id = InputValidator.requireNumericId(id, "Attraction ID");
        this.name = InputValidator.requireText(name, "Attraction name");
        this.batchSize = InputValidator.requirePositive(batchSize, "Batch size");
        this.waitingLine = new ArrayDeque<>();
        this.visitHistory = new ArrayList<>();
    }

    /**
     * Returns the attraction identifier.
     *
     * @return the numeric identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the attraction name.
     *
     * @return the current name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the maximum visitors served in one cycle.
     *
     * @return the batch size
     */
    public int getBatchSize() {
        return batchSize;
    }

    /**
     * Updates the attraction name and per-cycle batch size.
     *
     * @param newName the new attraction name
     * @param newBatchSize the new batch size
     */
    public synchronized void updateDetails(String newName, int newBatchSize) {
        String validatedName = InputValidator.requireText(newName, "Attraction name");
        int validatedBatchSize =
                InputValidator.requirePositive(newBatchSize, "Batch size");
        name = validatedName;
        batchSize = validatedBatchSize;
        System.out.println("Attraction updated: " + this);
    }

    /**
     * Returns the current operator.
     *
     * @return the assigned staff member, or null
     */
    public synchronized Staff getOperator() {
        return operator;
    }

    /**
     * Returns the number of completed operating cycles.
     *
     * @return the cycle count
     */
    public synchronized int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Returns the visitor count from the most recent successful cycle.
     *
     * @return the last served count
     */
    public synchronized int getLastCycleServedCount() {
        return lastCycleServedCount;
    }

    /**
     * Returns the number of visitors currently waiting.
     *
     * @return the waiting-line size
     */
    public synchronized int getWaitingLineSize() {
        return waitingLine.size();
    }

    /**
     * Returns the number of recorded visitations.
     *
     * @return the visit-history size
     */
    public synchronized int getVisitHistorySize() {
        return visitHistory.size();
    }

    /**
     * Assigns the member of staff responsible for operating this attraction.
     *
     * @param staff the operator
     */
    public synchronized void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("Operator assignment failed for " + name
                    + ": staff cannot be null.");
            return;
        }
        operator = staff;
        System.out.println("Operator assigned: " + staff.getName() + " now operates " + name + ".");
    }

    /**
     * Removes the current operator.
     */
    public synchronized void removeOperator() {
        if (operator == null) {
            System.out.println("No operator to remove from " + name + ".");
            return;
        }
        String oldOperator = operator.getName();
        operator = null;
        System.out.println("Operator removed: " + oldOperator + " no longer operates " + name + ".");
    }

    /**
     * Adds a visitor to the back of the FIFO waiting line.
     *
     * @param visitor the visitor joining the line
     */
    public synchronized void addVisitorToQueue(Visitor visitor) {
        if (visitor == null) {
            System.out.println("Queue add failed for " + name + ": visitor cannot be null.");
            return;
        }
        waitingLine.addLast(visitor);
        System.out.println("Queue: " + visitor.getName() + " joined " + name
                + " at position " + waitingLine.size() + ".");
    }

    /**
     * Removes the visitor at the front of the waiting line.
     *
     * @return the next visitor, or null when the line is empty
     */
    public synchronized Visitor removeNextVisitor() {
        if (waitingLine.isEmpty()) {
            System.out.println("Queue: " + name + " has no visitor to serve.");
            return null;
        }
        Visitor next = waitingLine.removeFirst();
        System.out.println("Queue: " + next.getName() + " left the front of " + name + ".");
        return next;
    }

    /**
     * Displays the waiting line from front to back.
     */
    public synchronized void displayWaitingLine() {
        System.out.println("Waiting line for " + name + " (" + waitingLine.size() + "):");
        displayVisitors(new ArrayList<>(waitingLine));
    }

    /**
     * Records one visitation in the history. The same visitor may appear repeatedly.
     *
     * @param visitor the served visitor
     */
    public synchronized void recordVisitorInHistory(Visitor visitor) {
        if (visitor == null) {
            System.out.println("History add failed for " + name + ": visitor cannot be null.");
            return;
        }
        visitHistory.add(visitor);
        System.out.println("History: " + visitor.getName() + " was recorded at " + name + ".");
    }

    /**
     * Checks whether a visitor appears in the history.
     *
     * @param visitor the visitor to search for
     * @return true when a matching visitor is present
     */
    public synchronized boolean hasVisitorInHistory(Visitor visitor) {
        return visitor != null && visitHistory.contains(visitor);
    }

    /**
     * Displays all services in recorded order.
     */
    public synchronized void displayVisitHistory() {
        System.out.println("Visit history for " + name + " (" + visitHistory.size() + "):");
        displayVisitors(new ArrayList<>(visitHistory));
    }

    /**
     * Displays history ordered by each visitor's natural age ordering.
     */
    public synchronized void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Collections.sort(sorted);
        System.out.println("Visit history for " + name + ", ordered by age:");
        displayVisitors(sorted);
    }

    /**
     * Displays history ordered by name, with ticket type resolving name ties.
     */
    public synchronized void displayHistoryByNameAndTicket() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Collections.sort(sorted, new Comparator<Visitor>() {
            @Override
            public int compare(Visitor first, Visitor second) {
                int nameComparison = first.getName().compareTo(second.getName());
                if (nameComparison != 0) {
                    return nameComparison;
                }
                return first.getTicketType().compareTo(second.getTicketType());
            }
        });
        System.out.println("Visit history for " + name + ", ordered by name then ticket:");
        displayVisitors(sorted);
    }

    /**
     * Runs one complete service cycle when this attraction's rule permits it.
     *
     * @return true when the cycle completed
     */
    public synchronized boolean runCycle() {
        if (operator == null) {
            System.out.println("Cycle refused at " + name + ": no operator is assigned.");
            return false;
        }
        if (!canRunCycle()) {
            System.out.println("Cycle refused at " + name + ": " + getRefusalReason());
            return false;
        }

        int servedCount = 0;
        while (servedCount < batchSize && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.removeFirst();
            visitHistory.add(visitor);
            servedCount++;
            System.out.println("Served at " + name + ": " + visitor.getName()
                    + " moved from the queue into history.");
        }

        cyclesRun++;
        lastCycleServedCount = servedCount;
        System.out.println(getKindLabel() + " cycle completed at " + name
                + ": served " + servedCount + ", total cycles=" + cyclesRun + ".");
        return true;
    }

    /**
     * Supplies the class-specific rule for whether a cycle can run.
     *
     * @return true when the cycle can proceed
     */
    protected abstract boolean canRunCycle();

    /**
     * Supplies the reason used when the class-specific rule prevents a cycle.
     *
     * @return a readable refusal reason
     */
    protected abstract String getRefusalReason();

    /**
     * Supplies a readable attraction kind for console output.
     *
     * @return ride or show
     */
    protected abstract String getKindLabel();

    /**
     * Returns a safe copy of the waiting line for display or persistence.
     *
     * @return visitors in queue order
     */
    public synchronized List<Visitor> snapshotWaitingLine() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * Returns a safe copy of the visit history for display or persistence.
     *
     * @return visitors in recorded order
     */
    public synchronized List<Visitor> snapshotHistory() {
        return new ArrayList<>(visitHistory);
    }

    /**
     * Restores the historical cycle count when a backup is loaded.
     *
     * @param restoredCycles the saved cycle count
     */
    synchronized void restoreCyclesRun(int restoredCycles) {
        cyclesRun = InputValidator.requireNonNegative(restoredCycles, "Cycle count");
        System.out.println("Restore: cycle count for " + name + " set to " + cyclesRun + ".");
    }

    private void displayVisitors(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("  [empty]");
            return;
        }
        for (int index = 0; index < visitors.size(); index++) {
            System.out.println("  " + (index + 1) + ". " + visitors.get(index));
        }
    }

    @Override
    public String toString() {
        return getKindLabel() + "[ID=" + id + ", name=" + name
                + ", batchSize=" + batchSize + ", cycles=" + cyclesRun + "]";
    }
}
