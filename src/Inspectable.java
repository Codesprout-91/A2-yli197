/**
 * Defines the contract shared by otherwise unrelated objects that staff can inspect.
 */
public interface Inspectable {

    /**
     * Returns a readable name for the object being inspected.
     *
     * @return the inspection target name
     */
    String getInspectionTargetName();

    /**
     * Marks the target closed while an inspection is underway.
     *
     * @param inspectorName the inspector's name
     */
    void startInspection(String inspectorName);

    /**
     * Records the outcome and marks the target available again.
     *
     * @param result the inspection result
     */
    void finishInspection(String result);

    /**
     * Reports whether the target is temporarily unavailable for use.
     *
     * @return true while an inspection is underway
     */
    boolean isClosedForInspection();

    /**
     * Returns the most recent completed inspection result.
     *
     * @return the latest inspection result
     */
    String getLastInspectionResult();
}
