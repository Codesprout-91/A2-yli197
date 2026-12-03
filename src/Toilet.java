/**
 * A park facility that is not an attraction but can still be inspected.
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;
    private boolean closedForInspection;
    private String lastInspectionResult = "Not inspected";

    /**
     * Creates a toilet facility.
     *
     * @param id a digits-only identifier
     * @param name the facility name
     */
    public Toilet(String id, String name) {
        this.id = InputValidator.requireNumericId(id, "Toilet ID");
        this.name = InputValidator.requireText(name, "Toilet name");
    }

    /**
     * Returns the facility identifier.
     *
     * @return the numeric identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the facility name.
     *
     * @return the toilet name
     */
    public String getName() {
        return name;
    }

    @Override
    public String getInspectionTargetName() {
        return name;
    }

    @Override
    public synchronized void startInspection(String inspectorName) {
        InputValidator.requireText(inspectorName, "Inspector name");
        if (closedForInspection) {
            throw new IllegalStateException("toilet is already closed for inspection.");
        }
        closedForInspection = true;
        System.out.println("Inspection started: " + inspectorName + " closed toilet "
                + name + ".");
    }

    @Override
    public synchronized void finishInspection(String result) {
        if (!closedForInspection) {
            throw new IllegalStateException("toilet is not currently under inspection.");
        }
        lastInspectionResult = InputValidator.requireText(result, "Inspection result");
        closedForInspection = false;
        System.out.println("Inspection finished: toilet " + name + " reopened with result "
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

    @Override
    public String toString() {
        return "Toilet[ID=" + id + ", name=" + name
                + ", closedForInspection=" + closedForInspection + "]";
    }
}
