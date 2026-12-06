/**
 * An attraction that runs only when visitors are waiting and it is open.
 */
public class Ride extends Attraction implements Inspectable {

    private boolean closedForInspection;
    private String lastInspectionResult = "Not inspected";

    /**
     * Creates a ride.
     *
     * @param id a digits-only identifier
     * @param name the ride name
     * @param batchSize the maximum visitors dispatched per cycle
     */
    public Ride(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    @Override
    protected boolean canRunCycle() {
        return !closedForInspection && getWaitingLineSize() > 0;
    }

    @Override
    protected String getRefusalReason() {
        if (closedForInspection) {
            return "the ride is closed for inspection.";
        }
        return "no visitors are waiting.";
    }

    @Override
    protected String getKindLabel() {
        return "Ride";
    }

    @Override
    public String getInspectionTargetName() {
        return getName();
    }

    @Override
    public synchronized void startInspection(String inspectorName) {
        InputValidator.requireText(inspectorName, "Inspector name");
        if (closedForInspection) {
            throw new IllegalStateException("ride is already closed for inspection.");
        }
        closedForInspection = true;
        System.out.println("Inspection started: " + inspectorName + " closed ride "
                + getName() + ".");
    }

    @Override
    public synchronized void finishInspection(String result) {
        if (!closedForInspection) {
            throw new IllegalStateException("ride is not currently under inspection.");
        }
        lastInspectionResult = InputValidator.requireText(result, "Inspection result");
        closedForInspection = false;
        System.out.println("Inspection finished: ride " + getName() + " reopened with result "
                + lastInspectionResult + ".");
    }

    @Override
    public synchronized boolean isClosedForInspection() {
        return closedForInspection;
    }

    @Override
    public synchronized String getLastInspectionResult() {
        return lastInspectionResult;
    }

    /**
     * Restores the persisted inspection state without emitting a new event.
     *
     * @param closed whether an inspection was in progress when saved
     * @param result the most recent completed inspection result
     */
    synchronized void restoreInspectionState(boolean closed, String result) {
        closedForInspection = closed;
        lastInspectionResult = InputValidator.requireText(
                result, "Inspection result");
    }
}
